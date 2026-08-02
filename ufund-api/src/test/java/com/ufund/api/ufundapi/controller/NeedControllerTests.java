package com.ufund.api.ufundapi.controller;

import java.io.File;
import java.io.IOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.fasterxml.jackson.databind.ObjectMapper;
import static com.ufund.api.ufundapi.AssertHelpers.assertStatusCode;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.Priority;
import com.ufund.api.ufundapi.persistence.NeedDAO;
import com.ufund.api.ufundapi.persistence.NeedFileDAO;
import com.ufund.api.ufundapi.service.AuthService;
import com.ufund.api.ufundapi.service.NeedService;
import com.ufund.api.ufundapi.service.NeedTextService;

@Tag("controller-tier")
public class NeedControllerTests {
    public static final String EXAMPLE_HELPER_SESSION_KEY = "hi, i am a helper";
    public static final long EXAMPLE_HELPER_ID = 1;
    public static final String EXAMPLE_ADMIN_SESSION_KEY  = "HI, I AM AN ADMIN";
    public static final long EXAMPLE_ADMIN_ID = 2;

    private final Need[] initialNeeds = {
        new Need(NeedFileDAO.nextID(), "Eggs", 10000, 12, 0, "Food", "Those are too expensive.", Priority.URGENT),
        new Need(NeedFileDAO.nextID(), "2026 Ford F-150® Raptor® Truck", 84265, 1, 0, "Basic American Lifestyle", "MUST... HIT... FAMILY... OF... FOUR...", Priority.LOW)
    };

    private NeedController controller;

    @BeforeEach
    public void setup() throws IOException {
        // Mock an object mapper to read a special set of initial values.
        // Also prevents the dao from writing to a file.
        ObjectMapper mapper = mock(ObjectMapper.class);
        when(mapper.readValue(new File("nonexistent_needs.json"), Need[].class))
            .thenReturn(initialNeeds);

        // Mock authentication. We have a fake admin user and a fake helper.
        AuthService auth = mock(AuthService.class);
        when(auth.isAuthenticated(EXAMPLE_HELPER_SESSION_KEY)).thenReturn(EXAMPLE_HELPER_ID);
        when(auth.isAuthenticated(EXAMPLE_ADMIN_SESSION_KEY)).thenReturn(EXAMPLE_ADMIN_ID);
        when(auth.isAuthenticated("bad-session")).thenReturn(null);
        when(auth.isAdmin(EXAMPLE_HELPER_ID)).thenReturn(false);
        when(auth.isAdmin(EXAMPLE_ADMIN_ID)).thenReturn(true);

        NeedDAO dao = new NeedFileDAO("nonexistent_needs.json", mapper);
        NeedService needsService = new NeedService(dao);
        NeedTextService needTextService = mock(NeedTextService.class);
        controller = new NeedController(auth, needsService, needTextService);

        // We're using @BeforeEach so we reset the stored data before every test.
    }

    @Test
    public void testCreateNeed() {
        // Skipping validateNeed checks, because that's tested in a different method.

        // Create a need. The first one should always be successful.
        Need toCreate = new Need(0, "I AM HUNGRY", 10, 7, 0, "Dire Conditions", "PLEASE GET ME FOOD", Priority.URGENT);
        ResponseEntity<?> response = controller.createNeed(toCreate, EXAMPLE_ADMIN_SESSION_KEY);
        assertStatusCode(HttpStatus.CREATED, response);
        assertTrue(response.getBody() instanceof Need);
        assertNotEquals(0, ((Need)(response.getBody())).getID());

        // Create another need.
        toCreate = new Need(0, "Kitchen Supplies", 120, 5, 0, "Instrumentation", "I might've consumed the metal in my desperation.", Priority.MEDIUM);
        response = controller.createNeed(toCreate, EXAMPLE_ADMIN_SESSION_KEY);
        assertStatusCode(HttpStatus.CREATED, response);
        assertTrue(response.getBody() instanceof Need);
        assertNotEquals(0, ((Need)(response.getBody())).getID());

        // Creating a need should not work when not authenticated.
        // This need should never be added.
        toCreate = new Need(0, "Are you okay? Are you -", 1, 2, 0, "Don't answer that.", "I'm absolutely sure you're fine.", Priority.URGENT);
        response = controller.createNeed(toCreate, null);
        assertStatusCode(HttpStatus.UNAUTHORIZED, response);
        
        // Also, a helper should not be able to create a need.
        toCreate = new Need(0, "Okay. What you're doing there is jumping.", 1, 2, 0, "You just... you just jumped.", "But nevermind. Say 'Apple'. 'Aaaapple.'", Priority.URGENT);
        response = controller.createNeed(toCreate, EXAMPLE_HELPER_SESSION_KEY);
        assertStatusCode(HttpStatus.FORBIDDEN, response);
    }

