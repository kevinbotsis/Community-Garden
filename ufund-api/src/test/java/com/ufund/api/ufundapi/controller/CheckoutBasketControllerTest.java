package com.ufund.api.ufundapi.controller;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.io.IOException;

import com.ufund.api.ufundapi.model.CheckoutBasket;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.User;
import com.ufund.api.ufundapi.service.AuthService;
import com.ufund.api.ufundapi.service.CheckoutBasketService;
import com.ufund.api.ufundapi.service.CheckoutBasketService.BasketNeed;
import com.ufund.api.ufundapi.service.NeedService;
import com.ufund.api.ufundapi.controller.CheckoutBasketController.BasketItemUpdate;

/**
 * The unit tests for CheckoutBasketController class
 * 
 * @author Levi H.
 */
@Tag("Controller-tier")
public class CheckoutBasketControllerTest {

    private CheckoutBasketController checkoutBasketController;
    private CheckoutBasketService mockCheckoutBasketService;
    private AuthService mockAuthService;
    private NeedService mockNeedService;

    private CheckoutBasket testBasket1;
    private CheckoutBasket testBasket2;
    private CheckoutBasket testBasket3;

    private Need testNeed1;
    private Need testNeed2;
    private Need testNeed3;

    private User testUser1;
    private User testUser2;
    private User testUser3;

    /**
     * Set up users, baskets, needs, and behaviors before each test
     * @throws IOException
     */
    @BeforeEach
    public void setUp() throws IOException {
        mockCheckoutBasketService = mock(CheckoutBasketService.class);
        mockAuthService = mock(AuthService.class);
        mockNeedService = mock(NeedService.class);

        testBasket1 = mock(CheckoutBasket.class);
        testBasket2 = mock(CheckoutBasket.class);
        testBasket3 = mock(CheckoutBasket.class);

        testNeed1 = mock(Need.class);
        testNeed2 = mock(Need.class);
        testNeed3 = mock(Need.class);

        testUser1 = mock(User.class);
        testUser2 = mock(User.class);
        testUser3 = mock(User.class);

        when(testUser1.getID()).thenReturn(1L);
        when(testUser2.getID()).thenReturn(2L);
        when(testUser3.getID()).thenReturn(3L);

        when(testBasket1.getUserID()).thenReturn(1L);
        when(testBasket2.getUserID()).thenReturn(2L);
        when(testBasket3.getUserID()).thenReturn(3L);

        when(testNeed1.getID()).thenReturn(10L);
        when(testNeed2.getID()).thenReturn(20L);
        when(testNeed3.getID()).thenReturn(30L);

        when(testNeed1.getQuantityDesired()).thenReturn(10);
        when(testNeed2.getQuantityDesired()).thenReturn(20);
        when(testNeed3.getQuantityDesired()).thenReturn(30);

        when(mockCheckoutBasketService.getCheckoutBasketOwner(testBasket1)).thenReturn(testUser1);
        when(mockCheckoutBasketService.getCheckoutBasketOwner(testBasket2)).thenReturn(testUser2);
        when(mockCheckoutBasketService.getCheckoutBasketOwner(testBasket3)).thenReturn(testUser3);

        checkoutBasketController = new CheckoutBasketController(
            mockCheckoutBasketService,
            mockAuthService,
            mockNeedService
        );
    }

