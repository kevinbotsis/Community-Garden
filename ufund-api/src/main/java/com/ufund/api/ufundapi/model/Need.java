package com.ufund.api.ufundapi.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.logging.Logger;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.ufund.api.ufundapi.persistence.NeedFileDAO;
import com.ufund.api.ufundapi.persistence.Snowflake;

/**
 * Represents a Need entity
 * 
 * @author Sahil B, Kevin B, Orion M
 */
public final class Need {
    private static final Logger NEED_LOGGER = Logger.getLogger(Need.class.getName());

    // Package private for tests
    static final String STRING_FORMAT = "Need [id=%d, name=%s, cost=%d, category=%s, description=%s, priority=%s]";
    
    public static final int DEFAULT_INT = 0;
    public static final String DEFAULT_STR = null;
    public static final Priority DEFAULT_PRIO = Priority.LOW;

    public static final int MIN_NAME_CHARS = 1;
    public static final int MAX_NAME_CHARS = 63;
    public static final int MIN_COST = 0;
    public static final int MAX_COST = 1000000;
    public static final int MIN_QUANTITY_DESIRED = 1;
    public static final int MAX_QUANTITY_DESIRED = 1000000;
    public static final int MIN_QUANTITY_MET = 0;
    public static final int MAX_QUANTITY_MET = MAX_QUANTITY_DESIRED;
    public static final int MIN_CATEGORY_CHARS = 0;
    public static final int MAX_CATEGORY_CHARS = 50;
    public static final int MIN_DESCRIPTION_CHARS = 0;
    public static final int MAX_DESCRIPTION_CHARS = 10000;
    public static final String EXPECTED_PRIORITY = "LOW, MEDIUM, HIGH, or URGENT";

    public static enum ValidationStatus {
        // I think this is a better method than converting to a custom string at the service level.
        // Since these messages don't rely on external values, we can just make it an enum property.
        // This means that the paranthesis are back!!! And this time, they're required!
        INVALID_ID                   ("Need has an invalid ID."),
        INVALID_NAME_SHORT           ("Name must be at least " + MIN_NAME_CHARS + " character."),
        INVALID_NAME_LONG            ("Name cannot be more than " + MAX_NAME_CHARS + " characters."),
        INVALID_COST_LOW             ("Cost must be at least $" + MIN_COST + ".00."),
        INVALID_COST_HIGH            ("Cost cannot be more than $" + MAX_COST + ".00."),
        INVALID_QUANTITY_DESIRED_LOW ("Desired quantity must be at least " + MIN_QUANTITY_DESIRED + " item."),
        INVALID_QUANTITY_DESIRED_HIGH("Desired quantity cannot be greater than " + MAX_QUANTITY_DESIRED + " items."),
        INVALID_QUANTITY_MET_LOW     ("Quantity met must be at least " + MIN_QUANTITY_DESIRED + " item."),
        INVALID_QUANTITY_MET_HIGH    ("Quantity met cannot be greater than " + MAX_QUANTITY_DESIRED + " items."),
        INVALID_CATEGORY_SHORT       ("Category must be at least " + MIN_CATEGORY_CHARS + " characters."),
        INVALID_CATEGORY_LONG        ("Category cannot be more than " + MAX_CATEGORY_CHARS + " characters."),
        INVALID_DESCRIPTION_SHORT    ("Description must be at least" + MAX_DESCRIPTION_CHARS + " characters."),
        INVALID_DESCRIPTION_LONG     ("Description cannot be more than " + MAX_DESCRIPTION_CHARS + " characters."),
        INVALID_PRIORITY             ("Priority unset.");

        private final String message;
        private ValidationStatus(String message) { this.message = message; }
        public String getMessage() { return message; }
    }

    @JsonProperty("id")
    @JsonSerialize(using = ToStringSerializer.class)
    private long id; // Required
    
    @JsonProperty("name") private String name;                      // Required
    @JsonProperty("cost") private int cost;                         // Required
    @JsonProperty("quantity_desired") private int quantity_desired; // Required
    @JsonProperty("quantity_met") private int quantity_met;         // Required
    @JsonProperty("priority") private Priority priority;            // Required
    @JsonProperty("category") private String category;              // Optional
    @JsonProperty("description") private String description;        // Optional
    @JsonProperty("lastUpdateTime") private long lastUpdateTime;    // Optional
    @JsonProperty("isDeleted") private boolean isDeleted;           // Optional