    @Test
    public void testDeleteNeed() {
        ResponseEntity<?> response;
        for (int i = 0; i < initialNeeds.length; i++) {
            response = controller.deleteNeed(initialNeeds[i].getID(), EXAMPLE_ADMIN_SESSION_KEY);
            assertStatusCode(HttpStatus.OK, response);
            assertNull(response.getBody());
        }

        // Try to delete a nonexistant need.
        response = controller.deleteNeed(1234, EXAMPLE_ADMIN_SESSION_KEY);
        assertStatusCode(HttpStatus.NOT_FOUND, response);

        // You shouldn't be able to delete a need without authentication.
        response = controller.deleteNeed(1234, null);
        assertStatusCode(HttpStatus.UNAUTHORIZED, response);
        
        // You shouldn't be able to delete a need as a helper.
        response = controller.deleteNeed(1234, EXAMPLE_HELPER_SESSION_KEY);
        assertStatusCode(HttpStatus.FORBIDDEN, response);
    }

    @Test
    public void testGetNeed() {
        ResponseEntity<?> response;

        // Try getting all needs.
        for (int i = 0; i < initialNeeds.length; i++) {
            Need expected = initialNeeds[i];
            response = controller.getNeed(expected.getID(), EXAMPLE_HELPER_SESSION_KEY);
            assertStatusCode(HttpStatus.OK, response);
            assertEquals(expected, response.getBody());
        }

        // Try to get a need that doesn't exist.
        response = controller.getNeed(1234, EXAMPLE_HELPER_SESSION_KEY);
        assertStatusCode(HttpStatus.NOT_FOUND, response);

        // Try to get a need without authentication.
        response = controller.getNeed(1234, null);
        assertStatusCode(HttpStatus.UNAUTHORIZED, response);
    }

    @Test
    public void testGetNeeds() {
        // Get all needs. Ensure the length is the same.
        ResponseEntity<?> response = controller.getNeeds(Optional.empty(), Optional.empty(), EXAMPLE_HELPER_SESSION_KEY);
        assertStatusCode(HttpStatus.OK, response);
        assertTrue(response.getBody() instanceof Need[]);
        assertArrayEquals(initialNeeds, (Need[])response.getBody());
        
        // Try to get all needs without authentication.
        response = controller.getNeeds(Optional.empty(), Optional.empty(), null);
        assertStatusCode(HttpStatus.UNAUTHORIZED, response);
    }

    @Test
    public void testSearchNeeds() {
        // Normal search query.
        Need[] expected = { initialNeeds[0] };
        ResponseEntity<?> response = controller.getNeeds(Optional.of("gg"), Optional.empty(), EXAMPLE_HELPER_SESSION_KEY);
        assertStatusCode(HttpStatus.OK, response);
        assertTrue(response.getBody() instanceof Need[]);
        assertArrayEquals(expected, (Need[])response.getBody());
        
        // Test case insensitivity.
        expected = new Need[] { initialNeeds[1] };
        response = controller.getNeeds(Optional.of("6 fORd f-"), Optional.empty(), EXAMPLE_HELPER_SESSION_KEY);
        assertStatusCode(HttpStatus.OK, response);
        assertTrue(response.getBody() instanceof Need[]);
        assertArrayEquals(expected, (Need[])response.getBody());
        
        // Test query with no results.
        response = controller.getNeeds(Optional.of("Big Balls by AC/DC"), Optional.empty(), EXAMPLE_HELPER_SESSION_KEY);
        assertStatusCode(HttpStatus.OK, response);
        assertArrayEquals(new Need[0], (Need[])response.getBody());

        // Test the Mr. Phil N. Thropist™ fix. An empty search query should return EXPECTATION_FAILED
        response = controller.getNeeds(Optional.of(""), Optional.empty(), EXAMPLE_HELPER_SESSION_KEY);
        assertStatusCode(HttpStatus.EXPECTATION_FAILED, response);
        assertTrue(response.getBody() instanceof String);
        
        // Try to search for needs without authentication.
        response = controller.getNeeds(Optional.of("hi"), Optional.empty(), null);
        assertStatusCode(HttpStatus.UNAUTHORIZED, response);
    }

    /**
     * Tests update need
     */
    @Test
    public void testUpdateNeed() {
        Need toUpdate = new Need(initialNeeds[0].getID(), "Updated Eggs", 5000, 6, 0, "Food", "Cheaper now.", Priority.LOW);
        ResponseEntity<?> response = controller.updateNeed(toUpdate, EXAMPLE_ADMIN_SESSION_KEY);
        assertStatusCode(HttpStatus.OK, response);
        assertTrue(response.getBody() instanceof Need);
        assertEquals("Updated Eggs", ((Need)(response.getBody())).getName());
    }

