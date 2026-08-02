package com.ufund.api.ufundapi.persistence;

import java.io.File;
import java.io.IOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.Priority;

/**
 * Test the NeedFileDAO class
 * 
 * @author Kevin B
 */
@Tag("Persistence-tier")
public class NeedFileDAOTest {
    NeedFileDAO needFileDAO;
    Need[] testNeeds;
    ObjectMapper mockObjectMapper;

    /**
     * Creates a mock ObjectMapper and test Need data before each test
     * so the DAO does not interact with a real file
     * 
     * @throws IOException
     */
    @BeforeEach
    public void setupNeedFileDAO() throws IOException {
        // Create a mock ObjectMapper
        mockObjectMapper = mock(ObjectMapper.class);

        // Create test Need array
        testNeeds = new Need[3];

        // Create sample Needs that will act as our stored data
        testNeeds[0] = new Need(1L, "Flowers", 100, 10, 0, "Plants", "Trying to decorate garden", Priority.URGENT);
        testNeeds[1] = new Need(2L, "Soil", 300, 50, 0, "Ecosystem", "Need to get supplies to make garden", Priority.HIGH);
        testNeeds[2] = new Need(3L, "Trees", 300, 100, 0, "Ecosystem", "Attempting to replant the forest", Priority.MEDIUM);

        // When the DAO tries to read from file, return the testNeeds array instead
        when(mockObjectMapper
            .readValue(new File("doesnt_matter.txt"), Need[].class))
                .thenReturn(testNeeds);

        // Create the DAO using the mocked mapper and dummy file name
        needFileDAO = new NeedFileDAO("doesnt_matter.txt", mockObjectMapper);
    }

    @Test
    public void testGetNeeds() {
        // Attempt to retrieve all needs from the DAO
        Need[] needs = needFileDAO.getNeeds();

        // Check that the number of needs matches expected
        assertEquals(testNeeds.length, needs.length);

        // Check that each need matches the test data
        for (int i = 0; i < testNeeds.length; ++i) {
            assertEquals(testNeeds[i], needs[i]);
        }
    }

    @Test
    public void testFindNeeds() {
        // Attempt to find needs containing the keyword (case-insensitive)
        Need[] needs = needFileDAO.findNeeds(Optional.of("oil"), Optional.empty());

        // Check that only one matching need is returned
        assertEquals(1, needs.length);

        // Check that the returned need is the correct one
        assertEquals(testNeeds[1], needs[0]);
    }

    @Test
    public void testGetNeed() {
        // Attempt to get a need that exists by ID
        Need need = needFileDAO.getNeed(1L);

        // Check that the returned need matches expected data
        assertEquals(testNeeds[0], need);
    }

    @Test
    public void testGetNeedNotFound() {
        // Attempt to get a need that does not exist
        Need need = needFileDAO.getNeed(999L);

        // Check that the result is null
        assertNull(need);
    }

    @Test
    public void testNeedExistsTrue() {
        // Check if an existing need ID is found in the DAO
        boolean exists = needFileDAO.needExists(2L);

        // Verify the result is true
        assertEquals(true, exists);
    }

    @Test
    public void testNeedExistsFalse() {
        // Check if a non-existing need ID is found in the DAO
        boolean exists = needFileDAO.needExists(999L);

        // Verify the result is false
        assertEquals(false, exists);
    }

    @Test
    public void testCreateNeed() {
        // Create a new need with ID 0 (DAO should generate a new ID)
        Need need = new Need(0L, "School Supplies", 50, 15, 0, "Education", "Notebooks and pens", Priority.LOW);

        // Attempt to create the need in the DAO
        Need result = assertDoesNotThrow(() -> needFileDAO.createNeed(need),
                                "Unexpected exception thrown");

        // Check that the returned need is not null
        assertNotNull(result);

        // Retrieve the newly created need using its generated ID
        Need actual = needFileDAO.getNeed(result.getID());

        // Verify the stored need is not null
        assertNotNull(actual);

        // Check that all fields match the original need data.
        // Gotta check manually because we're intentionally
        // skipping the ID.
        assertEquals(need.getName(), actual.getName());
        assertEquals(need.getCost(), actual.getCost());
        assertEquals(need.getQuantityDesired(), actual.getQuantityDesired());
        assertEquals(need.getCategory(), actual.getCategory());
        assertEquals(need.getDescription(), actual.getDescription());
    }

    @Test
    public void testUpdateNeed() {
        // Create an updated need with an existing ID
        Need updatedNeed = new Need(1L, "Food Supplies Updated", 120, 12, 0, "Supplies", "Updated food items", Priority.URGENT);

        // Attempt to update the existing need
        Need result = assertDoesNotThrow(() -> needFileDAO.updateNeed(updatedNeed),
                                "Unexpected exception thrown");

        // Check that the update result is not null
        assertNotNull(result);

        // Retrieve the updated need from the DAO
        Need actual = needFileDAO.getNeed(1L);

        // Verify the stored need matches the updated need
        assertEquals(updatedNeed, actual);
    }

    @Test
    public void testUpdateNeedNotFound() {
        // Create a need with an ID that does not exist
        Need need = new Need(999L, "Nonexistent Need", 10, 1, 0, "Other", "Does not exist", Priority.MEDIUM);

        // Attempt to update the non-existing need
        Need result = assertDoesNotThrow(() -> needFileDAO.updateNeed(need),
                                                "Unexpected exception thrown");

        // Check that the result is null since the need was not found
        assertNull(result);
    }