    /**
     * Create a need with the given id and name
     * @param id The id of the need
     * @param name The name of the need
     * @param cost The cost of the need
     * @param quantity_desired The quantity_desired of the need
     * @param category The category of the need
     * @param description The description of the need
     * 
     * {@literal @}JsonProperty is used in serialization and deserialization
     * of the JSON object to the Java object in mapping the fields.  If a field
     * is not provided in the JSON object, the Java field gets the default Java
     * value, i.e. 0 for int
     */
    public Need(
        @JsonProperty("id")               long     id,
        @JsonProperty("name")             String   name,
        @JsonProperty("cost")             int      cost,
        @JsonProperty("quantity_desired") int      quantity_desired,
        @JsonProperty("quantity_met")     int      quantity_met,
        @JsonProperty("category")         String   category,
        @JsonProperty("description")      String   description,
        @JsonProperty("priority")         Priority priority
    ) {
        this.setID(id);
        this.setName(name);
        this.setCost(cost);
        this.setQuantityDesired(quantity_desired);
        this.setQuantityMet(quantity_met);
        this.setCategory(category);
        this.setDescription(description);
        this.setPriority(priority);
        this.touch();
    }

    //#region Validation code
    /**
     * Validates a proposed ID of a need
     * @param id The id to be validated
     */
    public static Collection<ValidationStatus> validateID(long id) {
        ArrayList<ValidationStatus> fails = new ArrayList<>();
        if (Snowflake.getNodeID(id) != NeedFileDAO.NEED_NODE_ID) fails.add(ValidationStatus.INVALID_ID);
        return fails;
    }

    /**
     * Validates a proposed name of a need
     * @param String name The name to be validated
     */
    public static Collection<ValidationStatus> validateName(String name) {
        ArrayList<ValidationStatus> fails = new ArrayList<>();
        if (name == null) {
            // We don't go to Ravenholm anymore...
            fails.add(ValidationStatus.INVALID_NAME_SHORT);
            return fails;
        }
        if (name.length() < MIN_NAME_CHARS) fails.add(ValidationStatus.INVALID_NAME_SHORT);
        if (name.length() > MAX_NAME_CHARS) fails.add(ValidationStatus.INVALID_NAME_LONG);
        return fails;
    }

    /**
     * Validates a proposed cost of a need
     * @param int cost The cost to be validated
     */
    public static Collection<ValidationStatus> validateCost(int cost) {
        ArrayList<ValidationStatus> fails = new ArrayList<>();
        if (cost < MIN_COST) fails.add(ValidationStatus.INVALID_COST_LOW);
        if (cost > MAX_COST) fails.add(ValidationStatus.INVALID_COST_HIGH);
        return fails;
    }

    /**
     * Validates a proposed quantity_desired of a need
     * @param int quantity_desired The quantity_desired to be validated
     */
    public static Collection<ValidationStatus> validateQuantityDesired(int quantity_desired) {
        ArrayList<ValidationStatus> fails = new ArrayList<>();
        if (quantity_desired < MIN_QUANTITY_DESIRED) fails.add(ValidationStatus.INVALID_QUANTITY_DESIRED_LOW);
        if (quantity_desired > MAX_QUANTITY_DESIRED) fails.add(ValidationStatus.INVALID_QUANTITY_DESIRED_HIGH);
        return fails;
    }

    /**
    * Validates a proposed quantity_met of a need
    * @param int quantity_met The quantity_met to be validated
    */
    public static Collection<ValidationStatus> validateQuantityMet(int quantity_met) {
        
        ArrayList<ValidationStatus> fails = new ArrayList<>();
        if (quantity_met < MIN_QUANTITY_MET) fails.add(ValidationStatus.INVALID_QUANTITY_MET_LOW);
        if (quantity_met > MAX_QUANTITY_MET) fails.add(ValidationStatus.INVALID_QUANTITY_MET_HIGH);
        return fails;
    }