    /**
     * Tests update need when need cannot be found
     */
    @Test
    public void testUpdateNeedNotFound() {
        Need toUpdate = new Need(9999, "Ghost Need", 10, 5, 0, "Food", "Doesn't exist.", Priority.URGENT);
        ResponseEntity<?> response = controller.updateNeed(toUpdate, EXAMPLE_ADMIN_SESSION_KEY);
        assertStatusCode(HttpStatus.NOT_FOUND, response);
    }

    /**
     * Tests update need when session key is null
     */
    @Test
    public void testUpdateNeedUnauthorized() {
        Need toUpdate = new Need(initialNeeds[0].getID(), "Updated Eggs", 5000, 6, 0, "Food", "Cheaper now.", Priority.URGENT);
        ResponseEntity<?> response = controller.updateNeed(toUpdate, null);
        assertStatusCode(HttpStatus.UNAUTHORIZED, response);
    }

    /**
     * Tests update when user tries to update a need
     */
    @Test
    public void testUpdateNeedForbidden() {
        Need toUpdate = new Need(initialNeeds[0].getID(), "Updated Eggs", 5000, 6, 0, "Food", "Cheaper now.", Priority.URGENT);
        ResponseEntity<?> response = controller.updateNeed(toUpdate, EXAMPLE_HELPER_SESSION_KEY);
        assertStatusCode(HttpStatus.FORBIDDEN, response);
    }

    /**
     * Tests update need with an invalid need
     */
    @Test
    public void testUpdateNeedValidationFailed() {
        Need toUpdate = new Need(initialNeeds[1].getID(), "Eggs", 5000, 6, 0, "Food", "Duplicate name.", Priority.URGENT);
        ResponseEntity<?> response = controller.updateNeed(toUpdate, EXAMPLE_ADMIN_SESSION_KEY);
        assertStatusCode(HttpStatus.PRECONDITION_FAILED, response);
        assertTrue(response.getBody() instanceof String[]);
    }

    /**
     * Test get need with a bad session key
     */
    @Test
    public void testGetNeedUnauthorized() {
        ResponseEntity<?> response = controller.getNeed(initialNeeds[0].getID(), "bad-session");
        assertStatusCode(HttpStatus.UNAUTHORIZED, response);
    }

    /**
     * Test get needs when the cupboard is empty
     * @throws IOException
     */
    @Test
    public void testGetNeedsEmpty() throws IOException {
        for (Need need : initialNeeds) {
            controller.deleteNeed(need.getID(), EXAMPLE_ADMIN_SESSION_KEY);
        }

        ResponseEntity<?> response = controller.getNeeds(Optional.empty(), Optional.empty(), EXAMPLE_HELPER_SESSION_KEY);
        assertStatusCode(HttpStatus.OK, response);
        assertArrayEquals(new Need[0], (Need[])response.getBody());
    }

    /**
     * Test get needs with a bad session key
     */
    @Test
    public void testGetNeedsUnauthorized() {
        ResponseEntity<?> response = controller.getNeeds(Optional.empty(), Optional.empty(), "bad-session");
        assertStatusCode(HttpStatus.UNAUTHORIZED, response);
    }

    /**
     * Test search with a bad session key
     */
    @Test
    public void testSearchNeedsUnauthorized() {
        ResponseEntity<?> response = controller.getNeeds(Optional.of("Eggs"), Optional.empty(), "bad-session");
        assertStatusCode(HttpStatus.UNAUTHORIZED, response);
    }

    /**
     * Test create need with an invalid need to be created
     */
    @Test
    public void testCreateNeedValidationFailed() {
        Need toCreate = new Need(0, "Eggs", 10, 5, 0, "Food", "Duplicate name.", Priority.URGENT);
        ResponseEntity<?> response = controller.createNeed(toCreate, EXAMPLE_ADMIN_SESSION_KEY);
        assertStatusCode(HttpStatus.PRECONDITION_FAILED, response);
        assertTrue(response.getBody() instanceof String[]);
    }

    /**
     * Test create need with a bad session key
     */
    @Test
    public void testCreateNeedUnauthenticated() {
        Need toCreate = new Need(0, "   ", -1, 5, 0, "Food", "This should fail.", Priority.URGENT);
        ResponseEntity<?> response = controller.createNeed(toCreate, "bad-session");
        assertStatusCode(HttpStatus.UNAUTHORIZED, response);
    }

    /**
     * Test delete need with a bad session key
     */
    @Test
    public void testDeleteNeedUnauthenticated() {
        ResponseEntity<?> response = controller.deleteNeed(initialNeeds[0].getID(), "bad-session");
        assertStatusCode(HttpStatus.UNAUTHORIZED, response);
    }

    /**
     * Test update need with a null session key
     */
    @Test
    public void testUpdateNeedNullSession() {
        Need toUpdate = new Need(initialNeeds[0].getID(), "Updated Eggs", 5000, 6, 0, "Food", "Cheaper now.", Priority.URGENT);
        ResponseEntity<?> response = controller.updateNeed(toUpdate, null);
        assertStatusCode(HttpStatus.UNAUTHORIZED, response);
    }

