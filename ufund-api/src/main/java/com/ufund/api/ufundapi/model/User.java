package com.ufund.api.ufundapi.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.logging.Logger;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.ufund.api.ufundapi.persistence.Snowflake;
import com.ufund.api.ufundapi.persistence.UserFileDAO;

/**
 * Represents a User entity
 * 
 * @author Orion M
 */
public final class User {
    private static final Logger USER_LOGGER = Logger.getLogger(User.class.getName());

    // Package private for tests
    static final String STRING_FORMAT = "User [id=%d, name=%s, username=%s, password=%s]";
    
    public static final int DEFAULT_INT = 0;
    public static final String DEFAULT_STR = null;

    public static final int MIN_NAME_CHARS = 1;
    public static final int MAX_NAME_CHARS = 63;
    public static final int MIN_USERNAME_CHARS = 1;
    public static final int MAX_USERNAME_CHARS = 63;
    public static final int MIN_PASSWORD_CHARS = 4;
    public static final int MAX_PASSWORD_CHARS = 127;
    public static final boolean PASSWORD_REQUIRE_LOWERCASE = true;
    public static final boolean PASSWORD_REQUIRE_UPPERCASE = true;
    public static final boolean PASSWORD_REQUIRE_DIGIT = true;
    public static final boolean PASSWORD_REQUIRE_SPECIAL_CHAR = true;
    public static final int TOTP_SECRET_BYTES = 20;

    public static final String USERNAME_ALLOWED_CHARACTERS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ_-.0123456789";
    public static final String PASSWORD_ALLOWED_SPECIAL_CHARACTERS = "!@#$%^&*()-_=+[]{}|\\:;\"'<>,.?/";

    public static enum ValidationStatus {
        // I think this is a better method than converting to a custom string at the service level.
        // Since these messages don't rely on external values, we can just make it an enum property.
        // This means that the paranthesis are back!!! And this time, they're required!
        INVALID_ID                      ("User has an invalid ID."),
        INVALID_NAME_SHORT              ("Display name must be at least " + MIN_NAME_CHARS + " character."),
        INVALID_NAME_LONG               ("Display name cannot be more than " + MAX_NAME_CHARS + " characters."),
        INVALID_USERNAME_SHORT          ("Username must be at least " + MIN_USERNAME_CHARS + " character."),
        INVALID_USERNAME_LONG           ("Username cannot be more than " + MAX_USERNAME_CHARS + " characters."),
        INVALID_USERNAME_ILLEGAL_CHAR   ("Username contains an illegal character."),
        INVALID_PASSWORD_SHORT          ("Password must be at least " + MIN_PASSWORD_CHARS + " characters."),
        INVALID_PASSWORD_LONG           ("Password cannot be more than " + MAX_PASSWORD_CHARS + " characters."),
        INVALID_PASSWORD_NO_LOWERCASE   ("Password must contain at least 1 lowercase letter."),
        INVALID_PASSWORD_NO_UPPERCASE   ("Password must contain at least 1 uppercase letter."),
        INVALID_PASSWORD_NO_DIGIT       ("Password must contain at least 1 digit."),
        INVALID_PASSWORD_NO_SPECIAL_CHAR("Password must contain at least 1 special character."),
        INVALID_USERNAME_TAKEN          ("Username already exists.");

        private final String message;
        private ValidationStatus(String message) { this.message = message; }
        public String getMessage() { return message; }
    }

    @JsonProperty("id")
    @JsonSerialize(using = ToStringSerializer.class)
    private long id; // Required

    @JsonProperty("name") private String name;                   // Required
    @JsonProperty("username") private String username;           // Required
    @JsonProperty("password") private String password;           // Required
    @JsonProperty("lastUpdateTime") private long lastUpdateTime; // Optional

    // NOTE: Remember when adding fields here to also modify the other,
    //       constructors, *particularly* the copy constructor.

