package com.ufund.api.ufundapi.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ufund.api.ufundapi.model.CheckoutBasket;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.service.CheckoutBasketService;
import com.ufund.api.ufundapi.service.CheckoutBasketService.BasketNeed;
import com.ufund.api.ufundapi.service.NeedService;
import com.ufund.api.ufundapi.service.AuthService;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Handles REST API requests for the Checkout Basket resource
 * <p>
 * {@literal @}RestController Spring annotation identifies this class as a REST API
 * method handler to the Spring framework
 * 
 * @author Levi H.
 */

@RestController
@RequestMapping("checkout-basket")
public class CheckoutBasketController {
    private static final Logger LOG = Logger.getLogger(CheckoutBasketController.class.getName());
    
    CheckoutBasketService checkoutBasketService;
    AuthService authService;
    NeedService needService;

    public CheckoutBasketController(CheckoutBasketService checkoutBasketService, AuthService authService, NeedService needService){
        this.checkoutBasketService = checkoutBasketService;
        this.authService = authService;
        this.needService = needService;
    }

    private ResponseEntity<String> unauthorizedBasketOwnerResponse() {
        return new ResponseEntity<String>(
            "User is unauthorized to change a basket for another user",
            HttpStatus.UNAUTHORIZED
        );
    }

    private ResponseEntity<String> invalidBasketOwnerResponse() {
        return new ResponseEntity<String>(
            "Basket owner does not exist.",
            HttpStatus.PRECONDITION_FAILED
        );
    }

    private ResponseEntity<String> invalidBasketUpdateResponse(String message) {
        return new ResponseEntity<String>(message, HttpStatus.PRECONDITION_FAILED);
    }

    private ResponseEntity<String> validateBasketOwner(CheckoutBasket checkoutBasket, Long userId) throws IOException {
        if (checkoutBasket == null) {
            return new ResponseEntity<String>("Checkout basket is required.", HttpStatus.PRECONDITION_FAILED);
        }

        if (checkoutBasket.getUserID() != userId) {
            return unauthorizedBasketOwnerResponse();
        }

        if (checkoutBasketService.getCheckoutBasketOwner(checkoutBasket) == null) {
            return invalidBasketOwnerResponse();
        }

        return null;
    }