    @Test
    public void testDeleteNeed() {
        // Attempt to delete an existing need by ID
        boolean result = assertDoesNotThrow(() -> needFileDAO.deleteNeed(1L),
                            "Unexpected exception thrown");

        // Verify the delete operation returned true
        assertEquals(true, result);

        // Check that the number of returned needs decreased by one, but map size stays the same
        assertEquals(testNeeds.length - 1, needFileDAO.getNeeds().length);
    }

    @Test
    public void testSoftDeletion() {
        // Attempt to delete an existing need by ID
        assertDoesNotThrow(() -> needFileDAO.deleteNeed(1L), "Unexpected exception thrown");

        // Need is soft deleted, cannot be retrieve via getNeed
        assertNull(needFileDAO.getNeed(1L));

        // needExists returns false
        assertFalse(needFileDAO.needExists(1L));

        // It is not returned in search either
        Need[] searchResults = needFileDAO.findNeeds(Optional.of("Eggs"), Optional.empty());
        assertEquals(0, searchResults.length);
        
        // It is returned in getDeletedNeeds
        assertEquals(1, assertDoesNotThrow(() -> needFileDAO.getDeletedNeeds().length));

        // However, map still contains it (proof of soft delete)
        assertTrue(needFileDAO.needs.containsKey(1L));
        assertTrue(needFileDAO.needs.get(1L).getIsDeleted());
        
        // Restore it
        assertTrue(assertDoesNotThrow(() -> needFileDAO.restoreNeed(1L)));
        assertTrue(needFileDAO.needExists(1L));
        assertEquals(0, assertDoesNotThrow(() -> needFileDAO.getDeletedNeeds().length));
    }

    @Test
    public void testDeleteNeedNotFound() {
        // Attempt to delete a need that does not exist
        boolean result = assertDoesNotThrow(() -> needFileDAO.deleteNeed(999L),
                                                "Unexpected exception thrown");

        // Verify the delete operation returned false
        assertEquals(false, result);

        // Check that the number of stored needs remains unchanged
        assertEquals(testNeeds.length, needFileDAO.needs.size());
    }

    @Test
    public void testSaveExceptionOnCreate() throws IOException {
        // Force the ObjectMapper to throw an IOException when saving
        doThrow(new IOException())
            .when(mockObjectMapper)
                .writeValue(any(File.class), any(Need[].class));

        // Create a new need to trigger the save operation
        Need need = new Need(0L, "Emergency Supplies", 200, 8, 0, "Emergency", "Critical supplies", Priority.URGENT);

        // Verify that an IOException is thrown during creation
        assertThrows(IOException.class,
                        () -> needFileDAO.createNeed(need),
                        "IOException not thrown");
    }

    @Test
    public void testConstructorException() throws IOException {
        // Create a new mock ObjectMapper that throws on read
        ObjectMapper mockObjectMapper = mock(ObjectMapper.class);

        // Force the mapper to throw an IOException when reading from file
        doThrow(new IOException())
            .when(mockObjectMapper)
                .readValue(new File("doesnt_matter.txt"), Need[].class);

        // Verify that the constructor throws an IOException
        assertThrows(IOException.class,
                        () -> new NeedFileDAO("doesnt_matter.txt", mockObjectMapper),
                        "IOException not thrown");
    }

    @Test
    public void testRestoreNeedNotFound() {
        boolean result = assertDoesNotThrow(() -> needFileDAO.restoreNeed(999L),
        "Unexpected exception thrown");

        assertEquals(false, result);
    }

    @Test
    public void testHardDeleteNeed() {
        boolean result = assertDoesNotThrow(() -> needFileDAO.hardDeleteNeed(1L),
        "Unexpected exception thrown");

        assertEquals(true, result);
        assertEquals(testNeeds.length - 1, needFileDAO.needs.size());
    }

    @Test
    public void testHardDeleteNeedNotFound() {
        boolean result = assertDoesNotThrow(() -> needFileDAO.hardDeleteNeed(999L),
        "Unexpected exception thrown");

        assertEquals(false, result);
        assertEquals(testNeeds.length, needFileDAO.needs.size());
    }

    @Test
    public void testRestoreNeedNotDeleted() {
        boolean result = assertDoesNotThrow(() -> needFileDAO.restoreNeed(1L),
        "Unexpected exception thrown");

        assertEquals(false, result);
    }

    @Test
    public void testUpdateNeedDeleted() {
        assertDoesNotThrow(() -> needFileDAO.deleteNeed(1L), "Unexpected exception thrown");

        Need updatedNeed = new Need(1L, "Flowers Updated", 120, 12, 0, "Plants", "Updated flowers", Priority.URGENT);
        Need result = assertDoesNotThrow(() -> needFileDAO.updateNeed(updatedNeed),
        "Unexpected exception thrown");

        assertNull(result);
    }

    @Test
    public void testDeleteNeedAlreadyDeleted() {
        assertDoesNotThrow(() -> needFileDAO.deleteNeed(1L), "Unexpected exception thrown");

        boolean result = assertDoesNotThrow(() -> needFileDAO.deleteNeed(1L),
        "Unexpected exception thrown");

        assertEquals(false, result);
    }

    @Test
    public void testFindNeedsByPriority() {
        Need[] needs = needFileDAO.findNeeds(Optional.empty(), Optional.of(Priority.URGENT));

        assertEquals(1, needs.length);
        assertEquals(testNeeds[0], needs[0]);
    }
}