    //#region Constructors
    /**
     * Create a user with the given id and name
     * @param id The id of the user
     * @param name The name of the user
     * @param username The username of the user
     * @param password The password of the user
     * 
     * {@literal @}JsonProperty is used in serialization and deserialization
     * of the JSON object to the Java object in mapping the fields.  If a field
     * is not provided in the JSON object, the Java field gets the default Java
     * value, i.e. 0 for int
     */
    public User(
        @JsonProperty("id")          long    id,
        @JsonProperty("name")        String  name,
        @JsonProperty("username")    String  username,
        @JsonProperty("password")    String  password
    ) {
        this.setID(id);
        this.setName(name);
        this.setUsername(username);
        this.setPassword(password);
        this.touch();
    }

    /**
     * Creates a new user instance based on an existing user's data.
     * @param id The ID of the new user.
     * @param userData The data of the existing user to copy to the new user.
     */
    public User(long id, User userData) {
        this.setID(id);
        this.setName(userData.getName());
        this.setUsername(userData.getUsername());
        this.setPassword(userData.getPassword());
        this.touch();
    }
    //#endregion

    //#region Validation code.
    /**
     * Validates a proposed ID of a user
     * @param id The id to be validated
     */
    public static Collection<ValidationStatus> validateID(long id) {
        ArrayList<ValidationStatus> fails = new ArrayList<>();
        if (Snowflake.getNodeID(id) != UserFileDAO.USER_NODE_ID) fails.add(ValidationStatus.INVALID_ID);
        return fails;
    }

    /**
     * Validates a proposed name of a user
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
     * Validates a proposed username of a user
     * @param String username The username to be validated
     */
    public static Collection<ValidationStatus> validateUsername(String username) {
        ArrayList<ValidationStatus> fails = new ArrayList<>();
        if (username == null) {
            // We don't go to Ravenholm anymore...
            fails.add(ValidationStatus.INVALID_USERNAME_SHORT);
            return fails;
        }
        if (username.length() < MIN_USERNAME_CHARS) fails.add(ValidationStatus.INVALID_USERNAME_SHORT);
        if (username.length() > MAX_USERNAME_CHARS) fails.add(ValidationStatus.INVALID_USERNAME_LONG);

        for (char c : username.toCharArray()) {
            if (USERNAME_ALLOWED_CHARACTERS.indexOf(c) == -1) {
                fails.add(ValidationStatus.INVALID_USERNAME_ILLEGAL_CHAR);
                break; // Only add up to one error.
            }
        }

        return fails;
    }

    /**
     * Validates a proposed password of a user
     * @param String password The password to be validated
     */
    public static Collection<ValidationStatus> validatePassword(String password) {
        ArrayList<ValidationStatus> fails = new ArrayList<>();
        if (password == null) {
            // We don't go to Ravenholm anymore...
            fails.add(ValidationStatus.INVALID_PASSWORD_SHORT);
            return fails;
        }
        if (password.length() < MIN_PASSWORD_CHARS) fails.add(ValidationStatus.INVALID_PASSWORD_SHORT);
        if (password.length() > MAX_PASSWORD_CHARS) fails.add(ValidationStatus.INVALID_PASSWORD_LONG);

        if (PASSWORD_REQUIRE_LOWERCASE) {
            int lowercaseCount = 0;
            for (char c : password.toCharArray()) {
                if (Character.isLowerCase(c)) {
                    lowercaseCount++;
                }
            }

            if (lowercaseCount == 0) fails.add(ValidationStatus.INVALID_PASSWORD_NO_LOWERCASE);
        }
        if (PASSWORD_REQUIRE_UPPERCASE) {
            int uppercaseCount = 0;
            for (char c : password.toCharArray()) {
                if (Character.isUpperCase(c)) {
                    uppercaseCount++;
                }
            }

            if (uppercaseCount == 0) fails.add(ValidationStatus.INVALID_PASSWORD_NO_UPPERCASE);
        }
        if (PASSWORD_REQUIRE_DIGIT) {
            int digitCount = 0;
            for (char c : password.toCharArray()) {
                if (Character.isDigit(c)) {
                    digitCount++;
                }
            }

            if (digitCount == 0) fails.add(ValidationStatus.INVALID_PASSWORD_NO_DIGIT);
        }
        if (PASSWORD_REQUIRE_SPECIAL_CHAR) {
            boolean hasSpecialChar = false;
            for (char c : password.toCharArray()) {
                if (PASSWORD_ALLOWED_SPECIAL_CHARACTERS.indexOf(c) != -1) {
                    hasSpecialChar = true;
                    break;
                }
            }

            if (!hasSpecialChar) fails.add(ValidationStatus.INVALID_PASSWORD_NO_SPECIAL_CHAR);
        }
        
        return fails;
    }

