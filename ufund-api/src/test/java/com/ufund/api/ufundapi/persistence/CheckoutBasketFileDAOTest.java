package com.ufund.api.ufundapi.persistence;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.File;
import java.io.IOException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.ufundapi.model.CheckoutBasket;

/**
 * The unit tests for CheckoutBasketFileDAO class
 *
 * @author Levi H.
 */
@Tag("Persistence-tier")
public class CheckoutBasketFileDAOTest {

    private CheckoutBasketFileDAO checkoutBasketFileDAO;
    private ObjectMapper mockObjectMapper;

    private CheckoutBasket testBasket1;
    private CheckoutBasket testBasket2;
    private CheckoutBasket testBasket3;

    /**
     * Set up baskets and behaviors before each test
     * @throws IOException
     */
    @BeforeEach
    public void setUp() throws IOException {
        mockObjectMapper = mock(ObjectMapper.class);

        testBasket1 = new CheckoutBasket(1L, new long[] { 10L, 20L }, new int[] { 1, 2 });
        testBasket2 = new CheckoutBasket(2L, new long[] { 30L }, new int[] { 3 });
        testBasket3 = new CheckoutBasket(3L, new long[] {}, new int[] {});

        CheckoutBasket[] initialBaskets = { testBasket1, testBasket2, testBasket3 };

        when(mockObjectMapper.readValue(new File("nonexistent_baskets.json"), CheckoutBasket[].class))
            .thenReturn(initialBaskets);

        checkoutBasketFileDAO = new CheckoutBasketFileDAO("nonexistent_baskets.json", mockObjectMapper);
    }

    /**
     * Test getting all checkout baskets
     * @throws IOException
     */
    @Test
    public void testGetCheckoutBaskets() throws IOException {
        CheckoutBasket[] baskets = checkoutBasketFileDAO.getCheckoutBaskets();
        assertEquals(3, baskets.length);
    }

    /**
     * Test getting a checkout basket by user id
     * @throws IOException
     */
    @Test
    public void testGetCheckoutBasket() throws IOException {
        CheckoutBasket basket = checkoutBasketFileDAO.getCheckoutBasket(1L);
        assertEquals(testBasket1, basket);
    }

    /**
     * Test getting a checkout basket that does not exist
     * @throws IOException
     */
    @Test
    public void testGetCheckoutBasketNotFound() throws IOException {
        CheckoutBasket basket = checkoutBasketFileDAO.getCheckoutBasket(9999L);
        assertNull(basket);
    }

    /**
     * Test checking if a checkout basket exists
     * @throws IOException
     */
    @Test
    public void testCheckoutBasketExists() throws IOException {
        boolean exists = checkoutBasketFileDAO.checkoutBasketExists(1L);
        assertTrue(exists);
    }

    /**
     * Test checking if a checkout basket exists when it does not
     * @throws IOException
     */
    @Test
    public void testCheckoutBasketExistsNotFound() throws IOException {
        boolean exists = checkoutBasketFileDAO.checkoutBasketExists(9999L);
        assertFalse(exists);
    }

    /**
     * Test creating a checkout basket
     * @throws IOException
     */
    @Test
    public void testCreateCheckoutBasket() throws IOException {
        CheckoutBasket newBasket = new CheckoutBasket(4L, new long[] { 40L }, new int[] { 4 });

        CheckoutBasket created = checkoutBasketFileDAO.createCheckoutBasket(newBasket);

        assertNotNull(created);
        assertEquals(4L, created.getUserID());
        assertNotNull(checkoutBasketFileDAO.getCheckoutBasket(4L));
    }

    /**
     * Test updating a checkout basket
     * @throws IOException
     */
    @Test
    public void testUpdateCheckoutBasket() throws IOException {
        CheckoutBasket updated = new CheckoutBasket(1L, new long[] { 99L }, new int[] { 9 });

        CheckoutBasket result = checkoutBasketFileDAO.updateCheckoutBasket(updated);

        assertNotNull(result);
        assertEquals(updated, checkoutBasketFileDAO.getCheckoutBasket(1L));
    }

    /**
     * Test updating a checkout basket that does not exist returns null
     * @throws IOException
     */
    @Test
    public void testUpdateCheckoutBasketNotFound() throws IOException {
        CheckoutBasket updated = new CheckoutBasket(9999L, new long[] { 99L }, new int[] { 9 });

        CheckoutBasket result = checkoutBasketFileDAO.updateCheckoutBasket(updated);

        assertNull(result);
    }

    /**
     * Test deleting a checkout basket
     * @throws IOException
     */
    @Test
    public void testDeleteCheckoutBasket() throws IOException {
        boolean deleted = checkoutBasketFileDAO.deleteCheckoutBasket(1L);

        assertTrue(deleted);
        assertNull(checkoutBasketFileDAO.getCheckoutBasket(1L));
    }

    /**
     * Test deleting a checkout basket that does not exist
     * @throws IOException
     */
    @Test
    public void testDeleteCheckoutBasketNotFound() throws IOException {
        boolean deleted = checkoutBasketFileDAO.deleteCheckoutBasket(9999L);
        assertFalse(deleted);
    }

    /**
     * Test if deleting all checkout baskets leaves the cupboard empty
     * @throws IOException
     */
    @Test
    public void testDeleteAllCheckoutBaskets() throws IOException {
        checkoutBasketFileDAO.deleteCheckoutBasket(1L);
        checkoutBasketFileDAO.deleteCheckoutBasket(2L);
        checkoutBasketFileDAO.deleteCheckoutBasket(3L);

        CheckoutBasket[] baskets = checkoutBasketFileDAO.getCheckoutBaskets();

        assertEquals(0, baskets.length);
    }
}