    /**
     * Test delete need with a null session key
     */
    @Test
    public void testDeleteNeedNullSession() {
        ResponseEntity<?> response = controller.deleteNeed(initialNeeds[0].getID(), null);
        assertStatusCode(HttpStatus.UNAUTHORIZED, response);
    }

    /**
     * Test getting a need when an IOException is thrown
     * @throws IOException
     */
    @Test
    public void testGetNeedIOException() throws IOException {
        // We need a mock dao to throw an IOException
        NeedDAO mockDAO = mock(NeedDAO.class);
        AuthService mockAuth = mock(AuthService.class);
        when(mockAuth.isAuthenticated(EXAMPLE_HELPER_SESSION_KEY)).thenReturn(EXAMPLE_HELPER_ID);
        when(mockDAO.getNeed(1L)).thenThrow(new IOException());
        NeedService mockNeedService = new NeedService(mockDAO);
        NeedTextService needTextService = mock(NeedTextService.class);
        NeedController mockController = new NeedController(mockAuth, mockNeedService, needTextService);

        ResponseEntity<?> response = mockController.getNeed(1L, EXAMPLE_HELPER_SESSION_KEY);

        assertStatusCode(HttpStatus.INTERNAL_SERVER_ERROR, response);
    }

    /**
     * Test getting all needs when an IOException is thrown
     * @throws IOException
     */
    @Test
    public void testGetNeedsIOException() throws IOException {
        NeedDAO mockDAO = mock(NeedDAO.class);
        AuthService mockAuth = mock(AuthService.class);
        when(mockAuth.isAuthenticated(EXAMPLE_HELPER_SESSION_KEY)).thenReturn(EXAMPLE_HELPER_ID);
        when(mockDAO.getNeeds()).thenThrow(new IOException()); // Either this or the line below is acceptable.
        when(mockDAO.findNeeds(Optional.empty(), Optional.empty())).thenThrow(new IOException());
        NeedService mockNeedService = new NeedService(mockDAO);
        NeedTextService needTextService = mock(NeedTextService.class);
        NeedController mockController = new NeedController(mockAuth, mockNeedService, needTextService);

        ResponseEntity<?> response = mockController.getNeeds(Optional.empty(), Optional.empty(), EXAMPLE_HELPER_SESSION_KEY);

        assertStatusCode(HttpStatus.INTERNAL_SERVER_ERROR, response);
    }

    /**
     * Test searching for needs when an IOException is thrown
     * @throws IOException
     */
    @Test
    public void testSearchNeedsIOException() throws IOException {
        NeedDAO mockDAO = mock(NeedDAO.class);
        AuthService mockAuth = mock(AuthService.class);
        when(mockAuth.isAuthenticated(EXAMPLE_HELPER_SESSION_KEY)).thenReturn(EXAMPLE_HELPER_ID);
        when(mockDAO.findNeeds(Optional.of("Eggs"), Optional.empty())).thenThrow(new IOException());
        NeedService mockNeedService = new NeedService(mockDAO);
        NeedTextService needTextService = mock(NeedTextService.class);
        NeedController mockController = new NeedController(mockAuth, mockNeedService, needTextService);

        ResponseEntity<?> response = mockController.getNeeds(Optional.of("Eggs"), Optional.empty(), EXAMPLE_HELPER_SESSION_KEY);

        assertStatusCode(HttpStatus.INTERNAL_SERVER_ERROR, response);
    }

    /**
     * Test creating a need when an IOException is thrown
     * @throws IOException
     */
    @Test
    public void testCreateNeedIOException() throws IOException {
        NeedDAO mockDAO = mock(NeedDAO.class);
        AuthService mockAuth = mock(AuthService.class);
        when(mockAuth.isAuthenticated(EXAMPLE_ADMIN_SESSION_KEY)).thenReturn(EXAMPLE_ADMIN_ID);
        when(mockAuth.isAdmin(EXAMPLE_ADMIN_ID)).thenReturn(true);
        when(mockDAO.findNeeds(any(), any())).thenReturn(new Need[]{});
        when(mockDAO.createNeed(any())).thenThrow(new IOException());
        NeedService mockNeedService = new NeedService(mockDAO);
        NeedTextService needTextService = mock(NeedTextService.class);
        NeedController mockController = new NeedController(mockAuth, mockNeedService, needTextService);

        Need toCreate = new Need(0, "Valid Need", 10, 5, 0, "Food", "Description.", Priority.URGENT);
        ResponseEntity<?> response = mockController.createNeed(toCreate, EXAMPLE_ADMIN_SESSION_KEY);

        assertStatusCode(HttpStatus.INTERNAL_SERVER_ERROR, response);
    }