    /**
     * Validates a proposed category of a need
     * @param String category The category to be validated
     */
    public static Collection<ValidationStatus> validateCategory(String category) {
        ArrayList<ValidationStatus> fails = new ArrayList<>();
        if (category != null) {
            if (category.length() < MIN_CATEGORY_CHARS) fails.add(ValidationStatus.INVALID_CATEGORY_SHORT);
            if (category.length() > MAX_CATEGORY_CHARS) fails.add(ValidationStatus.INVALID_CATEGORY_LONG);
        }
        return fails;
    }

    /**
     * Validates a proposed description of a need
     * @param String description The description to be validated
     */
    public static Collection<ValidationStatus> validateDescription(String description) {
        ArrayList<ValidationStatus> fails = new ArrayList<>();
        if (description != null) {
            if (description.length() < MIN_DESCRIPTION_CHARS) fails.add(ValidationStatus.INVALID_DESCRIPTION_SHORT);
            if (description.length() > MAX_DESCRIPTION_CHARS) fails.add(ValidationStatus.INVALID_DESCRIPTION_LONG);
        }
        return fails;
    }

    public static Collection<ValidationStatus> validatePriority(Priority prio) {
        ArrayList<ValidationStatus> fails = new ArrayList<>();
        if (prio == null) {
            // We don't go to Ravenholm anymore...
            fails.add(ValidationStatus.INVALID_PRIORITY);
            return fails;
        }
        return fails; // Yeah, I know, the line above is redundant. BUT LOOK! If there's more checks IT WON'T BE!
    }

    /**
     * Validates the entirety of a need
     * @param Need The need to be validated
     */
    public static Collection<ValidationStatus> validateNeed(Need need, boolean checkId)
    {
        ArrayList<ValidationStatus> fails = new ArrayList<>();
        if (checkId) fails.addAll(validateID(need.id));
        fails.addAll(validateName(need.name));
        fails.addAll(validateCost(need.cost));
        fails.addAll(validateQuantityDesired(need.quantity_desired));
        fails.addAll(validateQuantityMet(need.quantity_met));
        fails.addAll(validateCategory(need.category));
        fails.addAll(validateDescription(need.description));
        fails.addAll(validatePriority(need.priority));
        return fails;
    }
    //#endregion

    /**
     * Updates the last update time of the need to the current system time in milliseconds since the Unix epoch
     */
    private void touch() {
        this.lastUpdateTime = System.currentTimeMillis();
    }

    /**
     * Sets the ID of the need - necessary for JSON object to Java object deserialization
     * @param id The ID of the need
     */
    private void setID(long id) {
        NEED_LOGGER.warning(String.format("Unchecked ID %d provided for need, setting without a check", id));
        this.id = id;
        this.touch();
    }

    /**
     * Retrieves the id of the need
     * @return The id of the need
     */
    public long getID() { return this.id; }

    /**
     * Sets the name of the need - necessary for JSON object to Java object deserialization
     * @param name The name of the need
     */
    public void setName(String name) {
        // If the user doesn't enter a name from the frontend, it gets passed
        // here as an empty string. We want to be consistent, so we normalize
        // to null.
        if (name != null && name.equals("")) name = null;

        NEED_LOGGER.info(String.format("Setting name of need[%d] to '%s'", this.id, name));
        this.name = name;
        this.touch();
    }

    /**
     * Retrieves the name of the need
     * @return The name of the need
     */
    public String getName() { return name; }

    /**
     * Sets the cost of the need - necessary for JSON object to Java object deserialization
     * @param cost The cost of the need
     */
    public void setCost(int cost) {
        NEED_LOGGER.info(String.format("Setting cost of need[%d] to %d", this.id, cost));
        this.cost = cost;
        this.touch();
    }

    /**
     * Retrieves the cost of the need
     * @return The cost of the need
     */
    public int getCost() { return this.cost; }

    /**
     * Sets the quantity_desired of the need - necessary for JSON object to Java object deserialization
     * @param quantity_desired The quantity_desired of the need
     */
    @JsonProperty("quantity_desired")
    public void setQuantityDesired(int quantity_desired) {
        NEED_LOGGER.info(String.format("Setting quantity_desired of need[%d] to %d", this.id, quantity_desired));
        this.quantity_desired = quantity_desired;
        this.touch();
    }

    /**
     * Increases the met quantity by a given amount.
     * @param delta The amount to increase quantityMet by.
     */
    public void increaseQuantityMet(int delta) {
        // Simple wrapper but it's useful.
        setQuantityMet(getQuantityMet() + delta);
    }

