package com.ufund.api.ufundapi.service;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Optional;
import java.util.Random;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.stereotype.Service;

import com.ufund.Base32;
import com.ufund.api.ufundapi.model.User;
import com.ufund.api.ufundapi.persistence.SecretsDAO;
import com.ufund.api.ufundapi.persistence.UserDAO;

/**
 * This service manages session keys and other login functionality.
 * @author Kevin B., Kyle G.
 */
@Service
public class AuthService {
    public static final long SESSION_DURATION = 8 * 60 * 60 * 1000;       // 8 hours in milliseconds.
    public static final long SESSION_INACTIVITY_TIMEOUT = 15 * 60 * 1000; // 15 minutes in milliseconds.

    public static final int TOTP_CODE_DURATION = 30;
    public static final int TOTP_VALID_CODE_BUFFER = 2; // The client's codes can be up to 2 * 30 seconds in the past or the future.
    public static final int TOTP_CODE_DIGITS = 6;

    private final UserDAO users;
    private final SecretsDAO secrets;
    private final MessageDigest digest;
    
    private HashMap<String, SessionKeyInfo> keys = new HashMap<>();
    private HashMap<Long, String> setupTotpSecrets = new HashMap<>();

    public AuthService(UserDAO users, SecretsDAO secrets) throws NoSuchAlgorithmException {
        this.users = users;
        this.secrets = secrets;

        // TODO: Maybe we could dependency inject this?
        this.digest = MessageDigest.getInstance("SHA-256");
    }
    
    // Checks whether the given user has admin privileges based on username
    public boolean isAdmin(long userId) throws IOException {
        User user = users.getUser(userId);

        // At the moment, our only admin check requires the username
        // to be exactly "ADMIN."
        String username = user.getUsername();
        return username.equals("ADMIN");
    }

    // Go through the session keys. If one is invalid, remove it.
    private void checkValidKeys() {
        // But we can't do that in the iterator so we have to wait a little.
        ArrayList<String> toRemove = new ArrayList<>();
        for (String key : keys.keySet()) {
            SessionKeyInfo context = keys.get(key);
            if (context.isValid()) continue; // It's valid, all good.
            toRemove.add(key);
        }

        // Now we remove them.
        for (String remove : toRemove) keys.remove(remove);
    }

    /**
     * Determines if the user is authenticated.
     * @param sessionKey The session key with the user.
     * @return If the session key is known, returns the ID of the user it belongs. Otherwise returns null.
     */
    public Long isAuthenticated(String sessionKey) {
        // Removed expired keys.
        checkValidKeys();
        
        // See if this key is valid.
        if (!keys.containsKey(sessionKey)) return null; // No key found.

        SessionKeyInfo info = keys.get(sessionKey);
        if (!info.isValid()) return null; // Should have been deleted...? But either way, no can do.

        // Looks good. Reauth if necessary.
        info.reAuth();
        return info.getUserId();
    }

    /**
     * Looks up a user based on its username and password.
     * SHOULD NOT BE USED OUTSIDE OF THIS CLASS!!
     * @return The user with these credentials, or null if none are found.
     */
    private User validateUserCredentials(String username, String password) {
        try {
            // Try and find a user with this username.
            User[] allUsers = users.getUsers();
            for (User user : allUsers) {
                if (user.getUsername().equalsIgnoreCase(username)) {
                    // Found a username, now we check password (null-safe).
                    String storedPassword = user.getPassword();
                    if (storedPassword != null && password != null && storedPassword.equals(password)) return user;
                }
            }
            return null;
        } catch (Exception ex) { return null; }
    }

    /**
     * Authenticate a user based on a username and password,
     * if a user exists.
     * TODO: At some point, returning a custom error message might be nice.
     * @param username The username of the user. For admins, the username is 'ADMIN'
     * @param password The password of the user, unhashed. Maybe it could be hashed someday.
     * @return If the user exists and is authenticated, returns the session key. Otherwise returns null.
     */
    public String authenticate(String username, String password, Optional<Integer> totpCode) throws IOException {
        // If a user with these credentials exists, create a session key.
        // Otherwise, return null.

        User user = validateUserCredentials(username, password);
        if (user == null) return null;

        // If the user requries a TOTP code, then make sure one is supplied and
        // that it is actually valid.
        String totp = secrets.getTotpKey(user.getID());
        if (totp != null) {
            if (totpCode.isEmpty()) return null; // No TOTP code was sent when one was required.
            else if (!hasTotpMatch(totp, TOTP_VALID_CODE_BUFFER, totpCode.get())) return null; // None of the codes matched, so this is NOT a good request.
        }

        // Create a session key.
        long dt = Instant.now().toEpochMilli();
        String sessionKey = createSessionKey(user.getID(), username, password, dt);

        // And the context behind this key.
        SessionKeyInfo keyInfo = new SessionKeyInfo(user.getID(), dt);

        // Almost done. Store in the cache and return it.
        keys.put(sessionKey, keyInfo);
        return sessionKey;
    }