    /**
     * Test updating a need when an IOException is thrown
     * @throws IOException
     */
    @Test
    public void testUpdateNeedIOException() throws IOException {
        NeedDAO mockDAO = mock(NeedDAO.class);
        AuthService mockAuth = mock(AuthService.class);
        when(mockAuth.isAuthenticated(EXAMPLE_ADMIN_SESSION_KEY)).thenReturn(EXAMPLE_ADMIN_ID);
        when(mockAuth.isAdmin(EXAMPLE_ADMIN_ID)).thenReturn(true);
        when(mockDAO.needExists(anyLong())).thenReturn(true);
        when(mockDAO.findNeeds(any(), any())).thenReturn(new Need[]{});
        when(mockDAO.updateNeed(any())).thenThrow(new IOException());
        NeedService mockNeedService = new NeedService(mockDAO);
        NeedTextService needTextService = mock(NeedTextService.class);
        NeedController mockController = new NeedController(mockAuth, mockNeedService, needTextService);

        Need toUpdate = new Need(initialNeeds[0].getID(), "Valid Need", 10, 5, 0, "Food", "Description.", Priority.URGENT);
        ResponseEntity<?> response = mockController.updateNeed(toUpdate, EXAMPLE_ADMIN_SESSION_KEY);

        assertStatusCode(HttpStatus.INTERNAL_SERVER_ERROR, response);
    }

    /**
     * Test deleting a need when an IOException is thrown
     * @throws IOException
     */
    @Test
    public void testDeleteNeedIOException() throws IOException {
        NeedDAO mockDAO = mock(NeedDAO.class);
        AuthService mockAuth = mock(AuthService.class);
        when(mockAuth.isAuthenticated(EXAMPLE_ADMIN_SESSION_KEY)).thenReturn(EXAMPLE_ADMIN_ID);
        when(mockAuth.isAdmin(EXAMPLE_ADMIN_ID)).thenReturn(true);
        when(mockDAO.deleteNeed(anyLong())).thenThrow(new IOException());
        NeedService mockNeedService = new NeedService(mockDAO);
        NeedTextService needTextService = mock(NeedTextService.class);
        NeedController mockController = new NeedController(mockAuth, mockNeedService, needTextService);

        ResponseEntity<?> response = mockController.deleteNeed(initialNeeds[0].getID(), EXAMPLE_ADMIN_SESSION_KEY);

        assertStatusCode(HttpStatus.INTERNAL_SERVER_ERROR, response);
    }

    @Test
    public void testGetDeletedNeeds() throws IOException {
        Need[] deleted = {new Need(123, "deleted thing", 10, 10, 0, "cats", "descs", Priority.URGENT)};
        
        // Mock getDeletedNeeds
        NeedDAO mockDAO = mock(NeedDAO.class);
        AuthService mockAuth = mock(AuthService.class);
        when(mockAuth.isAuthenticated(EXAMPLE_ADMIN_SESSION_KEY)).thenReturn(EXAMPLE_ADMIN_ID);
        when(mockAuth.isAdmin(EXAMPLE_ADMIN_ID)).thenReturn(true);
        when(mockDAO.getDeletedNeeds()).thenReturn(deleted);
        NeedTextService needTextService = mock(NeedTextService.class);
        NeedService mockNeedService = new NeedService(mockDAO);
        NeedController mockController = new NeedController(mockAuth, mockNeedService, needTextService);
        
        ResponseEntity<?> response = mockController.getDeletedNeeds(EXAMPLE_ADMIN_SESSION_KEY);
        assertStatusCode(HttpStatus.OK, response);
        assertArrayEquals(deleted, (Need[])response.getBody());
    }

    @Test
    public void testRestoreNeed() throws IOException {
        NeedDAO mockDAO = mock(NeedDAO.class);
        AuthService mockAuth = mock(AuthService.class);
        when(mockAuth.isAuthenticated(EXAMPLE_ADMIN_SESSION_KEY)).thenReturn(EXAMPLE_ADMIN_ID);
        when(mockAuth.isAdmin(EXAMPLE_ADMIN_ID)).thenReturn(true);
        when(mockDAO.restoreNeed(1L)).thenReturn(true);
        NeedTextService needTextService = mock(NeedTextService.class);
        NeedService mockNeedService = new NeedService(mockDAO);
        NeedController mockController = new NeedController(mockAuth, mockNeedService, needTextService);
        
        ResponseEntity<?> response = mockController.restoreNeed(1L, EXAMPLE_ADMIN_SESSION_KEY);
        assertStatusCode(HttpStatus.OK, response);
    }