    /**
     * Test getting a checkout basket with a valid session key and user id
     * @throws IOException
     */
    @Test
    public void testGetCheckoutBasket() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockCheckoutBasketService.getCheckoutBasket(1L)).thenReturn(testBasket1);

        ResponseEntity<?> response = checkoutBasketController.getCheckoutBasket(1L, "session-1");

        assertEquals(new ResponseEntity<>(testBasket1, HttpStatus.OK), response);
    }

    /**
     * Test getting a checkout basket with an invalid session key
     * @throws IOException
     */
    @Test
    public void testGetCheckoutBasketUnauthorized() throws IOException {
        when(mockAuthService.isAuthenticated("bad-session")).thenReturn(null);

        ResponseEntity<?> response = checkoutBasketController.getCheckoutBasket(1L, "bad-session");

        assertEquals(new ResponseEntity<>("User is unauthorized", HttpStatus.UNAUTHORIZED), response);
    }

    /**
     * Test getting a checkout basket with a session key that belongs to a different user
     * @throws IOException
     */
    @Test
    public void testGetCheckoutBasketWrongUser() throws IOException {
        when(mockAuthService.isAuthenticated("session-2")).thenReturn(2L);

        ResponseEntity<?> response = checkoutBasketController.getCheckoutBasket(1L, "session-2");

        assertEquals(new ResponseEntity<>("User is unauthorized", HttpStatus.UNAUTHORIZED), response);
    }

    /**
     * Test getting a checkout basket that does not exist
     * @throws IOException
     */
    @Test
    public void testGetCheckoutBasketNotFound() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockCheckoutBasketService.getCheckoutBasket(1L)).thenReturn(null);

        ResponseEntity<?> response = checkoutBasketController.getCheckoutBasket(1L, "session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.NOT_FOUND), response);
    }

    /**
     * Test getting all checkout baskets with a valid session key
     * @throws IOException
     */
    @Test
    public void testGetCheckoutBaskets() throws IOException {
        CheckoutBasket[] baskets = { testBasket1, testBasket2, testBasket3 };

        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockCheckoutBasketService.getCheckoutBaskets()).thenReturn(baskets);

        ResponseEntity<?> response = checkoutBasketController.getCheckoutBasket("session-1");

        assertEquals(new ResponseEntity<>(baskets, HttpStatus.OK), response);
    }

    /**
     * Test getting all checkout baskets with an invalid session key
     * @throws IOException
     */
    @Test
    public void testGetCheckoutBasketsUnauthorized() throws IOException {
        when(mockAuthService.isAuthenticated("bad-session")).thenReturn(null);

        ResponseEntity<?> response = checkoutBasketController.getCheckoutBasket("bad-session");

        assertEquals(new ResponseEntity<>("User is unauthorized", HttpStatus.UNAUTHORIZED), response);
    }

    /**
     * Test creating a checkout basket with a valid session key and user id
     * @throws IOException
     */
    @Test
    public void testCreateCheckoutBasket() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockCheckoutBasketService.validateCheckoutBasket(testBasket1)).thenReturn(null);
        when(mockCheckoutBasketService.getCheckoutBasket(1L)).thenReturn(null);
        when(mockCheckoutBasketService.createCheckoutBasket(testBasket1)).thenReturn(testBasket1);

        ResponseEntity<?> response = checkoutBasketController.createCheckoutBasket(testBasket1, "session-1");

        assertEquals(new ResponseEntity<>(testBasket1, HttpStatus.CREATED), response);
    }

    /**
     * Test creating a checkout basket with an invalid session key
     * @throws IOException
     */
    @Test
    public void testCreateCheckoutBasketUnauthorized() throws IOException {
        when(mockAuthService.isAuthenticated("bad-session")).thenReturn(null);

        ResponseEntity<?> response = checkoutBasketController.createCheckoutBasket(testBasket1, "bad-session");

        assertEquals(new ResponseEntity<>("User is unauthorized", HttpStatus.UNAUTHORIZED), response);
    }

    /**
     * Test creating a checkout basket for another user
     * @throws IOException
     */
    @Test
    public void testCreateCheckoutBasketWrongUser() throws IOException {
        when(mockAuthService.isAuthenticated("session-2")).thenReturn(2L);

        ResponseEntity<?> response = checkoutBasketController.createCheckoutBasket(testBasket1, "session-2");

        assertEquals(new ResponseEntity<>("User is unauthorized to make a basket for another user", HttpStatus.UNAUTHORIZED), response);
    }

    /**
     * Test creating a checkout basket when the user already has one
     * @throws IOException
     */
    @Test
    public void testCreateCheckoutBasketAlreadyExists() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockCheckoutBasketService.validateCheckoutBasket(testBasket1)).thenReturn(null);
        when(mockCheckoutBasketService.getCheckoutBasket(1L)).thenReturn(testBasket1);

        ResponseEntity<?> response = checkoutBasketController.createCheckoutBasket(testBasket1, "session-1");

        assertEquals(new ResponseEntity<>("User already has a checkout basket", HttpStatus.PRECONDITION_FAILED), response);
    }

    /**
     * Test deleting a checkout basket with a valid session key and user id
     * @throws IOException
     */
    @Test
    public void testDeleteCheckoutBasket() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockCheckoutBasketService.getCheckoutBasket(1L)).thenReturn(testBasket1);
        when(mockCheckoutBasketService.deleteCheckoutBasket(testBasket1)).thenReturn(true);

        ResponseEntity<?> response = checkoutBasketController.deleteCheckoutBasket(1L, "session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.OK), response);
    }

    /**
     * Test deleting a checkout basket with an invalid session key
     * @throws IOException
     */
    @Test
    public void testDeleteCheckoutBasketUnauthorized() throws IOException {
        when(mockAuthService.isAuthenticated("bad-session")).thenReturn(null);

        ResponseEntity<?> response = checkoutBasketController.deleteCheckoutBasket(1L, "bad-session");

        assertEquals(new ResponseEntity<>("User is unauthorized", HttpStatus.UNAUTHORIZED), response);
    }

    /**
     * Test deleting another user's checkout basket
     * @throws IOException
     */
    @Test
    public void testDeleteCheckoutBasketWrongUser() throws IOException {
        when(mockAuthService.isAuthenticated("session-2")).thenReturn(2L);

        ResponseEntity<?> response = checkoutBasketController.deleteCheckoutBasket(1L, "session-2");

        assertEquals(new ResponseEntity<>("User is unauthorized to change a basket for another user", HttpStatus.UNAUTHORIZED), response);
    }

    /**
     * Test deleting a checkout basket that does not exist
     * @throws IOException
     */
    @Test
    public void testDeleteCheckoutBasketNotFound() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockCheckoutBasketService.getCheckoutBasket(1L)).thenReturn(null);

        ResponseEntity<?> response = checkoutBasketController.deleteCheckoutBasket(1L, "session-1");

        assertEquals(new ResponseEntity<>("User does not have a funding basket", HttpStatus.NOT_FOUND), response);
    }

    /**
     * Test checking out a basket with a valid session key and enough stock
     * @throws IOException
     */
    @Test
    public void testCheckout() throws IOException {
        BasketNeed[] basketNeeds = {
            new BasketNeed(testNeed1, 2),
            new BasketNeed(testNeed2, 3)
        };

        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockCheckoutBasketService.getCheckoutBasket(1L)).thenReturn(testBasket1);
        when(mockCheckoutBasketService.getCheckoutBasketNeeds(testBasket1)).thenReturn(basketNeeds);
        when(mockNeedService.getNeed(10L)).thenReturn(testNeed1);
        when(mockNeedService.getNeed(20L)).thenReturn(testNeed2);
        when(mockCheckoutBasketService.deleteCheckoutBasket(testBasket1)).thenReturn(true);

        ResponseEntity<?> response = checkoutBasketController.checkout(1L, "session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.OK), response);
    }

    /**
     * Test checking out a basket with an invalid session key
     * @throws IOException
     */
    @Test
    public void testCheckoutUnauthorized() throws IOException {
        when(mockAuthService.isAuthenticated("bad-session")).thenReturn(null);

        ResponseEntity<?> response = checkoutBasketController.checkout(1L, "bad-session");

        assertEquals(new ResponseEntity<>("User is unauthorized", HttpStatus.UNAUTHORIZED), response);
    }

    /**
     * Test checking out a basket that does not exist
     * @throws IOException
     */
    @Test
    public void testCheckoutBasketNotFound() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockCheckoutBasketService.getCheckoutBasket(1L)).thenReturn(null);

        ResponseEntity<?> response = checkoutBasketController.checkout(1L, "session-1");

        assertEquals(new ResponseEntity<>("User does not have a funding basket", HttpStatus.NOT_FOUND), response);
    }

    /**
     * Test checking out a basket when a need no longer exists in the cupboard
     * @throws IOException
     */
    @Test
    public void testCheckoutNeedNotFound() throws IOException {
        BasketNeed[] basketNeeds = { new BasketNeed(testNeed1, 2) };

        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockCheckoutBasketService.getCheckoutBasket(1L)).thenReturn(testBasket1);
        when(mockCheckoutBasketService.getCheckoutBasketNeeds(testBasket1)).thenReturn(basketNeeds);
        when(mockNeedService.getNeed(10L)).thenReturn(null);

        ResponseEntity<?> response = checkoutBasketController.checkout(1L, "session-1");

        assertEquals(new ResponseEntity<>("Need no longer exists: " + testNeed1.getName(), HttpStatus.NOT_FOUND), response);
    }

    /**
    * Test adding a need to the checkout basket with a valid session key
    * @throws IOException
    */
    @Test
    public void testAddCheckoutNeed() throws IOException {
        BasketItemUpdate basketUpdate = new BasketItemUpdate();
        basketUpdate.need = testNeed1;
        basketUpdate.quantity = 5;

        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockNeedService.getNeed(10L)).thenReturn(testNeed1);
        when(mockCheckoutBasketService.getCheckoutBasket(1L)).thenReturn(testBasket1);
        when(mockCheckoutBasketService.validateCheckoutBasket(testBasket1)).thenReturn(null);
        when(mockCheckoutBasketService.updateCheckoutBasket(testBasket1)).thenReturn(testBasket1);

        ResponseEntity<?> response = checkoutBasketController.addCheckoutNeed(basketUpdate, "session-1");

        assertEquals(new ResponseEntity<>(testBasket1, HttpStatus.OK), response);
    }

    /**
     * Test adding to checkout basket with invalid session key
     * @throws IOException
     */
    @Test
    public void testAddCheckoutNeedUnauthorized() throws IOException{
        BasketItemUpdate basketUpdate = new BasketItemUpdate();
        basketUpdate.need = testNeed1;
        basketUpdate.quantity = 5;

        when(mockAuthService.isAuthenticated("bad-session")).thenReturn(null);

        ResponseEntity<?> response = checkoutBasketController.addCheckoutNeed(basketUpdate, "bad-session");

        assertEquals(new ResponseEntity<>("User is unauthorized", HttpStatus.UNAUTHORIZED), response);
    }

    /**
     * Test adding to checkout basket that doesn't exist
     * @throws IOException
     */
    @Test
    public void testAddCheckoutNeedNotFound() throws IOException{
        BasketItemUpdate basketUpdate = new BasketItemUpdate();
        basketUpdate.need = testNeed1;
        basketUpdate.quantity = 5;

        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockNeedService.getNeed(10L)).thenReturn(null);

        ResponseEntity<?> response = checkoutBasketController.addCheckoutNeed(basketUpdate, "session-1");

        assertEquals(new ResponseEntity<>("Need no longer exists.", HttpStatus.NOT_FOUND), response);
    }

    /**
     * Test adding a null need to checkout
     * @throws IOException
     */
    @Test
    public void testAddCheckoutNullNeed() throws IOException {
        BasketItemUpdate basketUpdate = new BasketItemUpdate();
        basketUpdate.need = null;
        basketUpdate.quantity = 5;

        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);

        ResponseEntity<?> response = checkoutBasketController.addCheckoutNeed(basketUpdate, "session-1");

        assertEquals(new ResponseEntity<>("Need is required.", HttpStatus.PRECONDITION_FAILED), response);
    }

    /**
    * Test adding a need with a quantity of zero
    * @throws IOException
    */
    @Test
    public void testAddCheckoutNeedZeroQuantity() throws IOException {
        BasketItemUpdate basketUpdate = new BasketItemUpdate();
        basketUpdate.need = testNeed1;
        basketUpdate.quantity = 0;

        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);

        ResponseEntity<?> response = checkoutBasketController.addCheckoutNeed(basketUpdate, "session-1");

        assertEquals(new ResponseEntity<>("Quantity must be at least 1.", HttpStatus.PRECONDITION_FAILED), response);
    }

    /**
    * Test adding a need to the checkout basket when basket is invalid
    * @throws IOException
    */
    @Test
    public void testAddCheckoutNeedValidationFails() throws IOException {
        BasketItemUpdate basketUpdate = new BasketItemUpdate();
        basketUpdate.need = testNeed1;
        basketUpdate.quantity = 5;

        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockNeedService.getNeed(10L)).thenReturn(testNeed1);
        when(mockCheckoutBasketService.getCheckoutBasket(1L)).thenReturn(testBasket1);
        when(mockCheckoutBasketService.validateCheckoutBasket(testBasket1)).thenReturn("Basket is invalid.");

        ResponseEntity<?> response = checkoutBasketController.addCheckoutNeed(basketUpdate, "session-1");

        assertEquals(new ResponseEntity<>("Basket is invalid.", HttpStatus.PRECONDITION_FAILED), response);
    }

    /**
     * Tests creating a new basket when need is added and user doesn't have a basket
     * @throws IOException
     */
    @Test
    public void testAddCheckoutNeedCreatesNewBasket() throws IOException {
        BasketItemUpdate basketUpdate = new BasketItemUpdate();
        basketUpdate.need = testNeed1;
        basketUpdate.quantity = 5;

        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockNeedService.getNeed(10L)).thenReturn(testNeed1);
        when(mockCheckoutBasketService.getCheckoutBasket(1L)).thenReturn(null);
        when(mockCheckoutBasketService.validateCheckoutBasket(any())).thenReturn(null);
        when(mockCheckoutBasketService.createCheckoutBasket(any())).thenReturn(testBasket1);

        ResponseEntity<?> response = checkoutBasketController.addCheckoutNeed(basketUpdate, "session-1");

        assertEquals(new ResponseEntity<>(testBasket1, HttpStatus.OK), response);
    }

    /**
     * Test checking out a basket for another user
     * @throws IOException
     */
    @Test
    public void testCheckoutWrongUser() throws IOException {
        when(mockAuthService.isAuthenticated("session-2")).thenReturn(2L);

        ResponseEntity<?> response = checkoutBasketController.checkout(1L, "session-2");

        assertEquals(new ResponseEntity<>("User is unauthorized to change a basket for another user", HttpStatus.UNAUTHORIZED), response);
    }

    /**
     * Test checking out a basket when a need has exactly enough stock and is deleted after
     * @throws IOException
     */
    @Test
    public void testCheckoutNeedDeletedWhenStockDepleted() throws IOException {
        BasketNeed[] basketNeeds = { new BasketNeed(testNeed1, 10) };

        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockCheckoutBasketService.getCheckoutBasket(1L)).thenReturn(testBasket1);
        when(mockCheckoutBasketService.getCheckoutBasketNeeds(testBasket1)).thenReturn(basketNeeds);
        when(mockNeedService.getNeed(10L)).thenReturn(testNeed1);
        when(testNeed1.getQuantityDesired()).thenReturn(10);
        when(testNeed1.getQuantityMet()).thenReturn(10);
        when(mockCheckoutBasketService.deleteCheckoutBasket(testBasket1)).thenReturn(true);

        ResponseEntity<?> response = checkoutBasketController.checkout(1L, "session-1");

        verify(mockNeedService).deleteNeed(testNeed1.getID());
        assertEquals(new ResponseEntity<>(HttpStatus.OK), response);
    }

    /**
     * Test removing a need from the checkout basket with a valid session key
     * @throws IOException
     */
    @Test
    public void testRemoveCheckoutNeed() throws IOException {
        BasketItemUpdate basketUpdate = new BasketItemUpdate();
        basketUpdate.need = testNeed1;
        basketUpdate.quantity = 2;

        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockNeedService.getNeed(10L)).thenReturn(testNeed1);
        when(mockCheckoutBasketService.getCheckoutBasket(1L)).thenReturn(testBasket1);
        when(testBasket1.getNeedIDs()).thenReturn(new long[] { 10L });
        when(mockCheckoutBasketService.validateCheckoutBasket(testBasket1)).thenReturn(null);
        when(mockCheckoutBasketService.updateCheckoutBasket(testBasket1)).thenReturn(testBasket1);

        ResponseEntity<?> response = checkoutBasketController.removeCheckoutNeed(basketUpdate, "session-1");

        assertEquals(new ResponseEntity<>(testBasket1, HttpStatus.OK), response);
    }

    /**
     * Test removing a need from the checkout basket with an invalid session key
     * @throws IOException
     */
    @Test
    public void testRemoveCheckoutNeedUnauthorized() throws IOException {
        BasketItemUpdate basketUpdate = new BasketItemUpdate();
        basketUpdate.need = testNeed1;
        basketUpdate.quantity = 2;

        when(mockAuthService.isAuthenticated("bad-session")).thenReturn(null);

        ResponseEntity<?> response = checkoutBasketController.removeCheckoutNeed(basketUpdate, "bad-session");

        assertEquals(new ResponseEntity<>("User is unauthorized", HttpStatus.UNAUTHORIZED), response);
    }

    /**
     * Test removing a need from a checkout basket that does not exist
     * @throws IOException
     */
    @Test
    public void testRemoveCheckoutNeedBasketNotFound() throws IOException {
        BasketItemUpdate basketUpdate = new BasketItemUpdate();
        basketUpdate.need = testNeed1;
        basketUpdate.quantity = 2;

        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockNeedService.getNeed(10L)).thenReturn(testNeed1);
        when(mockCheckoutBasketService.getCheckoutBasket(1L)).thenReturn(null);

        ResponseEntity<?> response = checkoutBasketController.removeCheckoutNeed(basketUpdate, "session-1");

        assertEquals(new ResponseEntity<>("User does not have a funding basket", HttpStatus.NOT_FOUND), response);
    }

    /**
     * Test removing a need that no longer exists from the checkout basket
     * @throws IOException
     */
    @Test
    public void testRemoveCheckoutNeedNotFound() throws IOException {
        BasketItemUpdate basketUpdate = new BasketItemUpdate();
        basketUpdate.need = testNeed1;
        basketUpdate.quantity = 2;

        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockNeedService.getNeed(10L)).thenReturn(null);

        ResponseEntity<?> response = checkoutBasketController.removeCheckoutNeed(basketUpdate, "session-1");

        assertEquals(new ResponseEntity<>("Need no longer exists.", HttpStatus.NOT_FOUND), response);
    }

    /**
     * Test removing from the checkout basket when the basket is invalid
     * @throws IOException
     */
    @Test
    public void testRemoveCheckoutNeedValidationFails() throws IOException {
        BasketItemUpdate basketUpdate = new BasketItemUpdate();
        basketUpdate.need = testNeed1;
        basketUpdate.quantity = 2;

        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockNeedService.getNeed(10L)).thenReturn(testNeed1);
        when(mockCheckoutBasketService.getCheckoutBasket(1L)).thenReturn(testBasket1);
        when(testBasket1.getNeedIDs()).thenReturn(new long[] { 10L });
        when(mockCheckoutBasketService.validateCheckoutBasket(testBasket1)).thenReturn("Basket is invalid.");

        ResponseEntity<?> response = checkoutBasketController.removeCheckoutNeed(basketUpdate, "session-1");

        assertEquals(new ResponseEntity<>("Basket is invalid.", HttpStatus.PRECONDITION_FAILED), response);
    }

    /**
     * Test removing a need with a zero quantity
     * @throws IOException
     */
    @Test
    public void testRemoveCheckoutNeedZeroQuantity() throws IOException {
        BasketItemUpdate basketUpdate = new BasketItemUpdate();
        basketUpdate.need = testNeed1;
        basketUpdate.quantity = 0;

        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);

        ResponseEntity<?> response = checkoutBasketController.removeCheckoutNeed(basketUpdate, "session-1");

        assertEquals(new ResponseEntity<>("Quantity must be at least 1.", HttpStatus.PRECONDITION_FAILED), response);
    }

    /**
     * Test removing a null need from the checkout basket
     * @throws IOException
     */
    @Test
    public void testRemoveCheckoutNeedNullNeed() throws IOException {
        BasketItemUpdate basketUpdate = new BasketItemUpdate();
        basketUpdate.need = null;
        basketUpdate.quantity = 2;

        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);

        ResponseEntity<?> response = checkoutBasketController.removeCheckoutNeed(basketUpdate, "session-1");

        assertEquals(new ResponseEntity<>("Need is required.", HttpStatus.PRECONDITION_FAILED), response);
    }

    /**
     * Test removing the last need from the checkout basket deletes the basket
     * @throws IOException
     */
    @Test
    public void testRemoveCheckoutNeedDeletesEmptyBasket() throws IOException {
        BasketItemUpdate basketUpdate = new BasketItemUpdate();
        basketUpdate.need = testNeed1;
        basketUpdate.quantity = 2;

        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockNeedService.getNeed(10L)).thenReturn(testNeed1);
        when(mockCheckoutBasketService.getCheckoutBasket(1L)).thenReturn(testBasket1);
        when(testBasket1.getNeedIDs()).thenReturn(new long[] {});

        ResponseEntity<?> response = checkoutBasketController.removeCheckoutNeed(basketUpdate, "session-1");

        verify(mockCheckoutBasketService).deleteCheckoutBasket(testBasket1);
        assertEquals(new ResponseEntity<>(testBasket1, HttpStatus.OK), response);
    }

    /**
     * Test updating a checkout basket with a valid session key
     * @throws IOException
     */
    @Test
    public void testUpdateCheckoutBasket() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockCheckoutBasketService.getCheckoutBasket(1L)).thenReturn(testBasket1);
        when(mockCheckoutBasketService.validateCheckoutBasket(testBasket1)).thenReturn(null);
        when(mockCheckoutBasketService.updateCheckoutBasket(testBasket1)).thenReturn(testBasket1);

        ResponseEntity<?> response = checkoutBasketController.updateCheckoutBasket(testBasket1, "session-1");

        assertEquals(new ResponseEntity<>(testBasket1, HttpStatus.OK), response);
    }

    /**
     * Test updating a checkout basket with an invalid session key
     * @throws IOException
     */
    @Test
    public void testUpdateCheckoutBasketUnauthorized() throws IOException {
        when(mockAuthService.isAuthenticated("bad-session")).thenReturn(null);

        ResponseEntity<?> response = checkoutBasketController.updateCheckoutBasket(testBasket1, "bad-session");

        assertEquals(new ResponseEntity<>("User is unauthorized", HttpStatus.UNAUTHORIZED), response);
    }

    /**
     * Test updating a checkout basket that does not exist
     * @throws IOException
     */
    @Test
    public void testUpdateCheckoutBasketNotFound() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockCheckoutBasketService.getCheckoutBasket(1L)).thenReturn(null);

        ResponseEntity<?> response = checkoutBasketController.updateCheckoutBasket(testBasket1, "session-1");

        assertEquals(new ResponseEntity<>("User has no basket to update", HttpStatus.NOT_FOUND), response);
    }

    /**
     * Test updating a checkout basket when validation fails
     * @throws IOException
     */
    @Test
    public void testUpdateCheckoutBasketValidationFails() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockCheckoutBasketService.getCheckoutBasket(1L)).thenReturn(testBasket1);
        when(mockCheckoutBasketService.validateCheckoutBasket(testBasket1)).thenReturn("Basket is invalid.");

        ResponseEntity<?> response = checkoutBasketController.updateCheckoutBasket(testBasket1, "session-1");

        assertEquals(new ResponseEntity<>("Basket is invalid.", HttpStatus.PRECONDITION_FAILED), response);
    }

    /**
     * Test updating another user's checkout basket
     * @throws IOException
     */
    @Test
    public void testUpdateCheckoutBasketWrongUser() throws IOException {
        when(mockAuthService.isAuthenticated("session-2")).thenReturn(2L);
        when(mockCheckoutBasketService.getCheckoutBasket(2L)).thenReturn(testBasket2);
        when(mockCheckoutBasketService.validateCheckoutBasket(testBasket1)).thenReturn(null);

        ResponseEntity<?> response = checkoutBasketController.updateCheckoutBasket(testBasket1, "session-2");

        assertEquals(new ResponseEntity<>("User is unauthorized to change a basket for another user", HttpStatus.UNAUTHORIZED), response);
    }

    /**
     * Test deleting a checkout basket when the delete fails
     * @throws IOException
     */
    @Test
    public void testDeleteCheckoutBasketFails() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockCheckoutBasketService.getCheckoutBasket(1L)).thenReturn(testBasket1);
        when(mockCheckoutBasketService.deleteCheckoutBasket(testBasket1)).thenReturn(false);

        ResponseEntity<?> response = checkoutBasketController.deleteCheckoutBasket(1L, "session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.NOT_FOUND), response);
    }

    /**
     * Test getting all checkout baskets when there are none
     * @throws IOException
     */
    @Test
    public void testGetCheckoutBasketsNotFound() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockCheckoutBasketService.getCheckoutBaskets()).thenReturn(new CheckoutBasket[] {});

        ResponseEntity<?> response = checkoutBasketController.getCheckoutBasket("session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.NOT_FOUND), response);
    }

    /**
     * Test creating a checkout basket when validation fails
     * @throws IOException
     */
    @Test
    public void testCreateCheckoutBasketValidationFails() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockCheckoutBasketService.validateCheckoutBasket(testBasket1)).thenReturn("Basket is invalid.");

        ResponseEntity<?> response = checkoutBasketController.createCheckoutBasket(testBasket1, "session-1");

        assertEquals(new ResponseEntity<>("Basket is invalid.", HttpStatus.PRECONDITION_FAILED), response);
    }

    /**
     * Test getting a checkout basket when an IOException is thrown
     * @throws IOException
     */
    @Test
    public void testGetCheckoutBasketIOException() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockCheckoutBasketService.getCheckoutBasket(1L)).thenThrow(new IOException());

        ResponseEntity<?> response = checkoutBasketController.getCheckoutBasket(1L, "session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR), response);
    }

    /**
     * Test getting all checkout baskets when an IOException is thrown
     * @throws IOException
     */
    @Test
    public void testGetCheckoutBasketsIOException() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockCheckoutBasketService.getCheckoutBaskets()).thenThrow(new IOException());

        ResponseEntity<?> response = checkoutBasketController.getCheckoutBasket("session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR), response);
    }

    /**
     * Test creating a checkout basket when an IOException is thrown
     * @throws IOException
     */
    @Test
    public void testCreateCheckoutBasketIOException() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockCheckoutBasketService.validateCheckoutBasket(testBasket1)).thenReturn(null);
        when(mockCheckoutBasketService.getCheckoutBasket(1L)).thenThrow(new IOException());

        ResponseEntity<?> response = checkoutBasketController.createCheckoutBasket(testBasket1, "session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR), response);
    }

    /**
     * Test deleting a checkout basket when an IOException is thrown
     * @throws IOException
     */
    @Test
    public void testDeleteCheckoutBasketIOException() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockCheckoutBasketService.getCheckoutBasket(1L)).thenThrow(new IOException());

        ResponseEntity<?> response = checkoutBasketController.deleteCheckoutBasket(1L, "session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR), response);
    }

    /**
     * Test checking out a basket when an IOException is thrown
     * @throws IOException
     */
    @Test
    public void testCheckoutIOException() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockCheckoutBasketService.getCheckoutBasket(1L)).thenThrow(new IOException());

        ResponseEntity<?> response = checkoutBasketController.checkout(1L, "session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR), response);
    }

    /**
     * Test adding a need to the checkout basket when an IOException is thrown
     * @throws IOException
     */
    @Test
    public void testAddCheckoutNeedIOException() throws IOException {
        BasketItemUpdate basketUpdate = new BasketItemUpdate();
        basketUpdate.need = testNeed1;
        basketUpdate.quantity = 5;

        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockNeedService.getNeed(10L)).thenThrow(new IOException());

        ResponseEntity<?> response = checkoutBasketController.addCheckoutNeed(basketUpdate, "session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR), response);
    }

    /**
     * Test removing a need from the checkout basket when an IOException is thrown
     * @throws IOException
     */
    @Test
    public void testRemoveCheckoutNeedIOException() throws IOException {
        BasketItemUpdate basketUpdate = new BasketItemUpdate();
        basketUpdate.need = testNeed1;
        basketUpdate.quantity = 2;

        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockNeedService.getNeed(10L)).thenThrow(new IOException());

        ResponseEntity<?> response = checkoutBasketController.removeCheckoutNeed(basketUpdate, "session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR), response);
    }

    /**
     * Test updating a checkout basket when an IOException is thrown
     * @throws IOException
     */
    @Test
    public void testUpdateCheckoutBasketIOException() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockCheckoutBasketService.getCheckoutBasket(1L)).thenThrow(new IOException());

        ResponseEntity<?> response = checkoutBasketController.updateCheckoutBasket(testBasket1, "session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR), response);
    }
    
    /**
     * Test getting an individual checkout basket with null session key
     */
    @Test
    public void testGetIndividualCheckoutBasketNullSession(){
        ResponseEntity<?> response = checkoutBasketController.getCheckoutBasket(testBasket1.getUserID(),null);

        assertEquals(new ResponseEntity<>("User is unauthorized", HttpStatus.UNAUTHORIZED), response);
    }

    /**
     * Test getting an individual checkout basket with null session key
     */
    @Test
    public void testGetCheckoutBasketNullSession(){
        ResponseEntity<?> response = checkoutBasketController.getCheckoutBasket(null);

        assertEquals(new ResponseEntity<>("User is unauthorized", HttpStatus.UNAUTHORIZED), response);
    }

    /**
     * Test creating a checkoutbasket with null session key
     */
    @Test
    public void testCreateCheckoutBasketNullSession(){
        ResponseEntity<?> response = checkoutBasketController.createCheckoutBasket(testBasket1, null);

        assertEquals(new ResponseEntity<>("User is unauthorized", HttpStatus.UNAUTHORIZED), response);
    }

    /**
    * Test creating a checkout basket when the basket owner does not exist
    */
    @Test
    public void testCreateCheckoutBasketInvalidOwner() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockCheckoutBasketService.validateCheckoutBasket(testBasket1)).thenReturn(null);
        when(mockCheckoutBasketService.getCheckoutBasketOwner(testBasket1)).thenReturn(null);

        ResponseEntity<?> response = checkoutBasketController.createCheckoutBasket(testBasket1, "session-1");

        assertEquals(new ResponseEntity<String>("Basket owner does not exist.", HttpStatus.PRECONDITION_FAILED), response);
    }

    /**
     * Test adding to checkout basket with null session key
     */
    @Test
    public void testAddCheckoutNeedNullSession(){
        BasketItemUpdate basketUpdate = new BasketItemUpdate();
        basketUpdate.need = testNeed1;
        basketUpdate.quantity = 2;
        ResponseEntity<?> response = checkoutBasketController.addCheckoutNeed(basketUpdate, null);

        assertEquals(new ResponseEntity<>("User is unauthorized", HttpStatus.UNAUTHORIZED), response);
    }

    /**
     * Test removing from checkout basket with null session key
     */
    @Test
    public void testRemoveCheckoutNeedNullSession(){
        BasketItemUpdate basketUpdate = new BasketItemUpdate();
        basketUpdate.need = testNeed1;
        basketUpdate.quantity = 2;
        ResponseEntity<?> response = checkoutBasketController.removeCheckoutNeed(basketUpdate, null);

        assertEquals(new ResponseEntity<>("User is unauthorized", HttpStatus.UNAUTHORIZED), response);
    }

    /**
     * Test updating checkout basket with null session key
     */
    @Test
    public void testUpdateCheckoutNeedNullSession(){
        ResponseEntity<?> response = checkoutBasketController.updateCheckoutBasket(testBasket1, null);

        assertEquals(new ResponseEntity<>("User is unauthorized", HttpStatus.UNAUTHORIZED), response);
    }

    /**
     * Test delete checkout basket with null session key
     */
    @Test
    public void testDeleteCheckoutBasketNullSession(){
        ResponseEntity<?> response = checkoutBasketController.deleteCheckoutBasket(testBasket1.getUserID(), null);

        assertEquals(new ResponseEntity<>("User is unauthorized", HttpStatus.UNAUTHORIZED), response);
    }

    /**
     * Test checkout with null session key
     */
    @Test
    public void testCheckoutNullSession(){
        ResponseEntity<?> response = checkoutBasketController.checkout(testBasket1.getUserID(), null);

        assertEquals(new ResponseEntity<>("User is unauthorized", HttpStatus.UNAUTHORIZED), response);
    }

    /**
    * Test updating a null checkout basket
    */
    @Test
    public void testUpdateCheckoutBasketNullBasket() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockCheckoutBasketService.getCheckoutBasket(1L)).thenReturn(testBasket1);
        when(mockCheckoutBasketService.validateCheckoutBasket(null)).thenReturn(null);

        ResponseEntity<?> response = checkoutBasketController.updateCheckoutBasket(null, "session-1");

        assertEquals(new ResponseEntity<String>("Checkout basket is required.", HttpStatus.PRECONDITION_FAILED), response);
    }
}
