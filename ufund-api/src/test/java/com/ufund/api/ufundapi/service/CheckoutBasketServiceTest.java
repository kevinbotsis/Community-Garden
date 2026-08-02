package com.ufund.api.ufundapi.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;

import java.io.IOException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.ufund.api.ufundapi.model.CheckoutBasket;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.Priority;
import com.ufund.api.ufundapi.model.User;
import com.ufund.api.ufundapi.persistence.CheckoutBasketDAO;
import com.ufund.api.ufundapi.persistence.NeedFileDAO;
import com.ufund.api.ufundapi.persistence.Snowflake;
import com.ufund.api.ufundapi.persistence.UserFileDAO;

/**
 * The unit test suite for the CheckoutBasketService class
 *
 * @author Sahil Bachu
 */
@Tag("Service-tier")
public class CheckoutBasketServiceTest {

    private CheckoutBasketService checkoutBasketService;
    private CheckoutBasketDAO mockBasketDAO;
    private NeedFileDAO mockNeedFileDAO;
    private UserFileDAO mockUserFileDAO;

    @BeforeEach
    public void setupCheckoutBasketService() {
        mockBasketDAO = mock(CheckoutBasketDAO.class);
        mockNeedFileDAO = mock(NeedFileDAO.class);
        mockUserFileDAO = mock(UserFileDAO.class);
        checkoutBasketService = new CheckoutBasketService(mockBasketDAO, mockNeedFileDAO, mockUserFileDAO);
    }

    @Test
    public void testGetCheckoutBaskets() throws IOException {
        // Setup
        CheckoutBasket[] expected = {
            new CheckoutBasket(2L, new long[]{1L}, new int[]{1})
        };

        when(mockBasketDAO.getCheckoutBaskets()).thenReturn(expected);

        // Invoke
        CheckoutBasket[] actual = checkoutBasketService.getCheckoutBaskets();

        // Analyze
        assertEquals(expected.length, actual.length);
        verify(mockBasketDAO).getCheckoutBaskets();
    }

    @Test
    public void testGetCheckoutBasket() throws IOException {
        // Setup
        CheckoutBasket expected = new CheckoutBasket(2L, new long[]{1L}, new int[]{1});

        when(mockBasketDAO.getCheckoutBasket(2L)).thenReturn(expected);

        // Invoke
        CheckoutBasket actual = checkoutBasketService.getCheckoutBasket(2L);

        // Analyze
        assertEquals(expected, actual);
        verify(mockBasketDAO).getCheckoutBasket(2L);
    }

    @Test
    public void testCheckoutBasketExistsTrue() throws IOException {
        // Setup
        CheckoutBasket basket = new CheckoutBasket(2L, new long[]{1L}, new int[]{1});

        when(mockBasketDAO.checkoutBasketExists(2L)).thenReturn(true);

        // Invoke
        boolean exists = checkoutBasketService.checkoutBasketExists(basket);

        // Analyze
        assertTrue(exists);
        verify(mockBasketDAO).checkoutBasketExists(2L);
    }

    @Test
    public void testCreateCheckoutBasket() throws IOException {
        // Setup
        CheckoutBasket basket = new CheckoutBasket(2L, new long[]{1L}, new int[]{1});

        when(mockBasketDAO.createCheckoutBasket(basket)).thenReturn(basket);

        // Invoke
        CheckoutBasket actual = checkoutBasketService.createCheckoutBasket(basket);

        // Analyze
        assertEquals(basket, actual);
        verify(mockBasketDAO).createCheckoutBasket(basket);
    }

    @Test
    public void testUpdateCheckoutBasket() throws IOException {
        // Setup
        CheckoutBasket basket = new CheckoutBasket(2L, new long[]{1L}, new int[]{1});

        when(mockBasketDAO.updateCheckoutBasket(basket)).thenReturn(basket);

        // Invoke
        CheckoutBasket actual = checkoutBasketService.updateCheckoutBasket(basket);

        // Analyze
        assertEquals(basket, actual);
        verify(mockBasketDAO).updateCheckoutBasket(basket);
    }