    /**
    * Test creating a need with no description triggers AI autofill
     */
    @Test
    public void testCreateNeedAutoFillDescription() throws IOException {
        NeedDAO mockDAO = mock(NeedDAO.class);
        AuthService mockAuth = mock(AuthService.class);
        NeedTextService mockNeedTextService = mock(NeedTextService.class);
        when(mockAuth.isAuthenticated(EXAMPLE_ADMIN_SESSION_KEY)).thenReturn(EXAMPLE_ADMIN_ID);
        when(mockAuth.isAdmin(EXAMPLE_ADMIN_ID)).thenReturn(true);
        when(mockDAO.findNeeds(any(), any())).thenReturn(new Need[]{});
        when(mockNeedTextService.generateDescription("Shovel", "Tools")).thenReturn("A sturdy digging tool.");
        Need toCreate = new Need(0, "Shovel", 25, 5, 0, "Tools", "", Priority.URGENT);
        when(mockDAO.createNeed(any())).thenReturn(toCreate);
        NeedService mockNeedService = new NeedService(mockDAO);
        NeedController mockController = new NeedController(mockAuth, mockNeedService, mockNeedTextService);

        ResponseEntity<?> response = mockController.createNeed(toCreate, EXAMPLE_ADMIN_SESSION_KEY);

        assertStatusCode(HttpStatus.CREATED, response);
        assertEquals("A sturdy digging tool.", ((Need)(response.getBody())).getDescription());
    }

    /**
    * Test creating a need with no cost triggers AI autofill
    */
    @Test
    public void testCreateNeedAutoFillCost() throws IOException {
        NeedDAO mockDAO = mock(NeedDAO.class);
        AuthService mockAuth = mock(AuthService.class);
        NeedTextService mockNeedTextService = mock(NeedTextService.class);
        when(mockAuth.isAuthenticated(EXAMPLE_ADMIN_SESSION_KEY)).thenReturn(EXAMPLE_ADMIN_ID);
        when(mockAuth.isAdmin(EXAMPLE_ADMIN_ID)).thenReturn(true);
        when(mockDAO.findNeeds(any(), any())).thenReturn(new Need[]{});
        when(mockNeedTextService.generateCost("Shovel")).thenReturn(25);
        Need toCreate = new Need(0, "Shovel", 0, 5, 0, "Tools", "A sturdy digging tool.", Priority.URGENT);
        when(mockDAO.createNeed(any())).thenReturn(toCreate);
        NeedService mockNeedService = new NeedService(mockDAO);
        NeedController mockController = new NeedController(mockAuth, mockNeedService, mockNeedTextService);

        ResponseEntity<?> response = mockController.createNeed(toCreate, EXAMPLE_ADMIN_SESSION_KEY);

        assertStatusCode(HttpStatus.CREATED, response);
        assertEquals(25, ((Need)(response.getBody())).getCost());
    }

    /**
    * Test generating a description with valid parameters
     */
    @Test
    public void testGenerateDescription() {
        NeedTextService mockNeedTextService = mock(NeedTextService.class);
        AuthService mockAuth = mock(AuthService.class);
        NeedService mockNeedService = new NeedService(mock(NeedDAO.class));
        when(mockNeedTextService.generateDescription("Shovel", "Tools")).thenReturn("A sturdy digging tool.");
        NeedController mockController = new NeedController(mockAuth, mockNeedService, mockNeedTextService);

        ResponseEntity<?> response = mockController.generateDescription("Shovel", "Tools");

        assertStatusCode(HttpStatus.OK, response);
        assertEquals("A sturdy digging tool.", response.getBody());
    }

    /**
    * Test generating a cost with a valid name
    */
    @Test
    public void testGenerateCost() {
        NeedTextService mockNeedTextService = mock(NeedTextService.class);
        AuthService mockAuth = mock(AuthService.class);
        NeedService mockNeedService = new NeedService(mock(NeedDAO.class));
        when(mockNeedTextService.generateCost("Shovel")).thenReturn(25);
        NeedController mockController = new NeedController(mockAuth, mockNeedService, mockNeedTextService);

        ResponseEntity<?> response = mockController.generateCost("Shovel");

        assertStatusCode(HttpStatus.OK, response);
        assertEquals(25, response.getBody());
    }

    /**
     * Test successfully hard deleteing a need
     * @throws IOException
     */
    @Test
    public void testHardDeleteNeed() throws IOException {
        AuthService mockAuth = mock(AuthService.class);
        NeedService mockNeedService = mock(NeedService.class);
        NeedTextService mockTextService = mock(NeedTextService.class);
        when(mockAuth.isAuthenticated(EXAMPLE_ADMIN_SESSION_KEY)).thenReturn(EXAMPLE_ADMIN_ID);
        when(mockAuth.isAdmin(EXAMPLE_ADMIN_ID)).thenReturn(true);
        when(mockNeedService.hardDeleteNeed(anyLong())).thenReturn(true);
        NeedController mockController = new NeedController(mockAuth, mockNeedService, mockTextService);

        ResponseEntity<?> response = mockController.hardDeleteNeed(initialNeeds[0].getID(), EXAMPLE_ADMIN_SESSION_KEY);

        assertStatusCode(HttpStatus.OK, response);
    }