    /**
     * Retrieves a specific users checkout basket based on its id
     * @param id The unique id associated with a user
     * @param sessionKey Key to confirm if user has an active session
     * @return A Response Entity containing the specific checkout basket of a user and an OK status
     * or a NOT_FOUND status if the basket does not exist
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getCheckoutBasket(@PathVariable long id, @RequestHeader("Session-Key") String sessionKey){
        LOG.info("GET /checkout-basket/" + id);

        try{
            if(sessionKey == null){
                return new ResponseEntity<String>("User is unauthorized", HttpStatus.UNAUTHORIZED);
            }
            Long userId = authService.isAuthenticated(sessionKey);
            if(userId == null || userId != id){
                return new ResponseEntity<String>("User is unauthorized", HttpStatus.UNAUTHORIZED);
            }
            CheckoutBasket basket = checkoutBasketService.getCheckoutBasket(id);

            if(basket != null) return new ResponseEntity<CheckoutBasket>(basket, HttpStatus.OK);
            else return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch(IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Retrieves all checkout baskets
     * @param sessionKey Key to confirm if user has an active session
     * @return A Response Entity containing an array of all users and an OK status
     * or a NOT_FOUND status if there are no checkout baskets
     */
    @GetMapping("")
    public ResponseEntity<?> getCheckoutBasket(@RequestHeader("Session-Key") String sessionKey){
        LOG.info("GET /checkout-basket");

        try{
            if(sessionKey == null){
                return new ResponseEntity<String>("User is unauthorized", HttpStatus.UNAUTHORIZED);
            }
            Long userId = authService.isAuthenticated(sessionKey);
            if(userId == null){
                return new ResponseEntity<String>("User is unauthorized", HttpStatus.UNAUTHORIZED);
            }

            CheckoutBasket[] basketArray = checkoutBasketService.getCheckoutBaskets();
            if(basketArray.length != 0) return new ResponseEntity<CheckoutBasket[]>(basketArray, HttpStatus.OK);
            else return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch(IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Creates a new checkout basket
     * @param checkoutBasket Checkout basket to be created
     * @param sessionKey Session key of user making a new checkout basket
     * @return A Response Entity containing the new checkout basket and an OK status
     * or an error if the user is not properly authenticated to make the checkout basket
     * or an error if the new checkout basket is not valid
     */
    @PostMapping("")
    public ResponseEntity<?> createCheckoutBasket(@RequestBody CheckoutBasket checkoutBasket, @RequestHeader("Session-Key") String sessionKey){
        LOG.info("POST /checkout-basket " + checkoutBasket);

        try{
            if(sessionKey == null)return new ResponseEntity<String>("User is unauthorized", HttpStatus.UNAUTHORIZED);

            Long userId = authService.isAuthenticated(sessionKey);
            if(userId == null) return new ResponseEntity<String>("User is unauthorized", HttpStatus.UNAUTHORIZED);

            String error = checkoutBasketService.validateCheckoutBasket(checkoutBasket);
            if (error != null) return new ResponseEntity<String>(error, HttpStatus.PRECONDITION_FAILED);

            if (checkoutBasket.getUserID() != userId) {
                return new ResponseEntity<String>("User is unauthorized to make a basket for another user", HttpStatus.UNAUTHORIZED);
            }

            ResponseEntity<String> basketOwnerError = validateBasketOwner(checkoutBasket, userId);
            if (basketOwnerError != null) return basketOwnerError;

            if(checkoutBasketService.getCheckoutBasket(userId) != null) {
                return new ResponseEntity<String>("User already has a checkout basket", HttpStatus.PRECONDITION_FAILED);
            }

            CheckoutBasket newBasket = checkoutBasketService.createCheckoutBasket(checkoutBasket);
            return new ResponseEntity<CheckoutBasket>(newBasket, HttpStatus.CREATED);
        }   catch(IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Adds a need to the checkout basket
     * @param basketUpdate The basket, need, and amount of need to be added to that basket
     * @param sessionKey Session key of the user adding to the checkout basket
     * @return A Response Entity with the updated checkout basket and an OK status
     * or an error if the user is not properly authenicated to change that checkout basket
     */
    @PutMapping("/add")
    public ResponseEntity<?> addCheckoutNeed(@RequestBody BasketItemUpdate basketUpdate, @RequestHeader("Session-Key") String sessionKey){
        LOG.info("PUT /checkout-basket/add" + basketUpdate);

        try{
            Need need = basketUpdate.need;
            int quantity = basketUpdate.quantity;

            if(sessionKey == null)return new ResponseEntity<String>("User is unauthorized", HttpStatus.UNAUTHORIZED);

            Long userId = authService.isAuthenticated(sessionKey);
            if(userId == null) return new ResponseEntity<String>("User is unauthorized", HttpStatus.UNAUTHORIZED);

            if (need == null) return invalidBasketUpdateResponse("Need is required.");
            if (quantity < 1) return invalidBasketUpdateResponse("Quantity must be at least 1.");

            Need existingNeed = needService.getNeed(need.getID());
            if (existingNeed == null) return new ResponseEntity<String>("Need no longer exists.", HttpStatus.NOT_FOUND);

            CheckoutBasket checkoutBasket = checkoutBasketService.getCheckoutBasket(userId);
            boolean isNewBasket = checkoutBasket == null;
            if (isNewBasket) {
                checkoutBasket = new CheckoutBasket(userId, new long[] {}, new int[] {});
            }

            checkoutBasketService.addCheckoutNeed(checkoutBasket, existingNeed, quantity);

            String error = checkoutBasketService.validateCheckoutBasket(checkoutBasket);
            if (error != null) return new ResponseEntity<String>(error, HttpStatus.PRECONDITION_FAILED);

            CheckoutBasket savedBasket = isNewBasket
                ? checkoutBasketService.createCheckoutBasket(checkoutBasket)
                : checkoutBasketService.updateCheckoutBasket(checkoutBasket);

            return new ResponseEntity<CheckoutBasket>(savedBasket, HttpStatus.OK);
        } catch(IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Removes a need from a checkout basket
     * @param basketUpdate The basket, need, and amount of need to be removed from that basket
     * @param sessionKey Session key of the user removing from the checkout basket
     * @return A Response Entity with the updated checkout basket and an OK status
     * or an error if the user is not properly authenicated to change that checkout basket
     */
    @PutMapping("/remove")
    public ResponseEntity<?> removeCheckoutNeed(@RequestBody BasketItemUpdate basketUpdate, @RequestHeader("Session-Key") String sessionKey){
        LOG.info("PUT /checkout-basket/remove" + basketUpdate);

        try{
            Need need = basketUpdate.need;
            int quantity = basketUpdate.quantity;

            if(sessionKey == null)return new ResponseEntity<String>("User is unauthorized", HttpStatus.UNAUTHORIZED);

            Long userId = authService.isAuthenticated(sessionKey);
            if(userId == null) return new ResponseEntity<String>("User is unauthorized", HttpStatus.UNAUTHORIZED);

            if (need == null) return invalidBasketUpdateResponse("Need is required.");
            if (quantity < 1) return invalidBasketUpdateResponse("Quantity must be at least 1.");

            Need existingNeed = needService.getNeed(need.getID());
            if (existingNeed == null) return new ResponseEntity<String>("Need no longer exists.", HttpStatus.NOT_FOUND);

            CheckoutBasket checkoutBasket = checkoutBasketService.getCheckoutBasket(userId);
            if (checkoutBasket == null) {
                return new ResponseEntity<String>("User does not have a funding basket", HttpStatus.NOT_FOUND);
            }

            checkoutBasketService.removeCheckoutNeed(checkoutBasket, existingNeed, quantity);

            if (checkoutBasket.getNeedIDs().length == 0) {
                checkoutBasketService.deleteCheckoutBasket(checkoutBasket);
                return new ResponseEntity<CheckoutBasket>(checkoutBasket, HttpStatus.OK);
            }

            String error = checkoutBasketService.validateCheckoutBasket(checkoutBasket);
            if (error != null) return new ResponseEntity<String>(error, HttpStatus.PRECONDITION_FAILED);

            CheckoutBasket updatedBasket = checkoutBasketService.updateCheckoutBasket(checkoutBasket);
            return new ResponseEntity<CheckoutBasket>(updatedBasket, HttpStatus.OK);
        } catch(IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Updates a checkout basket
     * @param checkoutBasket The updated checkout basket
     * @param sessionKey Session key of the user changing the checkout basket
     * @return A Response Entity containing the updated checkout basket and an OK status
     * or a NOT_FOUND status if the checkout basket does not exist
     * or an error if the checkout basket is not valid
     * or an UNAUTHORIZED status if the session key is not authorized to update that checkout basket
     */
    @PutMapping("/update")
    public ResponseEntity<?> updateCheckoutBasket(@RequestBody CheckoutBasket checkoutBasket, @RequestHeader("Session-Key") String sessionKey){
        LOG.info("PUT /checkout-basket/update" + checkoutBasket);
        
        try{
            if(sessionKey == null)return new ResponseEntity<String>("User is unauthorized", HttpStatus.UNAUTHORIZED);

            Long userId = authService.isAuthenticated(sessionKey);
            if(userId == null) return new ResponseEntity<String>("User is unauthorized", HttpStatus.UNAUTHORIZED);

            if(checkoutBasketService.getCheckoutBasket(userId) != null){
                String error = checkoutBasketService.validateCheckoutBasket(checkoutBasket);
                if(error != null) return new ResponseEntity<String>(error, HttpStatus.PRECONDITION_FAILED);

                ResponseEntity<String> basketOwnerError = validateBasketOwner(checkoutBasket, userId);
                if (basketOwnerError != null) return basketOwnerError;

                CheckoutBasket updatedBasket = checkoutBasketService.updateCheckoutBasket(checkoutBasket);
                return new ResponseEntity<CheckoutBasket>(updatedBasket, HttpStatus.OK);
            } else {
                return new ResponseEntity<String>("User has no basket to update", HttpStatus.NOT_FOUND);
            }
        } catch(IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Deletes a checkout basket
     * @param userId id of the user's basket to be deleted
     * @param sessionKey Session key of the user deleting the checkout basket
     * @return A Response Entity with an OK status
     * or a NOT_FOUND status if the checkout basket does not exist
     * or an UNAUTHORIZED status if the session key is not authorized to delete the checkout basket
     */
    @DeleteMapping("/{userId}")
    public ResponseEntity<?> deleteCheckoutBasket(@PathVariable long userId, @RequestHeader("Session-Key") String sessionKey){
        LOG.info("DELETE /checkout-basket/" + userId);

        try{
            if(sessionKey == null)return new ResponseEntity<String>("User is unauthorized", HttpStatus.UNAUTHORIZED);

            Long id = authService.isAuthenticated(sessionKey);
            if(id == null) return new ResponseEntity<String>("User is unauthorized", HttpStatus.UNAUTHORIZED);

            if(id != userId) return new ResponseEntity<String>("User is unauthorized to change a basket for another user", HttpStatus.UNAUTHORIZED);

            CheckoutBasket deletedBasket = checkoutBasketService.getCheckoutBasket(userId);
            if(deletedBasket != null){
                boolean deleted = checkoutBasketService.deleteCheckoutBasket(deletedBasket);
                if(deleted) return new ResponseEntity<>(HttpStatus.OK);
                else return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            } else {
                return new ResponseEntity<String>("User does not have a funding basket", HttpStatus.NOT_FOUND);
            }
        } catch(IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Checksout users current checkout basket
     * @param userId id of user whose basket to checkout
     * @param sessionKey Session key of the user checking out the checkout basket
     * @return A Response Entity with an OK status
     * or a Response Entity with a NOT_FOUND status if checkout basket does not exist
     * or a Response Entity with an UNAUTHORIZED status if sessionKey is not authorized to checkout the basket.
     */
    @PutMapping("/{userId}/checkout")
    public ResponseEntity<?> checkout(@PathVariable long userId, @RequestHeader("Session-Key") String sessionKey){
        LOG.info("PUT /checkout-basket/" + userId + "/checkout");
        try{
            if(sessionKey == null)return new ResponseEntity<String>("User is unauthorized", HttpStatus.UNAUTHORIZED);

            Long id = authService.isAuthenticated(sessionKey);
            if(id == null) return new ResponseEntity<String>("User is unauthorized", HttpStatus.UNAUTHORIZED);

            if(id != userId) return new ResponseEntity<String>("User is unauthorized to change a basket for another user", HttpStatus.UNAUTHORIZED);

            CheckoutBasket basket = checkoutBasketService.getCheckoutBasket(userId);
            if(basket == null) return new ResponseEntity<String>("User does not have a funding basket", HttpStatus.NOT_FOUND);

            BasketNeed[] basketNeeds = checkoutBasketService.getCheckoutBasketNeeds(basket);
            for(BasketNeed basketNeed : basketNeeds){
                Need need = needService.getNeed(basketNeed.need.getID());
                if(need == null) return new ResponseEntity<String>("Need no longer exists: " + basketNeed.need.getName(), HttpStatus.NOT_FOUND);
                need.increaseQuantityMet(basketNeed.quantity);
                needService.updateNeed(need);
                if(need.getQuantityMet() >= need.getQuantityDesired()) needService.deleteNeed(need.getID());
            }

            checkoutBasketService.deleteCheckoutBasket(basket);
            return new ResponseEntity<>(HttpStatus.OK);

        } catch(IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Necessary information to increase or decrease number of a need in a certain basket
     */
    static class BasketItemUpdate{
        @JsonProperty("basket") private CheckoutBasket basket;
        @JsonProperty("need") public Need need;
        @JsonProperty("quantity") public int quantity;
    }
}