    @Test
    public void testDeleteCheckoutBasket() throws IOException {
        // Setup
        CheckoutBasket basket = new CheckoutBasket(2L, new long[]{1L}, new int[]{1});

        when(mockBasketDAO.deleteCheckoutBasket(2L)).thenReturn(true);

        // Invoke
        boolean deleted = checkoutBasketService.deleteCheckoutBasket(basket);

        // Analyze
        assertTrue(deleted);
        verify(mockBasketDAO).deleteCheckoutBasket(2L);
    }

    @Test
    public void testGetCheckoutBasketOwner() throws IOException {
        // Setup
        CheckoutBasket basket = new CheckoutBasket(2L, new long[]{1L}, new int[]{1});
        User expected = new User(2L, "Kevin", "kevin123", "Password1!");

        when(mockUserFileDAO.getUser(2L)).thenReturn(expected);

        // Invoke
        User actual = checkoutBasketService.getCheckoutBasketOwner(basket);

        // Analyze
        assertEquals(expected, actual);
        verify(mockUserFileDAO).getUser(2L);
    }

    @Test
    public void testAddCheckoutNeed() {
        // Setup
        CheckoutBasket basket = new CheckoutBasket(2L, new long[]{1L}, new int[]{1});
        Need need = new Need(3L, "Blanket", 25, 10, 0, "Supplies", "Warm blanket", Priority.URGENT);

        // Invoke
        checkoutBasketService.addCheckoutNeed(basket, need, 2);

        // Analyze
        assertArrayEquals(new long[]{1L, 3L}, basket.getNeedIDs());
        assertEquals(2, basket.getCheckoutNeeds().length);
        assertEquals(3L, basket.getCheckoutNeeds()[1].need_id);
        assertEquals(2, basket.getCheckoutNeeds()[1].quantity);
    }

    @Test
    public void testRemoveCheckoutNeed() {
        // Setup
        CheckoutBasket basket = new CheckoutBasket(2L, new long[]{1L, 3L}, new int[]{1, 2});
        Need need = new Need(3L, "Blanket", 25, 10, 0, "Supplies", "Warm blanket", Priority.URGENT);

        // Invoke
        checkoutBasketService.removeCheckoutNeed(basket, need, 2);

        // Analyze
        assertArrayEquals(new long[]{1L}, basket.getNeedIDs());
        assertEquals(1, basket.getCheckoutNeeds().length);
        assertEquals(1L, basket.getCheckoutNeeds()[0].need_id);
        assertEquals(1, basket.getCheckoutNeeds()[0].quantity);
    }

    @Test
    public void testEqualTrue() {
        // Setup
        CheckoutBasket basket1 = new CheckoutBasket(2L, new long[]{1L}, new int[]{1});
        CheckoutBasket basket2 = new CheckoutBasket(2L, new long[]{5L}, new int[]{3});

        // Invoke
        boolean result = checkoutBasketService.equal(basket1, basket2);

        // Analyze
        assertTrue(result);
    }

    @Test
    public void testToString() {
        // Setup
        CheckoutBasket basket = new CheckoutBasket(2L, new long[]{1L}, new int[]{1});
        String expected = basket.toString();

        // Invoke
        String actual = checkoutBasketService.toString(basket);

        // Analyze
        assertEquals(expected, actual);
    }

    @Test
    public void testGetCheckoutBasketNeeds() {
        // Setup
        CheckoutBasket basket = new CheckoutBasket(2L, new long[]{3L}, new int[]{2});
        Need need = new Need(3L, "Blanket", 25, 10, 0, "Supplies", "Warm blanket", Priority.URGENT);

        when(mockNeedFileDAO.getNeed(3L)).thenReturn(need);

        // Invoke
        CheckoutBasketService.BasketNeed[] actual = checkoutBasketService.getCheckoutBasketNeeds(basket);

        // Analyze
        assertEquals(1, actual.length);
        assertEquals(need, actual[0].need);
        assertEquals(2, actual[0].quantity);
        verify(mockNeedFileDAO).getNeed(3L);
    }

    @Test
    public void testValidateCheckoutBasketValid() throws IOException {
        // Setup 
        long userId = new Snowflake(UserFileDAO.USER_NODE_ID).nextId();
        long needId = new Snowflake(NeedFileDAO.NEED_NODE_ID).nextId();
        CheckoutBasket basket = new CheckoutBasket(userId, new long[]{needId}, new int[]{1});
        when(mockUserFileDAO.getUser(userId)).thenReturn(mock(User.class));
        when(mockNeedFileDAO.getNeed(needId)).thenReturn(mock(Need.class));

        // Invoke
        String result = checkoutBasketService.validateCheckoutBasket(basket);

        // Analyze
        assertNull(result);
    }

