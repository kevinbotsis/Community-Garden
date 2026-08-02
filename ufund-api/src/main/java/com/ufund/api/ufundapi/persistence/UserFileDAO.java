package com.ufund.api.ufundapi.persistence;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;
import java.util.logging.Logger;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.ufundapi.model.User;

/**
 * Implements the functionality for JSON file-based peristance for Users
 * 
 * {@literal @}Component Spring annotation instantiates a single instance of this
 * class and injects the instance into other classes as needed
 * 
 * @author Orion M
 */
@Component
public class UserFileDAO implements UserDAO {
    private static final Logger DAO_LOG = Logger.getLogger(UserFileDAO.class.getName());
    Map<Long,User> users;   // Provides a local cache of the user objects
                                // so that we don't user to read from the file
                                // each time
    private ObjectMapper objectMapper;  // Provides conversion between User
                                        // objects and JSON text format written
                                        // to the file
    private final String filename;    // Filename to read from and write to

    public static final long USER_NODE_ID = 2;
    private static final Snowflake IdGenerator = new Snowflake(USER_NODE_ID);

    /**
     * Creates a User File Data Access Object
     * 
     * @param filename Filename to read from and write to
     * @param objectMapper Provides JSON Object to/from Java Object serialization and deserialization
     * 
     * @throws IOException when file cannot be accessed or read from
     */
    public UserFileDAO(@Value("${users.file}") String filename, ObjectMapper objectMapper) throws IOException {
        this.filename = filename;
        this.objectMapper = objectMapper;
        
        load();  // load the users from the file
    }

    /**
     * Generates the next id for a new {@linkplain User user}
     * 
     * @return The next id
     */
    public synchronized static long nextID() {
        return IdGenerator.nextId();
    }

    /**
     * Generates an array of {@linkplain User users} from the tree map
     * 
     * @return  The array of {@link User users}, may be empty
     */
    private User[] getUsersArray() {
        return getUsersArray(null);
    }

    /**
     * Generates an array of {@linkplain User users} from the tree map for any
     * {@linkplain User users} that contains the text specified by containsText
     * <br>
     * If containsText is null, the array contains all of the {@linkplain User users}
     * in the tree map
     * 
     * @return  The array of {@link User users}, may be empty
     */
    private User[] getUsersArray(String containsText) { // if containsText == null, no filter
        DAO_LOG.info(String.format("getUsersArray(%s) START", containsText));
        
        ArrayList<User> userArrayList = new ArrayList<>();

        for (User user : users.values()) {
            if (containsText == null || user.getName().toLowerCase().contains(containsText.toLowerCase())) {
                userArrayList.add(user);
            }
        }

        User[] userArray = new User[userArrayList.size()];
        userArrayList.toArray(userArray);
        DAO_LOG.info(String.format("getUsersArray(%s) END", containsText));
        return userArray;
    }

    /**
     * Saves the {@linkplain User users} from the map into the file as an array of JSON objects
     * 
     * @return true if the {@link User users} were written successfully
     * 
     * @throws IOException when file cannot be accessed or written to
     */
    private boolean save() throws IOException {
        DAO_LOG.warning(String.format("Writing to Users database START"));
        User[] userArray = getUsersArray();

        // Serializes the Java Objects to JSON objects into the file
        // writeValue will thrown an IOException if there is an issue
        // with the file or reading from the file
        objectMapper.writeValue(new File(filename), userArray);
        DAO_LOG.info(String.format("Writing to Users database END"));
        return true;
    }

    /**
     * Loads {@linkplain User users} from the JSON file into the map
     * <br>
     * 
     * @return true if the file was read successfully
     * 
     * @throws IOException when file cannot be accessed or read from
     */
    private boolean load() throws IOException {
        DAO_LOG.info(String.format("Loading Users from file START"));
        this.users = new TreeMap<>();

        // Deserializes the JSON objects from the file into an array of users
        // readValue will throw an IOException if there's an issue with the file
        // or reading from the file
        User[] userArray = objectMapper.readValue(new File(filename), User[].class);
        
        for (User user : userArray) {
            this.users.put(user.getID(),user);
        }

        DAO_LOG.info(String.format("Loading Users from file END"));

        return true;
    }

    /**
    ** {@inheritDoc}
     */
    @Override
    public User[] getUsers() {
        synchronized(this.users) {
            return getUsersArray();
        }
    }

    /**
    ** {@inheritDoc}
     */
    @Override
    public User[] findUsers(String containsText) {
        synchronized(this.users) {
            return getUsersArray(containsText);
        }
    }

    /**
    ** {@inheritDoc}
     */
    @Override
    public boolean userExists(long id) {
        synchronized(this.users) {
            return this.users.containsKey(id) || getUser(id) != null;
        }
    }

    /**
    ** {@inheritDoc}
     */
    @Override
    public User getUser(long id) {
        synchronized(this.users) {
            if (this.users.containsKey(id))
                return this.users.get(id);
            else
                return null;
        }
    }

    /**
    ** {@inheritDoc}
     */
    @Override
    public User createUser(User user) throws IOException {
        synchronized(this.users) {
            DAO_LOG.info(String.format("Create User START"));
            // We create a new user object because the id field is immutable
            // and we user to assign the next unique id
            User newUser = new User(nextID(), user);
            this.users.put(newUser.getID(), newUser);
            save(); // may throw an IOException

            DAO_LOG.info(String.format("Create User END"));
            return newUser;
        }
    }

    /**
    ** {@inheritDoc}
     */
    @Override
    public User updateUser(User user) throws IOException {
        synchronized(this.users) {
            DAO_LOG.info(String.format("Update User START"));
            if (!this.users.containsKey(user.getID()))
                return null;  // user does not exist

            this.users.put(user.getID(), user);
            save(); // may throw an IOException

            DAO_LOG.info(String.format("Update User END"));
            return user;
        }
    }

    /**
    ** {@inheritDoc}
     */
    @Override
    public boolean deleteUser(long id) throws IOException {
        synchronized(this.users) {
            DAO_LOG.info(String.format("Delete User START"));
            if (this.users.containsKey(id)) {
                this.users.remove(id);
                DAO_LOG.info(String.format("Delete User END"));
                return save();
            }
            else
            {
                DAO_LOG.info(String.format("Delete User END (No deletion performed)"));
                return false;
            }
        }
    }
}
