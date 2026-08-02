package com.ufund.api.ufundapi.model;

import java.io.IOException;


import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.ufund.api.ufundapi.AssertHelpers.*;
import com.ufund.api.ufundapi.persistence.UserFileDAO;

/**
 * @author Levi Haley
 * @author Kevin Botsis
 */
@Tag("Model-tier")
public class UserTest {

    static final String STRING_FORMAT = "User [id=%d, name=%s, username=%s, password=%s]";
    private User testUser;
    private User user1;
    private User user2;
    private User user3;
    private User user4;
    private User user5;
    private User invalidIDUser;
    private User invalidNameUser;
    private User invalidUsernameUser;
    private User invalidPasswordUser;

    @BeforeEach
    public void setUp() throws IOException {
        testUser = new User(1L, "Kevin", "kevin123", "Password1!");
        user1 = new User(UserFileDAO.nextID(), "Levi Haley", "Engineering_Is_Better", "0ur_Code_Will_Be_Robust");
        user2 = new User(UserFileDAO.nextID(), "Sahil Bachu", "Chris_Martin_Lover", "SahilMartin4ever!");
        user3 = new User(UserFileDAO.nextID(), "Orion Mulgrew", "LinuxMan42", "hAbdyt^nlk1");
        user4 = new User(UserFileDAO.nextID(), "Kevin Botsis", "PearProgrammer", "C3_AtHeart");
        user5 = new User(UserFileDAO.nextID(), "Kyle Gilbert", "CSharper57", "I_Love_261");
        invalidIDUser = new User(0, "John Doe", "UserName2007", "PassW0rd!");
        invalidNameUser = new User(UserFileDAO.nextID(), "", "UserName2007", "PassW0rd!");
        invalidUsernameUser = new User(UserFileDAO.nextID(), "John Doe", "Engineering_Is_Better", "PassW0rd!");
        invalidPasswordUser = new User(UserFileDAO.nextID(), "John Doe", "UserName2007", "");
    }

    @Test
    public void testCtor() {
        long expected_id = 1L;
        String expected_name = "Kevin";
        String expected_username = "kevin123";
        String expected_password = "Password1!";
        User user = new User(expected_id, expected_name, expected_username, expected_password);
        assertEquals(expected_id, user.getID());
        assertEquals(expected_name, user.getName());
        assertEquals(expected_username, user.getUsername());
        assertEquals(expected_password, user.getPassword());
    }
    
    @Test
    public void testEquals() {
        // Create expected Data
        long expected_id = 1L;
        String expected_name = "Kevin";
        String expected_username = "kevin123";
        String expected_password = "Password1!";

        // Attempt to make user using expected data
        User user = new User(expected_id, expected_name, expected_username, expected_password);

        // A user should always be equal to itself.
        assertEquals(user, user);
    }

    @Test
    public void testSetName() {
        String expected_name = "Yuji";
        testUser.setName(expected_name);
        assertEquals(expected_name, testUser.getName());
    }

    @Test
    public void testSetUsername() {
        String expected_username = "megumi_420";
        testUser.setUsername(expected_username);
        assertEquals(expected_username, testUser.getUsername());
    }

    @Test
    public void testSetPassword() {
        String expected_password = "ILov3@JJK";
        testUser.setPassword(expected_password);
        assertEquals(expected_password, testUser.getPassword());
    }

    @Test
    public void testToString() {
        long id = 1L;
        String name = "Kevin";
        String username = "kevin123";
        String password = "Password1!";
        String expected_string = String.format(STRING_FORMAT, id, name, username, password);
        User user = new User(id, name, username, password);
        assertEquals(expected_string, user.toString());
    }

    @Test
    public void testValidID() {        
        assertEmpty(User.validateID(user1.getID()));
        assertContains(User.validateID(0L), User.ValidationStatus.INVALID_ID);
    }

    @Test
    public void testValidName() {
        assertEmpty(User.validateName(user1.getName()));
        assertContains(User.validateName(""), User.ValidationStatus.INVALID_NAME_SHORT);
        assertContains(User.validateName("a".repeat(100)), User.ValidationStatus.INVALID_NAME_LONG);
    }

    @Test
    public void testValidUsername() {
        assertEmpty(User.validateUsername(user1.getUsername()));
        assertContains(User.validateUsername(""), User.ValidationStatus.INVALID_USERNAME_SHORT);
        assertContains(User.validateUsername("^_^"), User.ValidationStatus.INVALID_USERNAME_ILLEGAL_CHAR);
    }

    @Test
    public void testValidPassword() {
        assertEmpty(User.validatePassword("Password123!"));
        assertContains(User.validatePassword("ImNotSpecial0"), User.ValidationStatus.INVALID_PASSWORD_NO_SPECIAL_CHAR);
    }

    @Test
    public void testValidUser() {
        assertEmpty(User.validateUser(user1, true));
        assertContains(User.validateUser(invalidIDUser, true), User.ValidationStatus.INVALID_ID);
    }

    @Test
    public void testIsValid() {
        assertTrue(user1.isValid());
        assertFalse(invalidIDUser.isValid());
        assertFalse(invalidNameUser.isValid());
    }

    @Test
    public void testInvalidUsernameIllegalCharacter() {
        User user = new User(1L, "Kevin", "kevin@123", "Password1!");
        assertFalse(user.isValid());
    }

    @Test
    public void testUsernameLong() {
        String longUsername = "a".repeat(User.MAX_USERNAME_CHARS + 1);
        assertContains(User.validateUsername(longUsername), User.ValidationStatus.INVALID_USERNAME_LONG);
    }

    @Test
    public void testSetPasswordBlank(){
        user1.setPassword(null);

        assertNull(user1.getPassword());
    }
    
    @Test
    public void testGetCreationTimeStamp(){
        long timestamp = user1.getCreationTimestamp();

        assertTrue(timestamp>0);
    }

    @Test
    public void testGetLastUpdateTimeStamp() {
        long timestamp = user1.getLastUpdateTimestamp();

        assertTrue(timestamp>=0);
    }

    @Test
    public void testDeepEqualsIsTrue() {
        User other = new User(1L, "Kevin", "kevin123", "Password1!");
        assertTrue(testUser.equals(other, true));
    }

    @Test
    public void testDeepEqualsFalse(){
        User other = new User(2L, "Different", "different123", "Password1!");
        assertFalse(testUser.equals(other, false));
    }

    @Test
    public void testShallowEquals() {
        User other = new User(1L, "Different", "different123", "Password1!");
        assertTrue(testUser.equals(other, false));
    }

    @Test
    public void testEqualsNonUser() {
        assertFalse(testUser.equals("not a user", false));
    }

    @Test
    public void testDeepEqualsDifferentName() {
        User other = new User(1L, "Different", "kevin123", "Password1!");
        assertFalse(testUser.equals(other, true));
    }

    @Test
    public void testDeepEqualsDifferentUsername() {
        User other = new User(1L, "Kevin", "different123", "Password1!");
        assertFalse(testUser.equals(other, true));
    }

    @Test
    public void testDeepEqualsDifferentPassword() {
        User other = new User(1L, "Kevin", "kevin123", "Different1!");
        assertFalse(testUser.equals(other, true));
    }

    @Test
    public void testShallowEqualsDifferentID() {
        User other = new User(2L, "Kevin", "kevin123", "Password1!");
        assertFalse(testUser.equals(other, false));
    }

    @Test
    public void testDeepEqualsDifferentID() {
        User other = new User(2L, "Kevin", "kevin123", "Password1!");
        assertFalse(testUser.equals(other, true));
    }
}