    @Test
    public void testValidateCheckoutBasketInvalidQuantityLow() throws IOException {
        // Setup
        CheckoutBasket basket = new CheckoutBasket(
            new Snowflake(UserFileDAO.USER_NODE_ID).nextId(),
            new long[]{new Snowflake(NeedFileDAO.NEED_NODE_ID).nextId()},
            new int[]{0}
        );

        // Invoke
        String result = checkoutBasketService.validateCheckoutBasket(basket);

        // Analyze
        assertEquals(
            "Amount of item in basket is too little. Expects at least " + CheckoutBasket.MIN_QUANTITY + " amount of item.",
            result
        );
    }

    @Test
    public void testValidateCheckoutBasketInvalidQuantityHigh() throws IOException {
        // Setup
        CheckoutBasket basket = new CheckoutBasket(
            new Snowflake(UserFileDAO.USER_NODE_ID).nextId(),
            new long[]{new Snowflake(NeedFileDAO.NEED_NODE_ID).nextId()},
            new int[]{CheckoutBasket.MAX_QUANTITY + 1}
        );

        // Invoke
        String result = checkoutBasketService.validateCheckoutBasket(basket);

        // Analyze
        assertEquals(
            "Amount of item in basket is too many. Expects at most " + CheckoutBasket.MAX_QUANTITY + " amount of item.",
            result
        );
    }

    @Test
    public void testRemoveCheckoutNeedPartial(){
        CheckoutBasket basket = new CheckoutBasket(2L, new long[]{1L, 3L}, new int[]{1, 5});
        Need need = new Need(3L, "Blanket", 25, 10, 0, "Supplies", "Warm blanket", Priority.URGENT);

        checkoutBasketService.removeCheckoutNeed(basket, need, 2);

        assertEquals(3, basket.getCheckoutNeeds()[1].quantity);
    }

    @Test
    public void testRemoveCheckoutNeedNotInBasket() {
        CheckoutBasket basket = new CheckoutBasket(2L, new long[]{1L}, new int[]{5});
        Need need = new Need(3L, "Blanket", 25, 10, 0, "Supplies", "Warm blanket", Priority.URGENT);

        checkoutBasketService.removeCheckoutNeed(basket, need, 2);

        assertEquals(1, basket.getCheckoutNeeds().length);
        assertEquals(1L, basket.getCheckoutNeeds()[0].need_id);
    }

    @Test
    public void testValidateCheckoutBasketInvalidOwner() throws IOException {
        long userId = new Snowflake(UserFileDAO.USER_NODE_ID).nextId();
        long needId = new Snowflake(NeedFileDAO.NEED_NODE_ID).nextId();
        CheckoutBasket basket = new CheckoutBasket(userId, new long[]{needId}, new int[]{1});
        when(mockUserFileDAO.getUser(userId)).thenReturn(null);

        String result = checkoutBasketService.validateCheckoutBasket(basket);

        assertEquals("Invalid basket owner id.", result);
    }

    @Test
    public void testValidateCheckoutBasketInvalidNeedId() throws IOException {
        long userId = new Snowflake(UserFileDAO.USER_NODE_ID).nextId();
        long needId = new Snowflake(NeedFileDAO.NEED_NODE_ID).nextId();
        CheckoutBasket basket = new CheckoutBasket(userId, new long[]{needId}, new int[]{1});
        when(mockUserFileDAO.getUser(userId)).thenReturn(mock(User.class));
        when(mockNeedFileDAO.getNeed(needId)).thenReturn(null);

        String result = checkoutBasketService.validateCheckoutBasket(basket);

        assertEquals("Invalid need id in basket.", result);
    }

    @Test
    public void testValidateCheckoutBasketInvalidNeedIdSnowflake() throws IOException {
        long userId = new Snowflake(UserFileDAO.USER_NODE_ID).nextId();
        CheckoutBasket basket = new CheckoutBasket(userId, new long[]{0L}, new int[]{1});

        String result = checkoutBasketService.validateCheckoutBasket(basket);

        assertEquals("Invalid need id in basket.", result);
    }
}