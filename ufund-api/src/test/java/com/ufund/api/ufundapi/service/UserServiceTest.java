package com.ufund.api.ufundapi.service;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static com.ufund.api.ufundapi.AssertHelpers.*;
import com.ufund.api.ufundapi.model.User;
import com.ufund.api.ufundapi.persistence.Snowflake;
import com.ufund.api.ufundapi.persistence.UserDAO;
import com.ufund.api.ufundapi.persistence.UserFileDAO;

@Tag("Service-tier")
public class UserServiceTest {

    private UserService userService;
    private UserDAO mockUserDAO;

    @BeforeEach
    public void setupUserService() {
        mockUserDAO = mock(UserDAO.class);
        userService = new UserService(mockUserDAO);
    }

    @Test
    public void testGetUsers() throws IOException {
        User[] expected = { new User(1L, "Kevin", "kevin123", "Password1!") };

        when(mockUserDAO.getUsers()).thenReturn(expected);

        User[] actual = userService.getUsers();

        assertEquals(expected.length, actual.length);
        verify(mockUserDAO).getUsers();
    }

    @Test
    public void testGetUser() throws IOException {
        User expected = new User(1L, "Kevin", "kevin123", "Password1!");

        when(mockUserDAO.getUser(1L)).thenReturn(expected);

        User actual = userService.getUser(1L);

        assertEquals(expected, actual);
        verify(mockUserDAO).getUser(1L);
    }

    @Test
    public void testUserExistsTrue() throws IOException {
        User user = new User(1L, "Kevin", "kevin123", "Password1!");

        when(mockUserDAO.userExists(1L)).thenReturn(true);

        assertTrue(userService.userExists(user));
        verify(mockUserDAO).userExists(1L);
    }

    @Test
    public void testDeleteUserById() throws IOException {
        when(mockUserDAO.deleteUser(1L)).thenReturn(true);

        assertTrue(userService.deleteUser(1L));
        verify(mockUserDAO).deleteUser(1L);
    }

    @Test
    public void testDeleteUserByObject() throws IOException {
        User user = new User(1L, "Kevin", "kevin123", "Password1!");

        when(mockUserDAO.deleteUser(1L)).thenReturn(true);

        assertTrue(userService.deleteUser(user));
        verify(mockUserDAO).deleteUser(1L);
    }

    @Test
    public void testUpdateUser() throws IOException {
        User user = new User(1L, "Kevin", "kevin123", "Password1!");

        when(mockUserDAO.updateUser(user)).thenReturn(user);

        assertEquals(user, userService.updateUser(user));
        verify(mockUserDAO).updateUser(user);
    }

    /**
     * Test finding users with a valid name
     * @throws IOException
     */
    @Test
    public void testFindUsers() throws IOException {
        User user = new User(1L, "Kevin", "kevin123", "Password1!");

        when(mockUserDAO.findUsers("Kevin")).thenReturn(new User[] { user });

        User[] result = userService.findUsers("Kevin");

        assertEquals(1, result.length);
        assertEquals(user, result[0]);
    }

    /**
     * Test finding users that do not exist
     * @throws IOException
     */
    @Test
    public void testFindUsersNotFound() throws IOException {
        when(mockUserDAO.findUsers("Nobody")).thenReturn(new User[] {});

        User[] result = userService.findUsers("Nobody");

        assertEquals(0, result.length);
    }

    /**
     * Test creating a user with valid credentials
     * @throws IOException
     */
    @Test
    public void testCreateUser() throws IOException {
        User user = new User(new Snowflake(UserFileDAO.USER_NODE_ID).nextId(), "Kevin", "kevin123", "Password1!");

        when(mockUserDAO.findUsers("Kevin")).thenReturn(new User[] {});
        when(mockUserDAO.createUser(user)).thenReturn(user);

        User result = userService.createUser(user);

        assertEquals(user, result);
        verify(mockUserDAO).createUser(user);
    }

