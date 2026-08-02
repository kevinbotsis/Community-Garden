package com.ufund.api.ufundapi.model;

import java.util.Arrays;
import java.util.logging.Logger;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufund.api.ufundapi.persistence.NeedFileDAO;
import com.ufund.api.ufundapi.persistence.Snowflake;
import com.ufund.api.ufundapi.persistence.UserFileDAO;

/**
 * Represents a CheckoutBasket entity
 * 
 * @author Orion M
 */
public final class CheckoutBasket {
    private static final Logger CHECKOUTBASKET_LOGGER = Logger.getLogger(CheckoutBasket.class.getName());

    // Package private for tests
    static final String STRING_FORMAT = "CheckoutBasket [user_id=%d, need_ids=%s, amounts=%s]";
    
    public static final int DEFAULT_INT = 0;

    public static final int MIN_QUANTITY = 1;
    public static final int MAX_QUANTITY = Need.MAX_QUANTITY_DESIRED;

    public static final int MIN_NEED_COUNT = 1;
    public static final int MAX_NEED_COUNT = 100;
    
    public static enum ValidationStatus {
        VALID,
        INVALID_USER_ID,
        INVALID_NEED_ID,
        INVALID_QUANTITY_LOW,
        INVALID_QUANTITY_HIGH
    }

    public static final class CheckoutNeed {
        public long need_id;
        public int quantity;

        public CheckoutNeed(long need_id, int quantity) {
            this.need_id = need_id;
            this.quantity = quantity;
        }
    }

    // Required
    private long user_id;
    // Required
    private long[] need_ids;
    // Required
    @JsonProperty("quantities") private int[] quantities;

    // TODO: Why are we storing long[] and int[] vals? Why not CheckoutNeed[]?

    
    /**
     * Create a checkout basketwith the given id and name
     * @param user_id The user id of the ccheckout basket's owner
     * @param need_ids The ids of the needs contained in the ccheckout basket
     * @param quantities The quantities of each need in the ccheckout basket
     * 
     * {@literal @}JsonProperty is used in serialization and deserialization
     * of the JSON object to the Java object in mapping the fields.  If a field
     * is not provided in the JSON object, the Java field gets the default Java
     * value, i.e. 0 for int
     */
    public CheckoutBasket(
        @JsonProperty("user_id")        long    user_id,
        @JsonProperty("need_ids")       long[] need_ids,
        @JsonProperty("quantities")     int[] quantities
    ) {
        this.setUserID(user_id);
        this.setNeedIDs(need_ids);
        this.setQuantities(quantities);
    }

    /**
     * Creates a new checkout basketinstance based on an existing user's data.
     * @param user_id The user id of the ccheckout basket's owner
     * @param need_ids The ids of the needs contained in the ccheckout basket
     * @param quantities The quantities of each need in the ccheckout basket
     */
    public CheckoutBasket(long user_id, CheckoutBasket checkoutBasketData) {
        this.setUserID(user_id);
        this.setNeedIDs(checkoutBasketData.getNeedIDs());
        this.setQuantities(checkoutBasketData.getQuantities());
    }

    /**
     * Creates a new checkout basketinstance based on an existing checkout basket's data.
     * @param checkoutBasketData The checkout basket whose data is used to create the new checkout
     */
    public CheckoutBasket(CheckoutBasket checkoutBasketData) {
        this.setUserID(checkoutBasketData.getUserID());
        this.setNeedIDs(checkoutBasketData.getNeedIDs());
        this.setQuantities(checkoutBasketData.getQuantities());
    }

    /**
     * Validates a proposed ID of a user
     * @param user_id The id to be validated
     */
    public static ValidationStatus validateUserID(long user_id) {
        if (Snowflake.getNodeID(user_id) == UserFileDAO.USER_NODE_ID) {
            return ValidationStatus.VALID;
        }
        return ValidationStatus.INVALID_USER_ID;
    }

    /**
     * Validates the proposed need ids of a checkout basket
     * @param need_ids The need ids to be validated
     */
    public static ValidationStatus validateNeedIDs(long[] need_ids) {
        if (need_ids == null) {
            return ValidationStatus.INVALID_NEED_ID;
        }
        for (long need_id : need_ids) {
            if (Snowflake.getNodeID(need_id) != NeedFileDAO.NEED_NODE_ID) {
                return ValidationStatus.INVALID_NEED_ID;
            }
        }
        return ValidationStatus.VALID;
    }

    /**
     * Validates the proposed quantities of a checkout basket
     * @param quantities The quantities to be validated
     */
    public static ValidationStatus validateQuantities(int[] quantities) {
        if (quantities == null) {
            return ValidationStatus.INVALID_QUANTITY_LOW;
        }
        for (int quantity : quantities) {
            if (quantity < MIN_QUANTITY) {
                return ValidationStatus.INVALID_QUANTITY_LOW;
            }
            if (quantity > MAX_QUANTITY) {
                return ValidationStatus.INVALID_QUANTITY_HIGH;
            }
        }
        return ValidationStatus.VALID;
    }

    /**
     * Validates the entirety of a user
     * @param CheckoutBasket The checkout basketto be validated
     */
    public static ValidationStatus validateCheckoutBasket(CheckoutBasket checkoutBasket)
    {
        ValidationStatus status;
        if ((status = validateUserID(checkoutBasket.user_id)) != ValidationStatus.VALID) {
            return status;
        }

        if ((status = validateNeedIDs(checkoutBasket.need_ids)) != ValidationStatus.VALID) {
            return status;
        }

        if ((status = validateQuantities(checkoutBasket.quantities)) != ValidationStatus.VALID) {
            return status;
        }
        
        return ValidationStatus.VALID;
    }