    /**
     * Test hard deleting a need that does not exist
     * @throws IOException
     */
    @Test
    public void testHardDeleteNeedNotFound() throws IOException{
        AuthService mockAuth = mock(AuthService.class);
        NeedService mockNeedService = mock(NeedService.class);
        NeedTextService mockTextService = mock(NeedTextService.class);
        when(mockAuth.isAuthenticated(EXAMPLE_ADMIN_SESSION_KEY)).thenReturn(EXAMPLE_ADMIN_ID);
        when(mockAuth.isAdmin(EXAMPLE_ADMIN_ID)).thenReturn(true);
        when(mockNeedService.hardDeleteNeed(anyLong())).thenReturn(false);
        NeedController mockController = new NeedController(mockAuth, mockNeedService, mockTextService);

        ResponseEntity<?> response = mockController.hardDeleteNeed(initialNeeds[0].getID(), EXAMPLE_ADMIN_SESSION_KEY);

        assertStatusCode(HttpStatus.NOT_FOUND, response);
    }

    /**
     * Test hard deleting with a null session key
     */
    @Test
    public void testHardDeleteNullSession(){
        ResponseEntity<?> response = controller.hardDeleteNeed(initialNeeds[0].getID(), null);

        assertStatusCode(HttpStatus.UNAUTHORIZED, response);
    }

    /**
     * Test hard deleting with a bad session key
     */
    @Test
    public void testHardDeleteBadSession(){
        ResponseEntity<?> response =  controller.hardDeleteNeed(initialNeeds[1].getID(), "bad-session");

        assertStatusCode(HttpStatus.UNAUTHORIZED, response);
    }

    /**
     * Test hard deleting when authenticated as helper
     */
    @Test
    public void testHardDeleteNotAdmin(){
        ResponseEntity<?> response =  controller.hardDeleteNeed(initialNeeds[1].getID(), EXAMPLE_HELPER_SESSION_KEY);

        assertStatusCode(HttpStatus.FORBIDDEN, response);
    }

    /**
     * Test hard delete when IOException is thrown
     * @throws IOException
     */
    @Test
    public void testHardDeleteIOException() throws IOException{
        AuthService mockAuth = mock(AuthService.class);
        NeedService mockNeedService = mock(NeedService.class);
        NeedTextService mockTextService = mock(NeedTextService.class);
        when(mockAuth.isAuthenticated(EXAMPLE_ADMIN_SESSION_KEY)).thenReturn(EXAMPLE_ADMIN_ID);
        when(mockAuth.isAdmin(EXAMPLE_ADMIN_ID)).thenReturn(true);
        when(mockNeedService.hardDeleteNeed(anyLong())).thenThrow(new IOException());
        NeedController mockController = new NeedController(mockAuth, mockNeedService, mockTextService);

        ResponseEntity<?> response = mockController.hardDeleteNeed(initialNeeds[0].getID(), EXAMPLE_ADMIN_SESSION_KEY);

        assertStatusCode(HttpStatus.INTERNAL_SERVER_ERROR, response);
    }

    /**
     * Test restore need with null session key
     */
    @Test
    public void testRestoreNeedNullSession(){
        ResponseEntity<?> response = controller.restoreNeed(initialNeeds[0].getID(), null);

        assertStatusCode(HttpStatus.UNAUTHORIZED, response);
    }

    /**
     * Test restore need with bad session key
     */
    @Test
    public void testRestoreNeedBadSession(){
        ResponseEntity<?> response =  controller.restoreNeed(initialNeeds[1].getID(), "bad-session");

        assertStatusCode(HttpStatus.UNAUTHORIZED, response);
    }

    /**
     * Test restore need when authenicated as a helper
     */
    @Test
    public void testRestoreNeedNotAdmin(){
        ResponseEntity<?> response =  controller.restoreNeed(initialNeeds[1].getID(), EXAMPLE_HELPER_SESSION_KEY);

        assertStatusCode(HttpStatus.FORBIDDEN, response);
    }

    /**
     * Test restoring a need that doesn't exist
     * @throws IOException
     */
    @Test
    public void testRestoreNeedNotExist() throws IOException{
        NeedDAO mockDAO = mock(NeedDAO.class);
        AuthService mockAuth = mock(AuthService.class);
        NeedTextService mockTextService = mock(NeedTextService.class);
        when(mockAuth.isAuthenticated(EXAMPLE_ADMIN_SESSION_KEY)).thenReturn(EXAMPLE_ADMIN_ID);
        when(mockAuth.isAdmin(EXAMPLE_ADMIN_ID)).thenReturn(true);
        when(mockDAO.restoreNeed(1L)).thenReturn(false);
        
        NeedService mockNeedService = new NeedService(mockDAO);
        NeedController mockController = new NeedController(mockAuth, mockNeedService, mockTextService);
        
        ResponseEntity<?> response = mockController.restoreNeed(1L, EXAMPLE_ADMIN_SESSION_KEY);
        assertStatusCode(HttpStatus.NOT_FOUND, response);
    }