    /**
     * Test validating a user with a duplicate username returns an error
     * @throws IOException
     */
    @Test
    public void testValidateUserDuplicateUsername() throws IOException {
        User existing = new User(2L, "Kevin", "kevin123", "Password1!");
        User newUser = new User(1L, "Kevin", "kevin123", "Password1!");

        when(mockUserDAO.findUsers("Kevin")).thenReturn(new User[] { existing });

        assertContains(userService.validateUser(newUser), User.ValidationStatus.INVALID_USERNAME_TAKEN.getMessage());
    }

    /**
     * Test validating a valid user returns null
     * @throws IOException
     */
    @Test
    public void testValidateUserValid() throws IOException {
        User user = new User(1L, "Kevin", "kevin123", "Password1!");

        when(mockUserDAO.findUsers("Kevin")).thenReturn(new User[0]);

        assertEmpty(userService.validateUser(user));
    }

    /**
     * Test validating a user with a name that is too short returns an error
     * @throws IOException
     */
    @Test
    public void testValidateUserNameTooShort() throws IOException {
        User user = new User(new Snowflake(UserFileDAO.USER_NODE_ID).nextId(), "", "kevin123", "Password1!");
        when(mockUserDAO.findUsers(null)).thenReturn(new User[] {});

        assertContains(userService.validateUser(user), User.ValidationStatus.INVALID_NAME_SHORT.getMessage());
    }

    /**
     * Test validating a user with a username that is too short returns an error
     * @throws IOException
     */
    @Test
    public void testValidateUserUsernameTooShort() throws IOException {
        User user = new User(new Snowflake(UserFileDAO.USER_NODE_ID).nextId(), "Kevin", "", "Password1!");
        when(mockUserDAO.findUsers("Kevin")).thenReturn(new User[] {});

        assertContains(userService.validateUser(user), User.ValidationStatus.INVALID_USERNAME_SHORT.getMessage());
    }

    /**
     * Test validating a user with a password that is too short returns an error
     * @throws IOException
     */
    @Test
    public void testValidateUserInvalidPasswordShort() throws IOException {
        User user = new User(new Snowflake(UserFileDAO.USER_NODE_ID).nextId(), "Kevin", "kevin123", "A1!");

        when(mockUserDAO.findUsers("Kevin")).thenReturn(new User[0]);

        assertContains(userService.validateUser(user), User.ValidationStatus.INVALID_PASSWORD_SHORT.getMessage());
    }

    /**
     * Test validating a user with a password with no lowercase returns an error
     * @throws IOException
     */
    @Test
    public void testValidateUserInvalidPasswordNoLowercase() throws IOException {
        User user = new User(new Snowflake(UserFileDAO.USER_NODE_ID).nextId(), "Kevin", "kevin123", "PASSWORD1!");

        when(mockUserDAO.findUsers("Kevin")).thenReturn(new User[0]);

        assertContains(userService.validateUser(user), User.ValidationStatus.INVALID_PASSWORD_NO_LOWERCASE.getMessage());
    }

    /**
     * Test validating a user with a password with no uppercase returns an error
     * @throws IOException
     */
    @Test
    public void testValidateUserInvalidPasswordNoUppercase() throws IOException {
        User user = new User(new Snowflake(UserFileDAO.USER_NODE_ID).nextId(), "Kevin", "kevin123", "password1!");

        when(mockUserDAO.findUsers("Kevin")).thenReturn(new User[0]);

        assertContains(userService.validateUser(user), User.ValidationStatus.INVALID_PASSWORD_NO_UPPERCASE.getMessage());
    }

    /**
     * Test validating a user with a password with no digit returns an error
     * @throws IOException
     */
    @Test
    public void testValidateUserInvalidPasswordNoDigit() throws IOException {
        User user = new User(new Snowflake(UserFileDAO.USER_NODE_ID).nextId(), "Kevin", "kevin123", "Password!");

        when(mockUserDAO.findUsers("Kevin")).thenReturn(new User[0]);

        assertContains(userService.validateUser(user), User.ValidationStatus.INVALID_PASSWORD_NO_DIGIT.getMessage());
    }

