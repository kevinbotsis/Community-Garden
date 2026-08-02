package com.ufund.api.ufundapi.controller;

import java.io.IOException;
import java.util.Optional;

import org.apache.catalina.connector.Response;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static com.ufund.api.ufundapi.AssertHelpers.*;
import com.ufund.api.ufundapi.model.User;
import com.ufund.api.ufundapi.service.AuthService;
import com.ufund.api.ufundapi.service.UserService;

/**
 * The unit tests for UserController class
 * 
 * @author Levi H.
 */
@Tag("Controller-tier")
public class UserControllerTest {

    private UserController userController;
    private UserService mockUserService;
    private AuthService mockAuthService;

    private User testUser1;
    private User testUser2;
    private User testUser3;

    /**
     * Set up users and behaviors before each test
     * @throws IOException
     */
    @BeforeEach
    public void setUp() throws IOException {
        mockUserService = mock(UserService.class);
        mockAuthService = mock(AuthService.class);

        testUser1 = mock(User.class);
        testUser2 = mock(User.class);
        testUser3 = mock(User.class);

        when(testUser1.getID()).thenReturn(1L);
        when(testUser2.getID()).thenReturn(2L);
        when(testUser3.getID()).thenReturn(3L);

        when(mockUserService.getUser(1L)).thenReturn(testUser1);
        when(mockUserService.getUser(2L)).thenReturn(testUser2);
        when(mockUserService.getUser(3L)).thenReturn(testUser3);

        userController = new UserController(mockUserService, mockAuthService);
    }

