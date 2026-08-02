package com.ufund.api.ufundapi.persistence;

import java.io.IOException;

import com.ufund.api.ufundapi.model.CheckoutBasket;

/**
 * Defines the interface for CheckoutBasket object persistence
 * 
 * @author Orion M
 */
public interface CheckoutBasketDAO {
    /**
     * Retrieves all {@linkplain CheckoutBasket checkout baskets}
     * 
     * @return An array of {@link CheckoutBasket checkoutBasket} objects, may be empty
     * 
     * @throws IOException if an issue with underlying storage
     */
    CheckoutBasket[] getCheckoutBaskets() throws IOException;

    /**
     * Checks if a given {@linkplain CheckoutBasket checkout basket} with the given id exists
     * 
     * @param id The id of the {@link CheckoutBasket checkout basket} to check
     * 
     * @return status of object exists with the matching id
     * <br>
     * false if no {@link CheckoutBasket checkout basket} with a matching id is found
     * 
     * @throws IOException if an issue with underlying storage
     */
    boolean checkoutBasketExists(long user_id) throws IOException;

    /**
     * Retrieves a {@linkplain CheckoutBasket checkout basket} with the given id
     * 
     * @param id The id of the {@link CheckoutBasket checkout basket} to get
     * 
     * @return a {@link CheckoutBasket checkout basket} object with the matching id
     * <br>
     * null if no {@link CheckoutBasket checkout basket} with a matching id is found
     * 
     * @throws IOException if an issue with underlying storage
     */
    CheckoutBasket getCheckoutBasket(long user_id) throws IOException;

    /**
     * Creates and saves a {@linkplain CheckoutBasket checkout basket}
     * 
     * @param checkout basket {@linkplain CheckoutBasket checkout basket} object to be created and saved
     * <br>
     * The id of the checkout basket object is ignored and a new uniqe id is assigned
     *
     * @return new {@link CheckoutBasket checkout basket} if successful, false otherwise 
     * 
     * @throws IOException if an issue with underlying storage
     */
    CheckoutBasket createCheckoutBasket(CheckoutBasket checkoutBasket) throws IOException;

    /**
     * Updates and saves a {@linkplain CheckoutBasket checkout basket}
     * 
     * @param {@link CheckoutBasket checkout basket} object to be updated and saved
     * 
     * @return updated {@link CheckoutBasket checkout basket} if successful, null if
     * {@link CheckoutBasket checkout basket} could not be found
     * 
     * @throws IOException if underlying storage cannot be accessed
     */
    CheckoutBasket updateCheckoutBasket(CheckoutBasket checkoutBasket) throws IOException;

    /**
     * Deletes a {@linkplain CheckoutBasket checkout basket} with the given id
     * 
     * @param id The id of the {@link CheckoutBasket checkout basket}
     * 
     * @return true if the {@link CheckoutBasket checkout basket} was deleted
     * <br>
     * false if checkout basket with the given id does not exist
     * 
     * @throws IOException if underlying storage cannot be accessed
     */
    boolean deleteCheckoutBasket(long user_id) throws IOException;
}