    /**
     * Test validating a user with a password with no special character returns an error
     * @throws IOException
     */
    @Test
    public void testValidateUserInvalidPasswordNoSpecialChar() throws IOException {
        User user = new User(new Snowflake(UserFileDAO.USER_NODE_ID).nextId(), "Kevin", "kevin123", "Password1");

        when(mockUserDAO.findUsers("Kevin")).thenReturn(new User[0]);

        assertContains(userService.validateUser(user), User.ValidationStatus.INVALID_PASSWORD_NO_SPECIAL_CHAR.getMessage());
    }

    /**
     * Test validateName returns valid for a valid name
     */
    @Test
    public void testValidateNameValid() {
        assertEmpty(User.validateName("Kevin"));
    }

    // TODO: Shouldn't a lot of these be in UserTest? -KG
    /**
     * Test validateName returns invalid for a null name
     */
    @Test
    public void testValidateNameNull() {
        assertContains(User.validateName(null), User.ValidationStatus.INVALID_NAME_SHORT);
    }

    /**
     * Test validateName returns invalid for a name that is too long
     */
    @Test
    public void testValidateNameTooLong() {
        char[] chars = new char[User.MAX_NAME_CHARS + 1];
        java.util.Arrays.fill(chars, 'a');
        assertContains(User.validateName(new String(chars)), User.ValidationStatus.INVALID_NAME_LONG);
    }

    /**
     * Test validateUsername returns valid for a valid username
     */
    @Test
    public void testValidateUsernameValid() {
        assertEmpty(User.validateUsername("kevin123"));
    }

    /**
     * Test validateUsername returns invalid for a null username
     */
    @Test
    public void testValidateUsernameNull() {
        assertContains(User.validateUsername(null), User.ValidationStatus.INVALID_USERNAME_SHORT);
    }

    /**
     * Test validateUsername returns invalid for a username that is too long
     */
    @Test
    public void testValidateUsernameTooLong() {
        char[] chars = new char[User.MAX_USERNAME_CHARS + 1];
        java.util.Arrays.fill(chars, 'a');
        assertContains(User.validateUsername(new String(chars)), User.ValidationStatus.INVALID_USERNAME_LONG);
    }

    /**
     * Test validateUsername returns invalid for a username with an illegal character
     */
    @Test
    public void testValidateUsernameIllegalChar() {
        assertContains(User.validateUsername("kevin 123"), User.ValidationStatus.INVALID_USERNAME_ILLEGAL_CHAR);
    }

    /**
     * Test validatePassword returns valid for a valid password
     */
    @Test
    public void testValidatePasswordValid() {
        assertEmpty(User.validatePassword("Password1!"));
    }

    /**
     * Test validatePassword returns invalid for a null password
     */
    @Test
    public void testValidatePasswordNull() {
        assertContains(User.validatePassword(null), User.ValidationStatus.INVALID_PASSWORD_SHORT);
    }

    /**
     * Test validatePassword returns invalid for a password that is too long
     */
    @Test
    public void testValidatePasswordTooLong() {
        char[] chars = new char[User.MAX_PASSWORD_CHARS + 1];
        java.util.Arrays.fill(chars, 'a');
        assertContains(User.validatePassword(new String(chars)), User.ValidationStatus.INVALID_PASSWORD_LONG);
    }

    /**
     * Test validatePassword returns invalid for a password with no lowercase
     */
    @Test
    public void testValidatePasswordNoLowercase() {
        assertContains(User.validatePassword("PASSWORD1!"), User.ValidationStatus.INVALID_PASSWORD_NO_LOWERCASE);
    }

    /**
     * Test validatePassword returns invalid for a password with no uppercase
     */
    @Test
    public void testValidatePasswordNoUppercase() {
        assertContains(User.validatePassword("password1!"), User.ValidationStatus.INVALID_PASSWORD_NO_UPPERCASE);
    }

