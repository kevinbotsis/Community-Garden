package com.ufund.api.ufundapi.persistence;

import java.io.IOException;

/**
 * Represents the database that contains user TOTP keys.
 * If we wanted, we could probably generalize this to store other secrets.
 * But I'm kinda eepy, so not rn.
 * 
 * @author Kyle G.
 */
public abstract class SecretsDAO {

    /**
     * Gets the TOTP secret key for this user, or null if the user does not have one.
     */
    public abstract String getTotpKey(long userId) throws IOException;

    /**
     * Sets the given user's TOTP secret key to a new value. Set the secret key to
     * null to delete the current key from the database.
     */
    public abstract String setTotpKey(long userId, String newSecret) throws IOException;
}