    /**
     * Validates the entirety of a user
     * @param User The user to be validated
     */
    public static Collection<ValidationStatus> validateUser(User user, boolean checkId)
    {
        ArrayList<ValidationStatus> fails = new ArrayList<>();
        if (checkId) fails.addAll(validateID(user.id));
        fails.addAll(validateName(user.name));
        fails.addAll(validateUsername(user.username));
        fails.addAll(validatePassword(user.password));
        return fails;
    }
    //#endregion

    /**
     * Updates the last update time of the user to the current system time in milliseconds since the Unix epoch
     */
    private void touch() {
        this.lastUpdateTime = System.currentTimeMillis();
    }

    //#region Getters/Setters
    /**
     * Sets the ID of the user - necessary for JSON object to Java object deserialization
     * @param id The ID of the user
     */
    private void setID(long id) {
        USER_LOGGER.warning(String.format("Unchecked ID %d provided for user, setting without a check", id));
        this.id = id;
        this.touch();
    }

    /**
     * Retrieves the id of the user
     * @return The id of the user
     */
    public long getID() { return this.id; }

    /**
     * Sets the name of the user - necessary for JSON object to Java object deserialization
     * @param name The name of the user
     */
    public void setName(String name) {
        // See comment in setPassword
        if (name != null && name.equals("")) name = null; 

        USER_LOGGER.info(String.format("Setting name of user[%d] to '%s'", this.id, name));
        this.name = name;
        this.touch();
    }

    /**
     * Retrieves the name of the user
     * @return The name of the user
     */
    public String getName() { return name; }


    /**
     * Sets the username of the user - necessary for JSON object to Java object deserialization
     * @param username The username of the user
     */
    public void setUsername(String username) {
        // See comment in setPassword()
        if (username != null && username.equals("")) username = null;

        USER_LOGGER.info(String.format("Setting username of user[%d] to '%s'", this.id, username));
        this.username = username;
        this.touch();
    }

    /**
     * Retrieves the username of the user
     * @return The username of the user
     */
    public String getUsername() { return this.username; }

    /**
     * Sets the description of the user - necessary for JSON object to Java object deserialization
     * @param password The password of the user
     */
    public void setPassword(String password) {
        // If the user doesn't enter a password from the frontend, it gets
        // passed here as an empty string. We want to be consistent, so
        // we normalize to null.
        if (password != null && password.equals("")) password = null;

        USER_LOGGER.info(String.format("Setting password of user[%d].", this.id));
        this.password = password;
        this.touch();
    }

    /**
     * Retrieves the password of the user
     * @return The password of the user
     */
    public String getPassword() { return this.password; }

    /**
     * Retrieves the creation timestamp of the user from its id
     * @return The creation timestamp of the user in milliseconds since the Unix epoch
     */
    public long getCreationTimestamp() {
        return Snowflake.getTimestamp(this.id) + Snowflake.DEFAULT_EPOCH;
    }

    /**
     * Retrieves the last update timestamp of the user
     * @return The last update timestamp of the user in milliseconds since the Unix epoch
     */
    public long getLastUpdateTimestamp() {
        return this.lastUpdateTime;
    }
    //#endregion

    /**
     * Checks if the user is valid
     * @return true if the user is valid, false otherwise
     */
    public boolean isValid() { return validateUser(this, true).isEmpty(); }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return String.format(STRING_FORMAT, id, name, username, password);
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
        if (obj instanceof User other) {
            if (deep) {
                return getID() == other.getID()                  &&
                       getName().equals(other.getName())         &&
                       getUsername().equals(other.getUsername()) &&
                       getPassword().equals(other.getPassword());
            } else return id == other.id;
        } else return false; // Not a user, simple.
    }
    @Override public boolean equals(Object obj) { return equals(obj, false); }
}