    /**
     * Invalidate the given session key, effectively logging
     * the user out from this session.
     * @param sessionKey The key to invalidate.
     * @return True if the logout was successful, false in a fail condition (e.g. the key was already invalidated).
     */
    public boolean invalidate(String sessionKey) {
        if (keys.containsKey(sessionKey)) {
            keys.remove(sessionKey);
            return true;
        } else return false;
    }

    private String createSessionKey(long userId, String username, String password, long timestamp) {
        // TODO: More salting? Idk, that's beyond my area of expertise.
        String toHash = Long.toString(userId) + "<>" +
                        username + "<>" +
                        password + "<>" +
                        Long.toString(timestamp);
        
        byte[] sessionKeyBytes = digest.digest(toHash.getBytes());

        // Convert byte array to base-16 string.
        StringBuilder sessionKey = new StringBuilder();
        for (byte b : sessionKeyBytes) {
            sessionKey.append(String.format("%02x", b));
        }

        return sessionKey.toString();
    }

    private static class SessionKeyInfo {
        private final long userId;
        private final long firstAuthTime;
        
        private long reAuthTime;

        public SessionKeyInfo(long userId, long authTime) {
            this.userId = userId;
            this.firstAuthTime = authTime;
            reAuthTime = authTime;
        }

        public boolean isValid() {
            long now = Instant.now().toEpochMilli();

            if (now - firstAuthTime >= SESSION_DURATION) return false;
            else if (now - reAuthTime >= SESSION_INACTIVITY_TIMEOUT) return false;
            else return true;
        }

        public void reAuth() {
            reAuthTime = Instant.now().toEpochMilli();
        }

        public long getUserId() { return userId; }
    }

    //#region TOTP Authentication
    /**
     * Compute a single HOTP based on a counter. This counter is generated in getTotpCodes().
     * @param secret The HMAC secret key.
     * @param counter The HOTP counter to generate the code for.
     * @return A (typically six-digit) HOTP code.
     */
    private int getHotpCode(Mac hmac, long counter) {
        // Convert counter to big-endian bytes.
        ByteBuffer counterBytes = ByteBuffer.allocate(Long.BYTES);
        counterBytes.putLong(counter);
        counterBytes.flip(); // Big-endian

        // Compute the hash using the HMAC data we're given.
        byte[] hash = hmac.doFinal(counterBytes.array());

        // Weird. I found this part through a different online implementation.
        // Compute the 32-bit output based on picking a section of the computed
        // hash.
        int offset = hash[hash.length - 1] & 0xF;
        int hashNum = ((hash[offset]     & 0x7F) << 24) |
                      ((hash[offset + 1] & 0xFF) << 16) |
                      ((hash[offset + 2] & 0xFF) <<  8) |
                      ( hash[offset + 3] & 0xFF);
                      
        // Using the secret and the current time, generate the totp.
        int mod = 1;
        for (int i = 0; i < TOTP_CODE_DIGITS; i++) mod *= 10;
        return hashNum % mod;
    }

    /**
     * Generates a list of valid TOTP codes with a buffer for previous and next codes,
     * in case the client is out of sync by a few seconds. The array is organized like
     * this: <br>
     * <code>[ now-buffer, now-(buffer-1), ..., now-1, now, now+1, ..., now+(buffer-1), now+buffer ]</code> <br>
     * So the length of the array will always be equal to <code>2 * buffer + 1</code>, and the
     * current code will always be located at <code>buffer</code>.
     * @param secret The TOTP secret to use.
     * @param buffer The amount of codes to allow on either side of the current one.
     * @return A list of codes to verify.
     */
    public int[] getTotpCodes(String secret, int buffer) {
        // First, set up the HMAC algorithm.

        // Parse the secret from base32.
        byte[] secretBytes = Base32.getDecoder().decode(secret);
        SecretKeySpec key = new SecretKeySpec(secretBytes, "HmacSHA1");

        // Initialize the algorithm with our key.
        Mac hmac;
        try {
            hmac = Mac.getInstance("HmacSHA1");
            hmac.init(key);
        }
        catch (Exception ex) { throw new RuntimeException(ex); } // Should never happen.

        // Determine the counter we would use right now.
        long seconds = Instant.now().getEpochSecond(),
             counter = seconds / TOTP_CODE_DURATION;

        // Compute the current code and all the buffered codes.
        int[] codes = new int[2 * buffer + 1];
        int index = 0;
        for (int i = -buffer; i <= buffer; i++) {
            codes[index++] = getHotpCode(hmac, counter + i);
        }
        return codes;
    }