    /**
     * Test validatePassword returns invalid for a password with no digit
     */
    @Test
    public void testValidatePasswordNoDigit() {
        assertContains(User.validatePassword("Password!"), User.ValidationStatus.INVALID_PASSWORD_NO_DIGIT);
    }

    /**
     * Test validatePassword returns invalid for a password with no special character
     */
    @Test
    public void testValidatePasswordNoSpecialChar() {
        assertContains(User.validatePassword("Password1"), User.ValidationStatus.INVALID_PASSWORD_NO_SPECIAL_CHAR);
    }

    @Test
    public void testValidateUserSameIdSkip() throws IOException {
        User user = new User(1L, "Kevin", "kevin123", "Password1!");
        when(mockUserDAO.findUsers("Kevin")).thenReturn(new User[] { user });

        String[] result = userService.validateUser(user);

        assertEquals(0, result.length);
    }

    @Test
    public void testValidateUserDifferentUsername() throws IOException {
        User existing = new User(2L, "Kevin", "different123", "Password1!");
        User newUser = new User(1L, "Kevin", "kevin123", "Password1!");
        when(mockUserDAO.findUsers("Kevin")).thenReturn(new User[] { existing });

        String[] result = userService.validateUser(newUser);

        assertEquals(0, result.length);
    }

    @Test
    public void testValidateUserUsernameIllegalChar() throws Exception {
        User user = new User(new Snowflake(UserFileDAO.USER_NODE_ID).nextId(), "Kevin", "kevin123", "Password1!");
        java.lang.reflect.Field field = User.class.getDeclaredField("username");
        field.setAccessible(true);
        field.set(user, "kevin 123");
        when(mockUserDAO.findUsers("Kevin")).thenReturn(new User[0]);

        String[] result = userService.validateUser(user);

        assertTrue(result.length > 0);
        assertTrue(result[0].contains("illegal character"));
    }

    @Test
    public void testValidateUserNameTooLong() throws Exception {
        User user = new User(new Snowflake(UserFileDAO.USER_NODE_ID).nextId(), "Kevin", "kevin123", "Password1!");
        java.lang.reflect.Field field = User.class.getDeclaredField("name");
        field.setAccessible(true);
        field.set(user, "a".repeat(User.MAX_NAME_CHARS + 1));
        when(mockUserDAO.findUsers(user.getName())).thenReturn(new User[0]);

        String[] result = userService.validateUser(user);

        assertTrue(result.length > 0);
        assertTrue(result[0].contains("cannot be more than"));
    }

    @Test
    public void testValidateUserUsernameTooLong() throws Exception {
        User user = new User(new Snowflake(UserFileDAO.USER_NODE_ID).nextId(), "Kevin", "kevin123", "Password1!");
        java.lang.reflect.Field field = User.class.getDeclaredField("username");
        field.setAccessible(true);
        field.set(user, "a".repeat(User.MAX_USERNAME_CHARS + 1));
        when(mockUserDAO.findUsers("Kevin")).thenReturn(new User[0]);

        String[] result = userService.validateUser(user);

        assertTrue(result.length > 0);
        assertTrue(result[0].contains("cannot be more than"));
    }

    @Test
    public void testValidateUserPasswordTooLong() throws Exception {
        User user = new User(new Snowflake(UserFileDAO.USER_NODE_ID).nextId(), "Kevin", "kevin123", "Password1!");
        java.lang.reflect.Field field = User.class.getDeclaredField("password");
        field.setAccessible(true);
        field.set(user, "a".repeat(User.MAX_PASSWORD_CHARS + 1));
        when(mockUserDAO.findUsers("Kevin")).thenReturn(new User[0]);

        String[] result = userService.validateUser(user);

        assertTrue(result.length > 0);
        assertTrue(result[0].contains("cannot be more than"));
    }
}