    /**
     * Test getting a user with a valid session key and user id
     * @throws IOException
     */
    @Test
    public void testGetUser() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockUserService.getUser(1L)).thenReturn(testUser1);

        ResponseEntity<?> response = userController.getUser(1L, "session-1");

        assertEquals(new ResponseEntity<>(testUser1, HttpStatus.OK), response);
    }

    /**
     * Test getting a user with an invalid session key
     * @throws IOException
     */
    @Test
    public void testGetUserUnauthorized() throws IOException {
        when(mockAuthService.isAuthenticated("bad-session")).thenReturn(null);

        ResponseEntity<?> response = userController.getUser(1L, "bad-session");

        assertEquals(new ResponseEntity<>("User is unauthorized", HttpStatus.UNAUTHORIZED), response);
    }

    /**
     * Test getting a user that does not exist
     * @throws IOException
     */
    @Test
    public void testGetUserNotFound() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockUserService.getUser(1L)).thenReturn(null);

        ResponseEntity<?> response = userController.getUser(1L, "session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.NOT_FOUND), response);
    }

    /**
     * Test getting a user when the file system fails
     * @throws IOException
     */
    @Test
    public void testGetUserException() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockUserService.getUser(1L)).thenThrow(new IOException());

        ResponseEntity<?> response = userController.getUser(1L, "session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR), response);
    }

    /**
     * Test getting all users with a valid session key
     * @throws IOException
     */
    @Test
    public void testGetUsers() throws IOException {
        User[] users = { testUser1, testUser2, testUser3 };

        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockUserService.getUsers()).thenReturn(users);

        ResponseEntity<?> response = userController.getUser("session-1");

        assertEquals(new ResponseEntity<>(users, HttpStatus.OK), response);
    }

    /**
     * Test getting all users with an invalid session key
     * @throws IOException
     */
    @Test
    public void testGetUsersUnauthorized() throws IOException {
        when(mockAuthService.isAuthenticated("bad-session")).thenReturn(null);

        ResponseEntity<?> response = userController.getUser("bad-session");

        assertEquals(new ResponseEntity<>("User is unauthorized", HttpStatus.UNAUTHORIZED), response);
    }

    /**
     * Test getting all users when there are none
     * @throws IOException
     */
    @Test
    public void testGetUsersEmpty() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockUserService.getUsers()).thenReturn(new User[0]);

        ResponseEntity<?> response = userController.getUser("session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.NOT_FOUND), response);
    }

    /**
     * Test searching for users with a valid session key and name
     * @throws IOException
     */
    @Test
    public void testSearchUsers() throws IOException {
        User[] users = { testUser1, testUser2 };

        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockUserService.findUsers("Levi")).thenReturn(users);

        ResponseEntity<?> response = userController.searchUsers("Levi", "session-1");

        assertEquals(new ResponseEntity<>(users, HttpStatus.OK), response);
    }

    /**
     * Test searching for users with an invalid session key
     * @throws IOException
     */
    @Test
    public void testSearchUsersUnauthorized() throws IOException {
        when(mockAuthService.isAuthenticated("bad-session")).thenReturn(null);

        ResponseEntity<?> response = userController.searchUsers("Levi", "bad-session");

        assertEquals(new ResponseEntity<>("User is unauthorized", HttpStatus.UNAUTHORIZED), response);
    }

    /**
     * Test searching for users with an empty name
     * @throws IOException
     */
    @Test
    public void testSearchUsersEmptyName() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);

        ResponseEntity<?> response = userController.searchUsers("", "session-1");

        assertEquals(new ResponseEntity<>("Please specify a query.", HttpStatus.EXPECTATION_FAILED), response);
    }

    /**
     * Test searching for users when the file system fails
     * @throws IOException
     */
    @Test
    public void testSearchUsersException() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockUserService.findUsers("Levi")).thenThrow(new IOException());

        ResponseEntity<?> response = userController.searchUsers("Levi", "session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR), response);
    }

    /**
     * Test creating a user with valid credentials
     * @throws IOException
     */
    @Test
    public void testCreateUser() throws IOException {
        when(mockUserService.validateUser(testUser1)).thenReturn(new String[0]);
        when(mockUserService.createUser(testUser1)).thenReturn(testUser1);

        ResponseEntity<?> response = userController.createUser(testUser1);

        assertEquals(new ResponseEntity<>(testUser1, HttpStatus.CREATED), response);
    }

    /**
     * Test creating a user that fails validation
     * @throws IOException
     */
    @Test
    public void testCreateUserValidationFailed() throws IOException {
        final String[] expectedBody = { "Validation error" };
        when(mockUserService.validateUser(testUser1)).thenReturn(expectedBody);

        ResponseEntity<?> response = userController.createUser(testUser1);

        assertEquals(new ResponseEntity<>(expectedBody, HttpStatus.PRECONDITION_FAILED), response);
    }

    /**
     * Test creating a user when the file system fails
     * @throws IOException
     */
    @Test
    public void testCreateUserException() throws IOException {
        when(mockUserService.validateUser(testUser1)).thenReturn(new String[0]);
        when(mockUserService.createUser(testUser1)).thenThrow(new IOException());

        ResponseEntity<?> response = userController.createUser(testUser1);

        assertEquals(new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR), response);
    }

    /**
     * Test updating a user with a valid session key and user id
     * @throws IOException
     */
    @Test
    public void testUpdateUser() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockUserService.userExists(testUser1)).thenReturn(true);
        when(mockUserService.validateUser(testUser1)).thenReturn(new String[0]);
        when(mockUserService.updateUser(testUser1)).thenReturn(testUser1);

        ResponseEntity<?> response = userController.updateUser(testUser1, "session-1");

        assertEquals(new ResponseEntity<>(testUser1, HttpStatus.OK), response);
    }

    /**
     * Test updating an admin user's username
     * @throws IOException
     */
    @Test
    public void testUpdateAdminUsername() throws IOException {
        User adminUser = mock(User.class);
        when(adminUser.getID()).thenReturn(4L);
        when(adminUser.getUsername()).thenReturn("ADMIN");

        User updatedAdminUser = mock(User.class);
        when(updatedAdminUser.getID()).thenReturn(4L);
        when(updatedAdminUser.getUsername()).thenReturn("NEWADMIN");

        when(mockUserService.getUser(4L)).thenReturn(adminUser);
        when(mockUserService.userExists(updatedAdminUser)).thenReturn(true);
        when(mockAuthService.isAuthenticated("session-4")).thenReturn(4L);

        ResponseEntity<?> response = userController.updateUser(updatedAdminUser, "session-4");

        assertEquals(new ResponseEntity<>("Admin username cannot be changed.", HttpStatus.FORBIDDEN), response);
    }

    /**
     * Test updating a user with an invalid session key
     * @throws IOException
     */
    @Test
    public void testUpdateUserUnauthorized() throws IOException {
        when(mockAuthService.isAuthenticated("bad-session")).thenReturn(null);

        ResponseEntity<?> response = userController.updateUser(testUser1, "bad-session");

        assertEquals(new ResponseEntity<>("You must be logged in to execute this request.", HttpStatus.UNAUTHORIZED), response);
    }

    /**
     * Test updating a user that does not exist
     * @throws IOException
     */
    @Test
    public void testUpdateUserNotFound() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockUserService.userExists(testUser1)).thenReturn(false);

        ResponseEntity<?> response = userController.updateUser(testUser1, "session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.NOT_FOUND), response);
    }

    /**
     * Test updating a user that belongs to another user
     * @throws IOException
     */
    @Test
    public void testUpdateUserWrongUser() throws IOException {
        when(mockAuthService.isAuthenticated("session-2")).thenReturn(2L);

        ResponseEntity<?> response = userController.updateUser(testUser1, "session-2");

        assertEquals(new ResponseEntity<>("A user cannot edit another user.", HttpStatus.FORBIDDEN), response);
    }

    /**
     * Test updating a user that fails validation
     * @throws IOException
     */
    @Test
    public void testUpdateUserValidationFailed() throws IOException {
        final String[] expectedBody = { "Validation error" };
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockUserService.userExists(testUser1)).thenReturn(true);
        when(mockUserService.validateUser(testUser1)).thenReturn(expectedBody);

        ResponseEntity<?> response = userController.updateUser(testUser1, "session-1");

        assertEquals(new ResponseEntity<>(expectedBody, HttpStatus.PRECONDITION_FAILED), response);
    }

    /**
     * Test deleting a user with a valid session key and user id
     * @throws IOException
     */
    @Test
    public void testDeleteUser() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockUserService.deleteUser(1L)).thenReturn(true);

        ResponseEntity<?> response = userController.deleteUser(1L, "session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.OK), response);
    }

    /**
     * Test deleting a user with an invalid session key
     * @throws IOException
     */
    @Test
    public void testDeleteUserUnauthorized() throws IOException {
        when(mockAuthService.isAuthenticated("bad-session")).thenReturn(null);

        ResponseEntity<?> response = userController.deleteUser(1L, "bad-session");

        assertEquals(new ResponseEntity<>("You must be logged in to execute this request.", HttpStatus.UNAUTHORIZED), response);
    }

    /**
     * Test deleting a user that belongs to another user
     * @throws IOException
     */
    @Test
    public void testDeleteUserWrongUser() throws IOException {
        when(mockAuthService.isAuthenticated("session-2")).thenReturn(2L);

        ResponseEntity<?> response = userController.deleteUser(1L, "session-2");

        assertEquals(new ResponseEntity<>("A user cannot delete another user.", HttpStatus.FORBIDDEN), response);
    }

    /**
     * Test deleting a user that does not exist
     * @throws IOException
     */
    @Test
    public void testDeleteUserNotFound() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockUserService.deleteUser(1L)).thenReturn(false);

        ResponseEntity<?> response = userController.deleteUser(1L, "session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.NOT_FOUND), response);
    }

    /**
     * Test authenticating a user with valid credentials
     */
    @Test
    public void testAuthenticateUser() throws IOException {
        UserController.Credentials credentials = mock(UserController.Credentials.class);
        when(credentials.getUsername()).thenReturn("Engineering_Is_Better");
        when(credentials.getPassword()).thenReturn("0ur_Code_Will_Be_Robust");
        when(mockAuthService.authenticate("Engineering_Is_Better", "0ur_Code_Will_Be_Robust", Optional.empty())).thenReturn("session-1");

        ResponseEntity<?> response = userController.authenticateUser(credentials);

        assertEquals(new ResponseEntity<>("session-1", HttpStatus.OK), response);
    }

    /**
     * Test authenticating a user with invalid credentials
     */
    @Test
    public void testAuthenticateUserInvalidCredentials() throws IOException {
        UserController.Credentials credentials = mock(UserController.Credentials.class);
        when(credentials.getUsername()).thenReturn("bad-user");
        when(credentials.getPassword()).thenReturn("bad-password");
        when(mockAuthService.authenticate("bad-user", "bad-password", Optional.empty())).thenReturn(null);

        ResponseEntity<?> response = userController.authenticateUser(credentials);

        assertEquals(new ResponseEntity<>("Username or password is incorrect, please try again.", HttpStatus.PRECONDITION_FAILED), response);
    }

    /**
     * Test logging out a user with a valid session key
     */
    @Test
    public void testUserLogOut() {
        when(mockAuthService.invalidate("session-1")).thenReturn(true);

        ResponseEntity<?> response = userController.userLogOut("session-1");

        assertEquals(new ResponseEntity<>("The user has been logged out.", HttpStatus.OK), response);
    }

    /**
     * Test logging out a user with an already invalid session key
     */
    @Test
    public void testUserLogOutAlreadyInvalid() {
        when(mockAuthService.invalidate("bad-session")).thenReturn(false);

        ResponseEntity<?> response = userController.userLogOut("bad-session");

        assertEquals(new ResponseEntity<>("Session Key is already invalid.", HttpStatus.PRECONDITION_FAILED), response);
    }

    /**
     * Test getting a user when the file system fails
     * @throws IOException
     */
    @Test
    public void testGetUsersException() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockUserService.getUsers()).thenThrow(new IOException());

        ResponseEntity<?> response = userController.getUser("session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR), response);
    }

    /**
     * Test updating a user when the file system fails
     * @throws IOException
     */
    @Test
    public void testUpdateUserException() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockUserService.userExists(testUser1)).thenReturn(true);
        when(mockUserService.validateUser(testUser1)).thenReturn(new String[0]);
        when(mockUserService.updateUser(testUser1)).thenThrow(new IOException());

        ResponseEntity<?> response = userController.updateUser(testUser1, "session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR), response);
    }

    /**
     * Test deleting a user when the file system fails
     * @throws IOException
     */
    @Test
    public void testDeleteUserException() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockUserService.deleteUser(1L)).thenThrow(new IOException());

        ResponseEntity<?> response = userController.deleteUser(1L, "session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR), response);
    }

    /**
     * Test getting a user with a null session key
     * @throws IOException
     */
    @Test
    public void testGetUserNullSessionKey() throws IOException {
        ResponseEntity<?> response = userController.getUser(1L, null);

        assertEquals(new ResponseEntity<>("User is unauthorized", HttpStatus.UNAUTHORIZED), response);
    }

    /**
     * Test getting all users with a null session key
     * @throws IOException
     */
    @Test
    public void testGetUsersNullSessionKey() throws IOException {
        ResponseEntity<?> response = userController.getUser((String) null);

        assertEquals(new ResponseEntity<>("User is unauthorized", HttpStatus.UNAUTHORIZED), response);
    }

    /**
     * Test searching for users with a null session key
     * @throws IOException
     */
    @Test
    public void testSearchUsersNullSessionKey() throws IOException {
        ResponseEntity<?> response = userController.searchUsers("Levi", null);

        assertEquals(new ResponseEntity<>("User is unauthorized", HttpStatus.UNAUTHORIZED), response);
    }

    /**
     * Test updating a user with a null session key
     * @throws IOException
     */
    @Test
    public void testUpdateUserNullSessionKey() throws IOException {
        ResponseEntity<?> response = userController.updateUser(testUser1, null);

        assertEquals(new ResponseEntity<>("You must be logged in to execute this request.", HttpStatus.UNAUTHORIZED), response);
    }

    /**
     * Test deleting a user with a null session key
     * @throws IOException
     */
    @Test
    public void testDeleteUserNullSessionKey() throws IOException {
        ResponseEntity<?> response = userController.deleteUser(1L, null);

        assertEquals(new ResponseEntity<>("You must be logged in to execute this request.", HttpStatus.UNAUTHORIZED), response);
    }

    /**
     * Test logging out a user with a null session key
     */
    @Test
    public void testUserLogOutNullSessionKey() {
        ResponseEntity<?> response = userController.userLogOut(null);

        assertEquals(new ResponseEntity<>("Session Key does not exist", HttpStatus.NOT_FOUND), response);
    }

    /**
     * Test search users with a null name
     */
    @Test
    public void testSearchUsersNullName(){
        ResponseEntity<?> response =  userController.searchUsers(null, "session-1");

        assertEquals(new ResponseEntity<>("Please specify a query.", HttpStatus.EXPECTATION_FAILED), response);
    }

    /**
     * Test validating a session key
     * @throws IOException
     */
    @Test
    public void testValidateSessionKey() throws IOException{
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockUserService.getUser(1L)).thenReturn(testUser1);

        ResponseEntity<?> response = userController.validateSessionKey("session-1");

        assertEquals(new ResponseEntity<>(testUser1, HttpStatus.OK), response);
    }

    /**
     * Test validating an invalid session key
     */
    @Test
    public void testValidateSessionKeyInvalid(){
        when(mockAuthService.isAuthenticated("bad-session")).thenReturn(null);

        ResponseEntity<?> response = userController.validateSessionKey("bad-session");

        assertEquals(new ResponseEntity<>(HttpStatus.NOT_ACCEPTABLE), response);
    }

    /**
     * Test validate session key IOException
     * @throws IOException
     */
    @Test
    public void testValidateSessionKeyIOException() throws IOException{
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockUserService.getUser(1L)).thenThrow(new IOException());

        ResponseEntity<?> response = userController.validateSessionKey("session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR), response);
    }

    /**
     * Test setting and getting username for credentials
     */
    @Test
    public void testCredentialsGetUsername(){
        UserController.Credentials credentials = new UserController.Credentials();
        credentials.setUsername("testUser");

        assertEquals("testUser", credentials.getUsername());
    }

    /**
     * Test setting and getting password for credentials
     */
    @Test
    public void testCredentialsGetPassword(){
        UserController.Credentials credentials = new UserController.Credentials();
        credentials.setPassword("testPassword");

        assertEquals("testPassword", credentials.getPassword());
    }

    @Test
    public void testHasTotpTrue() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockAuthService.userHasTotp(1L, false, true)).thenReturn(true);

        ResponseEntity<?> response = userController.hasTotp("session-1");

        assertEquals(new ResponseEntity<>("true", HttpStatus.OK), response);
    }

    @Test
    public void testHasTotpFalse() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockAuthService.userHasTotp(1L, false, true)).thenReturn(false);

        ResponseEntity<?> response = userController.hasTotp("session-1");

        assertEquals(new ResponseEntity<>("false", HttpStatus.NO_CONTENT), response);
    }

    @Test
    public void testHasTotpUnauthorized() throws IOException {
        when(mockAuthService.isAuthenticated("bad-session")).thenReturn(null);

        ResponseEntity<?> response = userController.hasTotp("bad-session");

        assertEquals(new ResponseEntity<>("You must be logged in to execute this request.", HttpStatus.UNAUTHORIZED), response);
    }

    @Test
    public void testHasTotpNullSessionKey() throws IOException {
        ResponseEntity<?> response = userController.hasTotp(null);

        assertEquals(new ResponseEntity<>("You must be logged in to execute this request.", HttpStatus.UNAUTHORIZED), response);
    }

    @Test
    public void testHasTotpException() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockAuthService.userHasTotp(1L, false, true)).thenThrow(new IOException());

        ResponseEntity<?> response = userController.hasTotp("session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR), response);
    }

    @Test
    public void testStartTotp() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockAuthService.userHasTotp(1L, false, true)).thenReturn(false);
        when(mockAuthService.userHasTotp(1L, true, false)).thenReturn(false);
        when(mockUserService.getUser(1L)).thenReturn(testUser1);
        when(mockAuthService.startTotpSetup(1L)).thenReturn("JBSWY3DPEHPK3PXP");

        ResponseEntity<?> response = userController.startTotp("session-1");

        assertEquals(new ResponseEntity<>("JBSWY3DPEHPK3PXP", HttpStatus.OK), response);
    }

    @Test
    public void testStartTotpAlreadyEnabled() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockAuthService.userHasTotp(1L, false, true)).thenReturn(true);

        ResponseEntity<?> response = userController.startTotp("session-1");

        assertEquals(new ResponseEntity<>("TOTP has already been enabled for this user.", HttpStatus.EXPECTATION_FAILED), response);
    }

    @Test
    public void testStartTotpRestartsPreviousSetup() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockAuthService.userHasTotp(1L, false, true)).thenReturn(false);
        when(mockAuthService.userHasTotp(1L, true, false)).thenReturn(true);
        when(mockUserService.getUser(1L)).thenReturn(testUser1);
        when(mockAuthService.startTotpSetup(1L)).thenReturn("JBSWY3DPEHPK3PXP");

        ResponseEntity<?> response = userController.startTotp("session-1");

        verify(mockAuthService).cancelTotpSetup(1L);
        assertEquals(new ResponseEntity<>("JBSWY3DPEHPK3PXP", HttpStatus.OK), response);
    }

    @Test
    public void testStartTotpUnauthorized() throws IOException {
        when(mockAuthService.isAuthenticated("bad-session")).thenReturn(null);

        ResponseEntity<?> response = userController.startTotp("bad-session");

        assertEquals(new ResponseEntity<>("You must be logged in to execute this request.", HttpStatus.UNAUTHORIZED), response);
    }

    @Test
    public void testStartTotpNullSessionKey() throws IOException {
        ResponseEntity<?> response = userController.startTotp(null);

        assertEquals(new ResponseEntity<>("You must be logged in to execute this request.", HttpStatus.UNAUTHORIZED), response);
    }

    @Test
    public void testStartTotpException() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockAuthService.userHasTotp(1L, false, true)).thenThrow(new IOException());

        ResponseEntity<?> response = userController.startTotp("session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR), response);
    }

    @Test
    public void testFinishTotp() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockAuthService.userHasTotp(1L, true, false)).thenReturn(true);
        when(mockAuthService.finishTotpSetup(1L, 123456)).thenReturn(true);

        ResponseEntity<?> response = userController.finishTotp("session-1", 123456);

        assertEquals(new ResponseEntity<>(HttpStatus.OK), response);
    }

    @Test
    public void testFinishTotpWrongCode() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockAuthService.userHasTotp(1L, true, false)).thenReturn(true);
        when(mockAuthService.finishTotpSetup(1L, 000000)).thenReturn(false);

        ResponseEntity<?> response = userController.finishTotp("session-1", 000000);

        assertEquals(new ResponseEntity<>(new String[] { "The code provided is not correct." }, HttpStatus.EXPECTATION_FAILED), response);
    }

    @Test
    public void testFinishTotpNoActiveSetup() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockAuthService.userHasTotp(1L, true, false)).thenReturn(false);

        ResponseEntity<?> response = userController.finishTotp("session-1", 123456);

        assertEquals(new ResponseEntity<>(new String[] { "Not currently setting up 2FA." }, HttpStatus.BAD_REQUEST), response);
    }

    @Test
    public void testFinishTotpUnauthorized() throws IOException {
        when(mockAuthService.isAuthenticated("bad-session")).thenReturn(null);

        ResponseEntity<?> response = userController.finishTotp("bad-session", 123456);

        assertEquals(new ResponseEntity<>("You must be logged in to execute this request.", HttpStatus.UNAUTHORIZED), response);
    }

    @Test
    public void testFinishTotpNullSessionKey() throws IOException {
        ResponseEntity<?> response = userController.finishTotp(null, 123456);

        assertEquals(new ResponseEntity<>("You must be logged in to execute this request.", HttpStatus.UNAUTHORIZED), response);
    }

    @Test
    public void testFinishTotpException() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockAuthService.userHasTotp(1L, true, false)).thenThrow(new IOException());

        ResponseEntity<?> response = userController.finishTotp("session-1", 123456);

        assertEquals(new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR), response);
    }

    @Test
    public void testCancelTotp() {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockAuthService.cancelTotpSetup(1L)).thenReturn(true);

        ResponseEntity<?> response = userController.cancelTotp("session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.OK), response);
    }

    @Test
    public void testCancelTotpNotFound() {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockAuthService.cancelTotpSetup(1L)).thenReturn(false);

        ResponseEntity<?> response = userController.cancelTotp("session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.NOT_FOUND), response);
    }

    @Test
    public void testCancelTotpUnauthorized() {
        when(mockAuthService.isAuthenticated("bad-session")).thenReturn(null);

        ResponseEntity<?> response = userController.cancelTotp("bad-session");

        assertEquals(new ResponseEntity<>("You must be logged in to execute this request.", HttpStatus.UNAUTHORIZED), response);
    }

    @Test
    public void testCancelTotpNullSessionKey() {
        ResponseEntity<?> response = userController.cancelTotp(null);

        assertEquals(new ResponseEntity<>("You must be logged in to execute this request.", HttpStatus.UNAUTHORIZED), response);
    }

    @Test
    public void testRemoveTotp() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockAuthService.userHasTotp(1L, false, true)).thenReturn(true);
        when(mockAuthService.removeTotp(1L)).thenReturn(true);

        ResponseEntity<?> response = userController.removeTotp("session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.OK), response);
    }

    @Test
    public void testRemoveTotpNotFound() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockAuthService.userHasTotp(1L, false, true)).thenReturn(false);

        ResponseEntity<?> response = userController.removeTotp("session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.NOT_FOUND), response);
    }

    @Test
    public void testRemoveTotpUnauthorized() throws IOException {
        when(mockAuthService.isAuthenticated("bad-session")).thenReturn(null);

        ResponseEntity<?> response = userController.removeTotp("bad-session");

        assertEquals(new ResponseEntity<>("You must be logged in to execute this request.", HttpStatus.UNAUTHORIZED), response);
    }

    @Test
    public void testRemoveTotpNullSessionKey() throws IOException {
        ResponseEntity<?> response = userController.removeTotp(null);

        assertEquals(new ResponseEntity<>("You must be logged in to execute this request.", HttpStatus.UNAUTHORIZED), response);
    }

    @Test
    public void testRemoveTotpException() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockAuthService.userHasTotp(1L, false, true)).thenThrow(new IOException());

        ResponseEntity<?> response = userController.removeTotp("session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR), response);
    }

    @Test
    public void testAuthenticateUserTotpRequired() throws IOException {
        UserController.Credentials credentials = mock(UserController.Credentials.class);
        when(credentials.getUsername()).thenReturn("Engineering_Is_Better");
        when(credentials.getPassword()).thenReturn("0ur_Code_Will_Be_Robust");
        when(credentials.getTotpCode()).thenReturn(Optional.empty());
        when(mockAuthService.requiresTotp("Engineering_Is_Better", "0ur_Code_Will_Be_Robust")).thenReturn(true);

        ResponseEntity<?> response = userController.authenticateUser(credentials);

        assertEquals(new ResponseEntity<>("A TOTP code is required. Please try again.", HttpStatus.EXPECTATION_FAILED), response);
    }

    @Test
    public void testAuthenticateUserException() throws IOException {
        UserController.Credentials credentials = mock(UserController.Credentials.class);
        when(credentials.getUsername()).thenReturn("Engineering_Is_Better");
        when(credentials.getPassword()).thenReturn("0ur_Code_Will_Be_Robust");
        when(credentials.getTotpCode()).thenReturn(Optional.empty());
        when(mockAuthService.requiresTotp("Engineering_Is_Better", "0ur_Code_Will_Be_Robust")).thenThrow(new IOException());

        ResponseEntity<?> response = userController.authenticateUser(credentials);

        assertEquals(new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR), response);
    }

    @Test
    public void testRemoveTotpInternalError() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockAuthService.userHasTotp(1L, false, true)).thenReturn(true);
        when(mockAuthService.removeTotp(1L)).thenReturn(false);

        ResponseEntity<?> response = userController.removeTotp("session-1");

        assertEquals(new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR), response);
    }

    @Test
    public void testAuthenticateUserWithTotp() throws IOException {
        UserController.Credentials credentials = mock(UserController.Credentials.class);
        when(credentials.getUsername()).thenReturn("Engineering_Is_Better");
        when(credentials.getPassword()).thenReturn("0ur_Code_Will_Be_Robust");
        when(credentials.getTotpCode()).thenReturn(Optional.of(123456));
        when(mockAuthService.requiresTotp("Engineering_Is_Better", "0ur_Code_Will_Be_Robust")).thenReturn(true);
        when(mockAuthService.authenticate("Engineering_Is_Better", "0ur_Code_Will_Be_Robust", Optional.of(123456))).thenReturn("session-1");

        ResponseEntity<?> response = userController.authenticateUser(credentials);

        assertEquals(new ResponseEntity<>("session-1", HttpStatus.OK), response);
    }
}