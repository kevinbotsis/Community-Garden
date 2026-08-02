package com.ufund.api.ufundapi.service;

import java.io.IOException;
import java.util.ArrayList;

import org.springframework.stereotype.Component;

import com.ufund.api.ufundapi.model.User;
import com.ufund.api.ufundapi.model.User.ValidationStatus;
import com.ufund.api.ufundapi.persistence.UserDAO;

/**
 * Allows the UserController to access the UserDAO and converts all functions to 
 * an easier to manage format.
 * 
 * {@literal @}Component Spring annotation instantiates a single instance of this
 * class and injects the instance into other classes as needed
 * 
 * @author Kevin B, Kyle G
 */
@Component
public class UserService {
    // DAO used to handle all persistence operations related to User objects
    private final UserDAO userDAO;

    // Constructor injection of the UserDAO dependency managed by Spring
    public UserService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    // Retrieves all users from the DAO layer
    public User[] getUsers() throws IOException {
        return userDAO.getUsers();
    }
    
    // Attempts to find users that match the provided text
    public User[] findUsers(String containsText) throws IOException {
        return userDAO.findUsers(containsText);
    }

    // Checks if a user exists in the system based on their ID
    public boolean userExists(User user) throws IOException {
        long id = user.getID(); // Extract the user's ID
        return userDAO.userExists(id); // Delegate existence check to DAO
    }

    // Retrieves a single user by their unique ID from the DAO
    public User getUser(long id) throws IOException {
        return userDAO.getUser(id);
    }

    // Takes in a new user, validates it, and stores it using the DAO
    public User createUser(User user) throws IOException{
        // Validate the user before persisting (checks username, password rules, etc.)
        validateUser(user);

        // Save the user through the DAO and return the created user
        User newUser = userDAO.createUser(user);
        return newUser;
    }

    // Updates an existing user's information in the persistence layer
    public User updateUser(User user) throws IOException {
        // Delegate update logic directly to the DAO
        User newUser = userDAO.updateUser(user);
        return newUser;
    }

    // Deletes a user from the system using their ID
    public boolean deleteUser(User user) throws IOException {
        long id = user.getID(); // Get the ID of the user to delete
        return userDAO.deleteUser(id); // Delegate deletion to DAO
    }

    // Deletes a user from the system using their ID
    public boolean deleteUser(long id) throws IOException {
        return userDAO.deleteUser(id); // Deletes user based on ID
    }

    /**
     * Determines if the given user is valid, and returns a descriptive
     * error string if it is not.
     * @param user The user to validate.
     * @return Null if the user is valid, otherwise it returns a fully formatted
     * string with the correct error reason. This string is expected to be raised
     * to the request handler and returned as an error response.
     * @throws IOException If there is an underlying issue with the database, or if
     * an invalid state is returned by user.validateUser(). The latter should never
     * happen.
     */
    public String[] validateUser(User user) throws IOException {
        ArrayList<String> messages = new ArrayList<>();

        // Retrieve users with matching name to help check for duplicates
        User[] userArray = userDAO.findUsers(user.getName());

        // Iterate through existing users to check for username conflicts
        for (User otherUser : userArray) {
            // First, ensure that another user does not share this id.
            if (otherUser.getID() == user.getID()) continue; // Referencing itself, skip.
            
            // If another user has the same username and this user is not an admin,
            // it is considered a duplicate username error
            // If the username is case-insensitively equal to an existing username, it is also considered a duplicate
            if (otherUser.getUsername().equalsIgnoreCase(user.getUsername())) {
                // The new user will have the same username as an existing user.
                messages.add(User.ValidationStatus.INVALID_USERNAME_TAKEN.getMessage());
                break; // Don't print this error more than once (though it shouldn't happen regardless).
            }
        }

        // Looks good. Now let's run the user's internal validation method.
        // For each error we get, return its error message.
        for (ValidationStatus status : User.validateUser(user, false)) {
            messages.add(status.getMessage());
        }

        // Convert our messages to an array and return.
        String[] result = new String[messages.size()];
        messages.toArray(result);
        return result;
    }
}