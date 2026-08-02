package com.ufund.api.ufundapi.service;

import java.io.IOException;

import org.springframework.stereotype.Component;

import com.ufund.api.ufundapi.model.CheckoutBasket;
import com.ufund.api.ufundapi.model.CheckoutBasket.CheckoutNeed;
import com.ufund.api.ufundapi.model.CheckoutBasket.ValidationStatus;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.User;
import com.ufund.api.ufundapi.persistence.CheckoutBasketDAO;
import com.ufund.api.ufundapi.persistence.NeedFileDAO;
import com.ufund.api.ufundapi.persistence.UserFileDAO;

/**
 * Allows the CheckoutBasketController to access the CheckoutBasketDAO and converts all functions to 
 * an easier to manage format.
 * 
 * {@literal @}Component Spring annotation instantiates a single instance of this
 * class and injects the instance into other classes as needed
 * 
 * @author Kevin B
 */
@Component
public class CheckoutBasketService {
    // DAO used to handle all persistence operations related to CheckoutBasket objects
    private final CheckoutBasketDAO basketDAO;
    // DAO used to retrieve Need objects when resolving basket contents
    private final NeedFileDAO needFileDAO;
    // DAO used to retrieve User objects (basket owners)
    private final UserFileDAO userFileDAO;

    // Constructor injection of the basketDAO dependency managed by Spring
    public CheckoutBasketService(CheckoutBasketDAO basketDAO, NeedFileDAO needFileDAO, UserFileDAO userFileDAO) {
        this.basketDAO = basketDAO;
        this.needFileDAO = needFileDAO;
        this.userFileDAO = userFileDAO;
    }

    // Wrapper class that pairs a Need object with its quantity inside the basket
    public static final class BasketNeed {
        public Need need;
        public int quantity;

        // Creates a BasketNeed with a specific Need and quantity
        public BasketNeed(Need need, int quantity) {
            this.need = need;
            this.quantity = quantity;
        }
    }

    // Converts internal CheckoutNeed entries into full BasketNeed objects
    // by resolving Need IDs into actual Need objects from the DAO
    public BasketNeed[] getCheckoutBasketNeeds(CheckoutBasket basket){
        CheckoutNeed[] checkoutNeeds = basket.getCheckoutNeeds();
        BasketNeed[] cart = new BasketNeed[checkoutNeeds.length];
        for (int i = 0; i < checkoutNeeds.length; i++){
            Need need = needFileDAO.getNeed(checkoutNeeds[i].need_id);
            cart[i] = new BasketNeed(need, checkoutNeeds[i].quantity);
        }       
        return cart;
    }

    // Adds a Need (with quantity) to the provided basket
    public void addCheckoutNeed(CheckoutBasket basket, Need need, int quantity){
        BasketNeed basketNeed = new BasketNeed(need, quantity);
        CheckoutNeed item = new CheckoutNeed(basketNeed.need.getID(), basketNeed.quantity);
        basket.addCheckoutNeed(item);
    }

    // Removes a Need from the basket by matching its ID
    public void removeCheckoutNeed(CheckoutBasket basket, Need need, int quantity){
        int index = 0;
        long removeID = need.getID();
        for (long id : basket.getNeedIDs()){
            if (id == removeID){
                CheckoutNeed[] needs = basket.getCheckoutNeeds();
                if (needs[index].quantity <= quantity) {
                    basket.removeCheckoutNeed(index);
                } else {
                    needs[index].quantity -= quantity;
                    basket.setCheckoutNeeds(needs);
                }
                break;
            }
            else{
                index += 1;
            }
        };
    }

    // Compares two baskets for equality using model logic
    public boolean equal(CheckoutBasket basket1, CheckoutBasket basket2){
        return basket1.equal(basket2);
    }

    // Returns a string representation of the basket
    public String toString(CheckoutBasket basket){
        return basket.toString();
    }

    // Creates and persists a new CheckoutBasket after validation
    public CheckoutBasket createCheckoutBasket(CheckoutBasket basket) throws IOException{

        // Validate basket before saving
        validateCheckoutBasket(basket);

        // Delegate creation to DAO layer
        CheckoutBasket newBasket = basketDAO.createCheckoutBasket(basket);
        return newBasket;
    }


    // Updates an existing CheckoutBasket in the persistence layer
    public CheckoutBasket updateCheckoutBasket(CheckoutBasket basket) throws IOException{
        CheckoutBasket newBasket = basketDAO.updateCheckoutBasket(basket);
        return newBasket;
    }
    
    // Deletes a CheckoutBasket based on the user ID (basket owner)
    public boolean deleteCheckoutBasket(CheckoutBasket basket) throws IOException{
        long basketID = basket.getUserID();
        return basketDAO.deleteCheckoutBasket(basketID);
    }

    // Checks whether a basket exists for a specific user
    public boolean checkoutBasketExists(CheckoutBasket basket) throws IOException{
        long id = basket.getUserID();
        return basketDAO.checkoutBasketExists(id);
    }

    // Retrieves the User who owns the provided basket
    public User getCheckoutBasketOwner(CheckoutBasket basket) throws IOException{
        User owner = userFileDAO.getUser(basket.getUserID());
        return owner;
    }

    // Retrieves all CheckoutBaskets from the DAO
    public CheckoutBasket[] getCheckoutBaskets() throws IOException{
        return basketDAO.getCheckoutBaskets();
    }
    
     // Retrieves a specific CheckoutBasket by its owner’s user ID
    public CheckoutBasket getCheckoutBasket(long id) throws IOException{
        return basketDAO.getCheckoutBasket(id);
    }

    /**
     * Determines if the given CheckoutBasket is valid, and returns a descriptive
     * error string if it is not.
     * @param basket The CheckoutBasket to validate.
     * @return Null if the basket is valid, otherwise it returns a fully formatted
     * string with the correct error reason. This string is expected to be raised
     * to the request handler and returned as an error response.
     * @throws IOException If there is an underlying issue with the database, or if
     * an invalid state is returned by basket.validateCheckoutBasket(). The latter should never
     * happen.
     */
    public String validateCheckoutBasket(CheckoutBasket basket) throws IOException {
        // Run built-in validation logic defined in the CheckoutBasket model
        ValidationStatus status = CheckoutBasket.validateCheckoutBasket(basket);
        if (status == ValidationStatus.VALID) {
            if (userFileDAO.getUser(basket.getUserID()) == null) {
                return "Invalid basket owner id.";
            }

            for (long needId : basket.getNeedIDs()) {
                if (needFileDAO.getNeed(needId) == null) {
                    return "Invalid need id in basket.";
                }
            }
        }

        // Looks good. Now let's run the user's internal validation method.
        // Switch on the validation status to return a specific error message
        switch (status) {
            case VALID: return null;
            case INVALID_USER_ID: return "Invalid basket owner id.";
            case INVALID_NEED_ID: return "Invalid need id in basket.";
            case INVALID_QUANTITY_LOW: return ("Amount of item in basket is too little. Expects at least " + CheckoutBasket.MIN_QUANTITY + " amount of item.");
            case INVALID_QUANTITY_HIGH: return ("Amount of item in basket is too many. Expects at most " + CheckoutBasket.MAX_QUANTITY + " amount of item.");
            default: throw new IOException ("How did this happen??"); // How did this happen??
        }
    }
}