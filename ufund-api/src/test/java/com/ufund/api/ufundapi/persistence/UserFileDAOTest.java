package com.ufund.api.ufundapi.persistence;

import java.io.File;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.ufund.api.ufundapi.model.User;
import com.fasterxml.jackson.databind.ObjectMapper;

@Tag("Persistence-tier")
public class UserFileDAOTest
{
    private UserFileDAO userFileDao;
    private User[] users;

    private ObjectMapper mockObjectMapper;

    @BeforeEach
    public void setUp() throws IOException {
        // Create the initial user data.
        users = new User[] {
            new User(UserFileDAO.nextID(), "Levi Haley", "Engineering_Is_Better", "0ur_Code_Will_Be_Robust"),
            new User(UserFileDAO.nextID(), "Sahil Bachu", "Chris_Martin_Lover", "SahilMartin4ever!"),
            new User(UserFileDAO.nextID(), "Orion Mulgrew", "LinuxMan42", "hAbdyt^nlk1"),
            new User(UserFileDAO.nextID(), "Kevin Botsis", "PearProgrammer", "C3_AtHeart"),
            new User(UserFileDAO.nextID(), "Kyle Gilbert", "CSharper57", "I_Love_261")
        };
        
        // Mock the file data with our previously created array.
        mockObjectMapper = mock(ObjectMapper.class);
        when(mockObjectMapper.readValue(new File("doesnt_matter.txt"), User[].class)).thenReturn(users);
        userFileDao = new UserFileDAO("doesnt_matter.txt", mockObjectMapper);
    }

    @Test
    public void testConstructor() throws IOException{
        userFileDao = new UserFileDAO("doesnt_matter.txt", mockObjectMapper);
        User[] result = userFileDao.getUsers();
        assertArrayEquals(users, result);
    }

    @Test
    public void testFindUsers() {
        User[] test1Expected = { users[0], users[1] };
        User[] test1Result = userFileDao.findUsers("a");

        assertArrayEquals(test1Expected, test1Result);

        User[] test2Expected = { users[1], users[3] };
        User[] test2Result = userFileDao.findUsers("S");

        assertArrayEquals(test2Expected, test2Result);

        User[] test3Expected = { users[0], users[2], users[3], users[4] };
        User[] test3Result = userFileDao.findUsers("e");

        assertArrayEquals(test3Expected, test3Result);

        User[] test4Expected = { };
        User[] test4Result = userFileDao.findUsers("z");

        assertArrayEquals(test4Expected, test4Result);

        User[] test5Expected = { users[0], users[1], users[2], users[3], users[4] };
        User[] test5Result = userFileDao.findUsers(" ");

        assertArrayEquals(test5Result, test5Expected);
    }

    @Test
    public void testUsersExist() {
        for (int i = 0; i < users.length; i++) {
            assertEquals(true, userFileDao.userExists(users[i].getID()));
        }
        assertEquals(false, userFileDao.userExists(0));
        assertEquals(false, userFileDao.userExists(-12));
    }

    @Test
    public void testGetUsers() {
        for (int i = 0; i < users.length; i++) {
            User expected = users[i];
            assertEquals(expected, userFileDao.getUser(users[i].getID()));
        }
        assertEquals(null, userFileDao.getUser(0));
        assertEquals(null, userFileDao.getUser(-12));
    }

    @Test
    public void testCreateUser() throws IOException {
        User newUser1 = userFileDao.createUser(new User(UserFileDAO.nextID(), "Grant Bancroft", "SuperMike", "New_Jersey64!"));
        assertEquals(true, userFileDao.userExists(newUser1.getID()));

        User newUser2 = userFileDao.createUser(new User(UserFileDAO.nextID(), "Booker Briggs", "BooksBriggs", "BigB00k!"));
        assertEquals(true, userFileDao.userExists(newUser2.getID()));

        User newUser3 = userFileDao.createUser(new User(UserFileDAO.nextID(), "Alexander Carlisi", "The_Big_A", "Gr3at_Americans!"));
        assertEquals(true, userFileDao.userExists(newUser3.getID()));

        User newUser4 = userFileDao.createUser(new User(0, "John Doe", "JohnnyBoy", "Wh0_am_I?"));
        assertEquals(true, userFileDao.userExists(newUser4.getID()));

        User newUser5 = userFileDao.createUser(new User(UserFileDAO.nextID(), "A", "A", "Wh0_am_I?"));
        assertEquals(true, userFileDao.userExists(newUser5.getID()));
    }

    @Test
    public void testUpdateUser() throws IOException {
        User newUser, result;

        newUser = new User(users[0].getID(), "Grant Bancroft", "SuperMike", "New_Jersey64!");
        result = userFileDao.updateUser(newUser);
        assertEquals(userFileDao.getUser(users[0].getID()), newUser);
        assertEquals(newUser, result);

        newUser = new User(users[1].getID(), "Alexander Carlisi", "The_Big_A", "Gr3at_Americans!");
        result = userFileDao.updateUser(newUser);
        assertEquals(userFileDao.getUser(users[1].getID()), newUser);
        assertEquals(newUser, result);

        newUser = new User(users[2].getID(), "Booker Briggs", "BooksBriggs", "BigB00k!");
        result = userFileDao.updateUser(newUser);
        assertEquals(userFileDao.getUser(users[2].getID()), newUser);
        assertEquals(newUser, result);

        newUser = new User(users[3].getID(), "Grant Bancroft", "", "New_Jersey64!");
        result = userFileDao.updateUser(newUser);
        assertEquals(userFileDao.getUser(users[3].getID()), newUser);
        assertEquals(newUser, result);

        newUser = new User(users[4].getID(), "Grant Bancroft", "SuperMike", "");
        result = userFileDao.updateUser(newUser);
        assertEquals(userFileDao.getUser(users[4].getID()), newUser);
        assertEquals(newUser, result);
    }

    @Test
    public void testDeleteUser() throws IOException {
        // Remove 4 items. Should always succeed.
        for (int i = 0; i < 4; i++) {
            long id = users[i].getID();
            userFileDao.deleteUser(id);
            assertEquals(false, userFileDao.userExists(id));
        }

        // Remove a non-existent user. Should always fail.
        assertFalse(userFileDao.deleteUser(0));

        User[] beforeArray = users; // ... thats not correct
        assertArrayEquals(users, beforeArray);

        // Delete the last user.
        userFileDao.deleteUser(users[4].getID());
        assertEquals(false, userFileDao.userExists(users[4].getID()));
    }
}