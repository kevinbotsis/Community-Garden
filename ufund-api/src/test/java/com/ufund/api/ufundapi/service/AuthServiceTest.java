package com.ufund.api.ufundapi.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.ufund.api.ufundapi.model.User;
import com.ufund.api.ufundapi.persistence.SecretsDAO;
import com.ufund.api.ufundapi.persistence.UserDAO;

/**
 * The unit tests for AuthService class
 *
 * @author Levi H.
 */
@Tag("Service-tier")
public class AuthServiceTest {

    private static final String EXAMPLE_TOTP_KEY = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";

    private AuthService authService;
    private UserDAO mockUserDAO;
    private SecretsDAO mockSecretsDAO;

    private User testUser1 = new User(1L, "Basic User 1", "user1", "password1");
    private User testUser2 = new User(2L, "Basic User 2", "user2", "password2");
    private User testAdmin = new User(3L, "Administrator", "ADMIN", "adminpassword");
    private User testUserTotpHas = new User(4L, "User With TOTP", "userTotpHas", "password");
    private User testUserTotpGain = new User(5L, "User to Gain TOTP", "userTotpGain", "password");
    private User testUserTotpLose = new User(6L, "User to Lose TOTP", "userTotpLose", "password");
    private User[] userData = { testUser1, testUser2, testAdmin, testUserTotpHas, testUserTotpGain, testUserTotpLose };

    /**
     * Set up users and behaviors before each test
     * @throws IOException
     * @throws NoSuchAlgorithmException
     */
    @BeforeEach
    public void setUp() throws IOException, NoSuchAlgorithmException {
        mockUserDAO = mock(UserDAO.class);
        mockSecretsDAO = mock(SecretsDAO.class);

        when(mockUserDAO.getUsers()).thenReturn(userData);
        for (User u : userData) {
            when(mockUserDAO.getUser(u.getID())).thenReturn(u);
        }
        when(mockSecretsDAO.getTotpKey(testUserTotpHas.getID())).thenReturn(EXAMPLE_TOTP_KEY);
        when(mockSecretsDAO.getTotpKey(testUserTotpLose.getID())).thenReturn(EXAMPLE_TOTP_KEY);

        authService = new AuthService(mockUserDAO, mockSecretsDAO);
    }

    /**
     * Test authenticating a user with valid credentials
     * @throws IOException
     */
    @Test
    public void testAuthenticate() throws IOException {
        String sessionKey = authService.authenticate("user1", "password1", Optional.empty());

        assertNotNull(sessionKey);
    }

    /**
     * Test authenticating a user with an invalid password
     * @throws IOException
     */
    @Test
    public void testAuthenticateWrongPassword() throws IOException {
        String sessionKey = authService.authenticate("user1", "wrongpassword", Optional.empty());

        assertNull(sessionKey);
    }

    /**
     * Test authenticating a user with an invalid username
     * @throws IOException
     */
    @Test
    public void testAuthenticateWrongUsername() throws IOException {
        String sessionKey = authService.authenticate("wronguser", "password1", Optional.empty());

        assertNull(sessionKey);
    }

    /**
     * Test authenticating a user with a null password
     * @throws IOException
     */
    @Test
    public void testAuthenticateNullPassword() throws IOException {
        String sessionKey = authService.authenticate("user1", null, Optional.empty());

        assertNull(sessionKey);
    }

    /**
     * Test authenticating a user with a null username
     * @throws IOException
     */
    @Test
    public void testAuthenticateNullUsername() throws IOException {
        String sessionKey = authService.authenticate(null, "password1", Optional.empty());

        assertNull(sessionKey);
    }

    /**
     * Test authenticating a user when the DAO throws an IOException
     * @throws IOException
     */
    @Test
    public void testAuthenticateIOException() throws IOException {
        when(mockUserDAO.getUsers()).thenThrow(new IOException());

        String sessionKey = authService.authenticate("user1", "password1", Optional.empty());

        assertNull(sessionKey);
    }

    /**
     * Test checking if a valid session key is authenticated
     * @throws IOException
     */
    @Test
    public void testIsAuthenticated() throws IOException {
        String sessionKey = authService.authenticate("user1", "password1", Optional.empty());

        Long userId = authService.isAuthenticated(sessionKey);

        assertEquals(1L, userId);
    }

    /**
     * Test checking if an invalid session key is authenticated
     * @throws IOException
     */
    @Test
    public void testIsAuthenticatedInvalidKey() throws IOException {
        Long userId = authService.isAuthenticated("invalid-key");

        assertNull(userId);
    }

    /**
     * Test checking if a null session key is authenticated
     * @throws IOException
     */
    @Test
    public void testIsAuthenticatedNullKey() throws IOException {
        Long userId = authService.isAuthenticated(null);

        assertNull(userId);
    }