    public static boolean isEqual(CheckoutBasket user1, CheckoutBasket user2) {
        return user1.user_id == user2.user_id;
    }

    /**
     * Sets the ID of the checkout basket- necessary for JSON object to Java object deserialization
     * @param user_id The ID of the user
     */
    private void setUserID(long user_id) {
        CHECKOUTBASKET_LOGGER.warning(String.format("Unchecked ID %d provided for user_id, setting without a check", user_id));
        this.user_id = user_id;
    }

    /**
     * Retrieves the id of the owner
     * @return The id of the owner
     */
    @JsonIgnore
    public long getUserID() { return this.user_id; }

    @JsonGetter("user_id")
    public String getUserIDAsString() {
        return Long.toString(this.user_id);
    }

    /**
     * Sets the need ids of the checkout basket- necessary for JSON object to Java object deserialization
     * @param need_ids The need ids of the checkout basket
     */
    private void setNeedIDs(long[] need_ids) {
        this.need_ids = need_ids;
    }

    /**
     * Retrieves the need ids of the checkout basket
     * @return The need ids of the checkout basket
     */
    @JsonIgnore
    public long[] getNeedIDs() { return this.need_ids; }

    @JsonGetter("need_ids")
    public String[] getNeedIDsAsStrings() {
        String[] ids = new String[this.need_ids.length];
        for (int i = 0; i < this.need_ids.length; i++) {
            ids[i] = Long.toString(this.need_ids[i]);
        }
        return ids;
    }

    /**
     * Sets the quantities of the checkout basket- necessary for JSON object to Java object deserialization
     * @param quantities The quantities of the needs in the checkout basket
     */
    private void setQuantities(int[] quantities) {
        this.quantities = quantities;
    }

    /**
     * Retrieves the quantities of the checkout basket
     * @return The quantities of the checkout basket
     */
    private int[] getQuantities() { return this.quantities; }

    /**
     * Sets the need ids and quantities of the checkout basket based on an array of CheckoutNeeds
     * @param checkoutNeeds The array of CheckoutNeeds containing the need ids and quantities to be set
     */
    public void setCheckoutNeeds(CheckoutNeed[] checkoutNeeds) {
        this.need_ids = new long[checkoutNeeds.length];
        this.quantities = new int[checkoutNeeds.length];
        
        for (int i = 0; i < need_ids.length; i++) {
            this.need_ids[i] = checkoutNeeds[i].need_id;
            this.quantities[i] = checkoutNeeds[i].quantity;
        }
    }

    /**
     * Retrieves the need ids and quantities of the checkout basket as an array of CheckoutNeeds
     * @return The need ids and quantities of the checkout basket as an array of CheckoutNeeds
     */
    public CheckoutNeed[] getCheckoutNeeds() {
        CheckoutNeed[] checkoutNeeds = new CheckoutNeed[need_ids.length];
        for (int i = 0; i < need_ids.length; i++) {
            checkoutNeeds[i] = new CheckoutNeed(need_ids[i], quantities[i]);
        }
        return checkoutNeeds;
    }

    public void addCheckoutNeed(CheckoutNeed checkoutNeed) {

        // Before we allocate any new space, see if an existing need
        // with this ID is already in the basket.

        for (int i = 0; i < need_ids.length; i++) {
            long id = need_ids[i];
            if (id == checkoutNeed.need_id) {
                // We already have a need of this ID in the basket, so
                // all we need to do is increase the quantity.
                quantities[i] += checkoutNeed.quantity;
                return; // Cave Johnson, we're done here. -KG
            }
        }

        // If we got to this point, then checkoutNeed doesn't already
        // exist in our basket. So let's reallocate.
        need_ids = Arrays.copyOf(need_ids, need_ids.length + 1);
        quantities = Arrays.copyOf(quantities, quantities.length + 1);

        // And add our new entry.
        need_ids[need_ids.length - 1] = checkoutNeed.need_id;
        quantities[quantities.length - 1] = checkoutNeed.quantity;
    }

    /**
     * Removes a checkout need from the checkout basket based on the index of the need in the need_ids and quantities arrays
     * @param index The index of the need to be removed in the need_ids and quantities
     */
    public void removeCheckoutNeed(int index) {
        if (index < 0 || index >= need_ids.length) {
            throw new IndexOutOfBoundsException(String.format("Index %d is out of bounds for checkout needs of length %d", index, need_ids.length));
        }
        long[] new_need_ids = new long[need_ids.length - 1];
        int[] new_quantities = new int[quantities.length - 1];
        for (int i = 0; i < index; i++) {
            new_need_ids[i] = need_ids[i];
            new_quantities[i] = quantities[i];
        }
        for (int i = index + 1; i < need_ids.length; i++) {
            new_need_ids[i - 1] = need_ids[i];
            new_quantities[i - 1] = quantities[i];
        }
        this.need_ids = new_need_ids;
        this.quantities = new_quantities;
    }

    /**
     * Checks if the checkout basketis valid
     * @return true if the checkout basketis valid, false otherwise
     */
    public boolean isValid() { return validateCheckoutBasket(this) == ValidationStatus.VALID; }

    /**
     * Checks if this checkout basketis equal to another checkout basketbased on their fields
     * @param other The other checkout basketto be compared
     * @return true if the users are equal, false otherwise
     */
    public boolean equal(CheckoutBasket other) {
        return isEqual(this, other);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return String.format(STRING_FORMAT, user_id, need_ids, quantities);
    }
}