    /**
     * Test retore need when an IOException is thrown
     * @throws IOException
     */
    @Test
    public void testRestoreNeedIOException() throws IOException{
        AuthService mockAuth = mock(AuthService.class);
        NeedService mockNeedService = mock(NeedService.class);
        NeedTextService mockTextService = mock(NeedTextService.class);
        when(mockAuth.isAuthenticated(EXAMPLE_ADMIN_SESSION_KEY)).thenReturn(EXAMPLE_ADMIN_ID);
        when(mockAuth.isAdmin(EXAMPLE_ADMIN_ID)).thenReturn(true);
        when(mockNeedService.restoreNeed(anyLong())).thenThrow(new IOException());
        NeedController mockController = new NeedController(mockAuth, mockNeedService, mockTextService);

        ResponseEntity<?> response = mockController.restoreNeed(initialNeeds[0].getID(), EXAMPLE_ADMIN_SESSION_KEY);

        assertStatusCode(HttpStatus.INTERNAL_SERVER_ERROR, response);
    }

    /**
     * Tests getting deleted needs with a null session key
     */
    @Test
    public void testGetDeletedNeedsNullSession(){
        ResponseEntity<?> response = controller.getDeletedNeeds(null);

        assertStatusCode(HttpStatus.UNAUTHORIZED, response);
    }

    /**
     * Tests getting deleted needs with a bad session key
     */
    @Test
    public void testGetDeletedNeedsBadSession(){
        ResponseEntity<?> response = controller.getDeletedNeeds("bad-session");

        assertStatusCode(HttpStatus.UNAUTHORIZED, response);
    }

    /**
     * Test get deleted needs when authenticated as helper
     */
    @Test
    public void testGetDeletedNeedsNotAdmin(){
        ResponseEntity<?> response =  controller.getDeletedNeeds(EXAMPLE_HELPER_SESSION_KEY);

        assertStatusCode(HttpStatus.FORBIDDEN, response);
    }

    /**
     * Test get deleted needs when there are none
     * @throws IOException
     */
    @Test
    public void testGetDeletedNeedsNoneDeleted() throws IOException{
        NeedDAO mockDAO = mock(NeedDAO.class);
        AuthService mockAuth = mock(AuthService.class);
        NeedTextService mockTextService = mock(NeedTextService.class);
        Need[] deleted = {};
        when(mockAuth.isAuthenticated(EXAMPLE_ADMIN_SESSION_KEY)).thenReturn(EXAMPLE_ADMIN_ID);
        when(mockAuth.isAdmin(EXAMPLE_ADMIN_ID)).thenReturn(true);
        when(mockDAO.getDeletedNeeds()).thenReturn(deleted);
        
        NeedService mockNeedService = new NeedService(mockDAO);
        NeedController mockController = new NeedController(mockAuth, mockNeedService, mockTextService);
        
        ResponseEntity<?> response = mockController.getDeletedNeeds(EXAMPLE_ADMIN_SESSION_KEY);
        assertStatusCode(HttpStatus.NOT_FOUND, response);
    }

    /**
     * Test get deleted needs throw IOException
     * @throws IOException
     */
    @Test
    public void testGetDeletedNeedsIOException() throws IOException{
        NeedDAO mockDAO = mock(NeedDAO.class);
        AuthService mockAuth = mock(AuthService.class);
        NeedTextService mockTextService = mock(NeedTextService.class);
        when(mockAuth.isAuthenticated(EXAMPLE_ADMIN_SESSION_KEY)).thenReturn(EXAMPLE_ADMIN_ID);
        when(mockAuth.isAdmin(EXAMPLE_ADMIN_ID)).thenReturn(true);
        when(mockDAO.getDeletedNeeds()).thenThrow(new IOException());
        
        NeedService mockNeedService = new NeedService(mockDAO);
        NeedController mockController = new NeedController(mockAuth, mockNeedService, mockTextService);
        
        ResponseEntity<?> response = mockController.getDeletedNeeds(EXAMPLE_ADMIN_SESSION_KEY);
        assertStatusCode(HttpStatus.INTERNAL_SERVER_ERROR, response);
    }

    /**
     * Test update need with a bad session key
     */
    @Test
    public void testUpdateNeedBadSession(){
        ResponseEntity<?> response = controller.updateNeed(initialNeeds[1], "bad-session");

        assertStatusCode(HttpStatus.UNAUTHORIZED, response);
    }

}