    /**
     * Test checking if a session key is authenticated after it has been invalidated
     * @throws IOException
     */
    @Test
    public void testIsAuthenticatedAfterInvalidate() throws IOException {
        String sessionKey = authService.authenticate("user1", "password1", Optional.empty());
        authService.invalidate(sessionKey);

        Long userId = authService.isAuthenticated(sessionKey);

        assertNull(userId);
    }

    @Test
    public void testSecretsDaoCalled() throws IOException {
        when(mockSecretsDAO.getTotpKey(testUserTotpHas.getID())).thenThrow(RuntimeException.class);
        assertThrows(RuntimeException.class, () -> authService.authenticate(testUserTotpHas.getUsername(), testUserTotpHas.getPassword(), Optional.empty()));
    }

    @Test
    public void testIsAuthenticatedWithTotp() throws IOException {
        int goodCode = authService.getTotpCodes(EXAMPLE_TOTP_KEY, 0)[0];
        String sessionKey = authService.authenticate(testUserTotpHas.getUsername(), testUserTotpHas.getPassword(), Optional.of(goodCode));
        
        assertNotNull(sessionKey);
        Long userId = authService.isAuthenticated(sessionKey);
        assertEquals(testUserTotpHas.getID(), userId);
    }

    @Test
    public void testIsAuthenticatedWithoutTotp() throws IOException {
        String sessionKey = authService.authenticate("userTotp", "passwordTotp", Optional.empty());

        assertNull(sessionKey);
        Long userId = authService.isAuthenticated(sessionKey);
        assertEquals(null, userId);
    }

    @Test
    public void testCancelTotpSetup() throws IOException {
        String key = authService.startTotpSetup(testUser2.getID());
        assertNotNull(key);

        assertTrue(authService.cancelTotpSetup(testUser2.getID()));
        assertFalse(authService.cancelTotpSetup(123456789)); // Bad ID.
    }

    @Test
    public void testSetupNewTotp() throws IOException {
        String key = authService.startTotpSetup(testUserTotpGain.getID());
        assertNotNull(key);

        int badCode = 1234567; // Guaranteed to be bad, has 7 digits.
        assertFalse(authService.finishTotpSetup(testUserTotpGain.getID(), badCode));
        assertFalse(authService.finishTotpSetup(123456789, badCode)); // Bad ID.

        int goodCode = authService.getTotpCodes(key, 0)[0];
        when(mockSecretsDAO.setTotpKey(testUserTotpGain.getID(), key)).thenThrow(RuntimeException.class).thenReturn(key);
        assertThrows(RuntimeException.class, () -> authService.finishTotpSetup(testUserTotpGain.getID(), goodCode));
        assertTrue(authService.finishTotpSetup(testUserTotpGain.getID(), goodCode));

        when(mockSecretsDAO.getTotpKey(testUserTotpGain.getID())).thenReturn(EXAMPLE_TOTP_KEY);
        assertTrue(authService.requiresTotp(testUserTotpGain.getUsername(), testUserTotpGain.getPassword()));

        assertFalse(authService.requiresTotp("%nope%", "%balls%")); // Bad creds.
    }

    @Test
    public void testNoSecondTotpSetup() throws IOException {
        // userTotp already has a secret key, so another one should NOT be allowed.
        String secondSecret = authService.startTotpSetup(testUserTotpHas.getID());
        assertNull(secondSecret);
    }

    @Test
    public void testRemoveTotp() throws IOException {
        assertTrue(authService.removeTotp(testUserTotpLose.getID()));
        assertFalse(authService.removeTotp(123456789)); // Bad ID
    }

    /**
     * Test invalidating a valid session key
     * @throws IOException
     */
    @Test
    public void testInvalidate() throws IOException {
        String sessionKey = authService.authenticate("user1", "password1", Optional.empty());

        boolean result = authService.invalidate(sessionKey);

        assertTrue(result);
    }

    /**
     * Test invalidating a session key that does not exist
     * @throws IOException
     */
    @Test
    public void testInvalidateNotFound() throws IOException {
        boolean result = authService.invalidate("invalid-key");

        assertFalse(result);
    }

    /**
     * Test checking if a user is an admin
     * @throws IOException
     */
    @Test
    public void testIsAdmin() throws IOException {
        boolean result = authService.isAdmin(3L);

        assertTrue(result);
    }

    /**
     * Test checking if a non-admin user is an admin
     * @throws IOException
     */
    @Test
    public void testIsAdminNotAdmin() throws IOException {
        boolean result = authService.isAdmin(1L);

        assertFalse(result);
    }

    /**
     * Test that after logging out the old session key no longer works
     * @throws IOException
     */
    @Test
    public void testSessionKeyInvalidAfterLogout() throws IOException {
        String sessionKey = authService.authenticate("user1", "password1", Optional.empty());
        authService.invalidate(sessionKey);

        assertNull(authService.isAuthenticated(sessionKey));
    }
}