    private boolean hasTotpMatch(String secret, int buffer, int code) {
        boolean accepted = false;
        int[] codes = getTotpCodes(secret, TOTP_VALID_CODE_BUFFER);
        for (int i = 0; i < codes.length; i++) {
            if (code == codes[i]) return true;
        }
        return false;
    }

    /**
     * Determine whether these credentials also require a TOTP code to be authenticated.
     * If invalid credentials are supplied, this function always returns false.
     * @return If the associated user has a TOTP secret set, true, otherwise false.
     */
    public boolean requiresTotp(String username, String password) throws IOException {
        // Get the user with these creds. If no user is found, return false.
        User user = validateUserCredentials(username, password);
        if (user == null) return false;
        else return secrets.getTotpKey(user.getID()) != null;
    }

    /**
     * Determine if a user has set up or is in the process of setting up a TOTP key.
     * @param userId The user to check.
     * @return True if a TOTP key has already been given, false otherwise.
     */
    public boolean userHasTotp(long userId, boolean includeSetup, boolean includeFinalized) throws IOException {
        if (includeSetup && setupTotpSecrets.containsKey(userId)) return true;
        else if (includeFinalized && secrets.getTotpKey(userId) != null) return true;
        else return false;
    }

    /**
     * Starts the setup of a TOTP key. The user will not be modified until the
     * finishTotpSetup() method is called, which requires a correct code to be submitted.
     * @param userId The ID of the user to create a TOTP secret for.
     * @return A 20-byte TOTP secret, encoded in base32, to send to the client.
     */
    public String startTotpSetup(long userId) throws IOException {
        if (userHasTotp(userId, true, true)) return null; // One has already been created.

        byte[] key = new byte[User.TOTP_SECRET_BYTES];
        Random rand = new Random();
        rand.nextBytes(key);
        String keyStr = Base32.getEncoder().encode(key);

        setupTotpSecrets.put(userId, keyStr);
        return keyStr;
    }

    /**
     * Completes the setup of a TOTP key. If the given code is valid, the user
     * will have a permanent TOTP key assigned to their account (this key can)
     * be removed if required.
     * @param userId The ID of the user to create a TOTP secret for.
     * @param code The 6-digit code generated by the authenticator app.
     * @return True if the TOTP request was finalized, false if the code did
     *         not match or there is no active TOTP setup.
     */
    public boolean finishTotpSetup(long userId, int code) throws IOException {
        if (setupTotpSecrets.containsKey(userId)) {
            // Make sure the code matches.
            String key = setupTotpSecrets.get(userId);
            if (hasTotpMatch(key, TOTP_VALID_CODE_BUFFER, code)) {
                // We're good! Let's update the user's key.
                secrets.setTotpKey(userId, key);
                return true;
            } else return false; // The code didn't match.
        } else return false; // No active TOTP setup for this user.
    }

    /**
     * Cancels the setup of a TOTP secret key for a given user. This method should NOT
     * be used to remove a secret key from a user, only to cancel the setup of one.
     * @param userId
     * @return
     */
    public boolean cancelTotpSetup(long userId) {
        if (setupTotpSecrets.containsKey(userId)) {
            setupTotpSecrets.remove(userId);
            return true;
        } else return false;
    }

    /**
     * Removes the TOTP secret from a user.
     * @param userId The user to disable 2FA for.
     * @return True if the TOTP secret got removed, false if the user did not already have one.
     */
    public boolean removeTotp(long userId) throws IOException {
        if (secrets.getTotpKey(userId) == null) return false;
        else {
            secrets.setTotpKey(userId, null);
            return true;
        }
    }
    //#endregion
}