    /**
     * Retrieves the quantity_desired of the need
     * @return The quanitity of the need
     */
    @JsonProperty("quantity_desired")
    public int getQuantityDesired() { return this.quantity_desired; }

    /**
     * Sets the quantity_met of the need - necessary for JSON object to Java object deserialization
     * @param quantity_met The quantity_met of the need
     */
    @JsonProperty("quantity_met")
    public void setQuantityMet(int quantity_met) {
        NEED_LOGGER.info(String.format("Setting quantity_met of need[%d] to %d", this.id, quantity_met));
        this.quantity_met = quantity_met;
        this.touch();
    }

    /**
     * Retrieves the quantity_met of the need
     * @return The quantity_met of the need
     */
    @JsonProperty("quantity_met")
    public int getQuantityMet() { return this.quantity_met; }

    /**
     * Sets the category of the need - necessary for JSON object to Java object deserialization
     * @param category The category of the need
     */
    public void setCategory(String category) {
        // See comment in setName()
        if (category != null && category.equals("")) category = null;

        NEED_LOGGER.info(String.format("Setting category of need[%d] to '%s'", this.id, category));
        this.category = category;
        this.touch();
    }

    /**
     * Retrieves the category of the need
     * @return The category of the need
     */
    public String getCategory() { return this.category; }

    /**
     * Sets the description of the need - necessary for JSON object to Java object deserialization
     * @param description The description of the need
     */
    public void setDescription(String description) {
        // See comment in setName()
        if (description != null && description.equals("")) description = null;
        
        NEED_LOGGER.info(String.format("Setting description of need[%d] to '%s'", this.id, description));
        this.description = description;
        this.touch();
    }

    /**
     * Retrieves the description of the need
     * @return The description of the need
     */
    public String getDescription() { return this.description; }

    public void setPriority(Priority newPriority) {
        NEED_LOGGER.info(String.format("Setting priority of need[%d] to '%s'", this.id, newPriority));
        this.priority = newPriority;
        this.touch();
    }

    public Priority getPriority() { return this.priority; }
    
    @JsonIgnore // So... if we have to specify @JsonProperty, why on earth do we need this?
    public boolean isValid() { return validateNeed(this, true).isEmpty(); }

    /**
     * Retrieves the creation timestamp of the need from its id
     * @return The creation timestamp of the need in milliseconds since the Unix epoch
     */
    public long getCreationTimestamp() {
        return Snowflake.getTimestamp(this.id) + Snowflake.DEFAULT_EPOCH;
    }

    /**
     * Retrieves the last update timestamp of the need
     * @return The last update timestamp of the need in milliseconds since the Unix epoch
     */
    public long getLastUpdateTimestamp() {
        return this.lastUpdateTime;
    }

    /**
     * Sets whether the need is soft deleted
     * @param isDeleted Boolean value
     */
    public void setIsDeleted(boolean isDeleted) {
        this.isDeleted = isDeleted;
        this.touch();
    }
    
    /**
     * Retrieves whether the need is soft deleted
     * @return boolean indicating if it is deleted
     */
    public boolean getIsDeleted() {
        return this.isDeleted;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return String.format(STRING_FORMAT, id, name, cost, category, description, priority);
    }

    /**
     * Performs either a light or deep equality operation with
     * a given object.
     * <br>
     * Note: If deep is set to false, two both objects with an ID of 0 are treated as non-equal.
     * @param obj The object to compare.
     * @param deep If set to true, every field will be compared. Otherwise, only the ID will be compared.
     * @return True if the given object is equal to this instance, false otherwise.
     */
    public boolean equals(Object obj, boolean deep) {
        if (obj instanceof Need other) {
            if (deep) {
                return getID() == other.getID()                           &&
                       getName().equals(other.getName())                  &&
                       getCost() == other.getCost()                       &&
                       getQuantityDesired() == other.getQuantityDesired() &&
                       getQuantityMet() == other.getQuantityMet()         &&
                       getCategory().equals(other.getCategory())          &&
                       getDescription().equals(other.getDescription())    &&
                       getPriority().equals(other.getPriority());
            } else return id == other.id;
        } else return false; // Not a need, simple.
    }
    @Override public boolean equals(Object obj) { return equals(obj, false); }
}