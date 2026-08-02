package com.ufund.api.ufundapi.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufund.api.ufundapi.model.User;
import com.ufund.api.ufundapi.service.UserService;
import com.ufund.api.ufundapi.service.AuthService;

import java.io.IOException;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Handles the REST API requests for the User resource
 * <p>
 * {@literal @}RestController Spring annotation identifies this class as a REST API
 * method handler to the Spring framework
 * 
 * @author Levi H.
 */
@RestController
@RequestMapping("users")
public class UserController {
    private static final Logger LOG = Logger.getLogger(UserController.class.getName());

    private UserService userService;
    private AuthService authService;

    public UserController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    /**
     * Retrieves a specific user based on its id
     * @param id The unique id associated with a user
     * @return A Response Entity containing the specific user and an OK status
     * or a NOT_FOUND status if the user does not exist
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getUser(@PathVariable long id, @RequestHeader("Session-Key") String sessionKey){
        LOG.info("GET /users/" + id);

        try{
            if(sessionKey == null){
                return new ResponseEntity<String>("User is unauthorized", HttpStatus.UNAUTHORIZED);
            }
            Long userId = authService.isAuthenticated(sessionKey);
            if(userId == null){
                return new ResponseEntity<String>("User is unauthorized", HttpStatus.UNAUTHORIZED);
            }
            User user = userService.getUser(id);

            if(user != null) return new ResponseEntity<User>(user, HttpStatus.OK);
            else return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch(IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Retrieves all users
     * @return A Response Entity containing an array of all users and an OK status
     * or a NOT_FOUND status if there are no users
     */
    @GetMapping("")
    public ResponseEntity<?> getUser(@RequestHeader("Session-Key") String sessionKey){
        LOG.info("GET /users");

        try{
            if(sessionKey == null){
                return new ResponseEntity<String>("User is unauthorized", HttpStatus.UNAUTHORIZED);
            }
            Long userId = authService.isAuthenticated(sessionKey);
            if(userId == null){
                return new ResponseEntity<String>("User is unauthorized", HttpStatus.UNAUTHORIZED);
            }
            User[] userArray = userService.getUsers();
            if(userArray.length != 0) return new ResponseEntity<User[]>(userArray, HttpStatus.OK);
            else return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch(IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Searches for users with a name containing a specific String
     * @param name The specific String that is within the name of a user
     * @param sessionKey The session key of the user searching for other users
     * @return A Response Entity containing an array of all users containing name and an OK status
     */
    @GetMapping("/")
    public ResponseEntity<?> searchUsers(@RequestParam String name, @RequestHeader("Session-Key") String sessionKey) {
        LOG.info("GET /users/?name="+name);

        try{
            if(sessionKey == null){
                return new ResponseEntity<String>("User is unauthorized", HttpStatus.UNAUTHORIZED);
            }
            Long userId = authService.isAuthenticated(sessionKey);
            if(userId == null){
                return new ResponseEntity<String>("User is unauthorized", HttpStatus.UNAUTHORIZED);
            }
            if (name == null || name.trim().isEmpty()) return new ResponseEntity<>("Please specify a query.", HttpStatus.EXPECTATION_FAILED);

            User[] userArray = userService.findUsers(name);

            return new ResponseEntity<User[]>(userArray, HttpStatus.OK);
        }  catch(IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Creates a new user
     * @param user User to be created
     * @return A Response Entity containing the new user and an OK status
     * or an error if the new user is not valid
     */
    @PostMapping("")
    public ResponseEntity<?> createUser(@RequestBody User user) {
        LOG.info("POST /users " + user);

        try {
            String[] error = userService.validateUser(user);
            if (error.length > 0) return new ResponseEntity<String[]>(error, HttpStatus.PRECONDITION_FAILED);

            User newUser = userService.createUser(user);
            return new ResponseEntity<User>(newUser, HttpStatus.CREATED);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Updates a user
     * @param user The updated user
     * @return A Response Entity containing the updated user and an OK status
     * or a NOT_FOUND status if the user does not exist
     * or an error if the updated user is not valid
     */
    @PutMapping("")
    public ResponseEntity<?> updateUser(@RequestBody User user, @RequestHeader("Session-Key") String sessionKey) {
        LOG.info("PUT /needs " + user);

        try {
            if (sessionKey == null) return notAuthenticatedResponse();

            Long userId = authService.isAuthenticated(sessionKey);
            if (userId == null) return notAuthenticatedResponse();

            long id = user.getID();
            if(userId == id){
                if (userService.userExists(user)) {
                    User existingUser = userService.getUser(id);
                    if (existingUser != null && "ADMIN".equals(existingUser.getUsername()) && !user.getUsername().equals("ADMIN")) {
                        return new ResponseEntity<String>("Admin username cannot be changed.", HttpStatus.FORBIDDEN);
                    }
                    if (user.getPassword() == null || user.getPassword().isEmpty()) {
                        user.setPassword(existingUser.getPassword());
                    }
                    String[] errors = userService.validateUser(user);
                    if(errors.length > 0) return new ResponseEntity<String[]>(errors, HttpStatus.PRECONDITION_FAILED);

                    User updatedUser = userService.updateUser(user);
                    return new ResponseEntity<User>(updatedUser, HttpStatus.OK);
                } else {
                    return new ResponseEntity<>(HttpStatus.NOT_FOUND);
                }
            }
            else return new ResponseEntity<String>("A user cannot edit another user.", HttpStatus.FORBIDDEN);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Deletes a user
     * @param id id of the user to be deleted
     * @param sessionKey The session key of the user performing the action
     * @return A Response Entity containing an OK status
     * or a NOT_FOUND status if the user does not exist
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable long id, @RequestHeader("Session-Key") String sessionKey) {
        LOG.info("DELETE /users/" + id);

        try {
            if (sessionKey == null) return notAuthenticatedResponse();

            Long userId = authService.isAuthenticated(sessionKey);
            if (userId == null) return notAuthenticatedResponse();

            if (userId == id) {
                boolean deleted = userService.deleteUser(id);
                if (deleted) return new ResponseEntity<>(HttpStatus.OK);
                else return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            } else return new ResponseEntity<String>("A user cannot delete another user.", HttpStatus.FORBIDDEN);
        } catch(IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Authenticates a user
     * @param credentials Authentication credentials of a user
     * @return If the credentials are accepted, a session key and OK are returned. <br>
     *         If any part of the credentials is incorrect, an error message and Precondition Failed are returned. <br>
     *         If the user requires a TOTP code to authenticate and one is not supplied, an error message and Expectation Failed are returned. <br>
     */
    @PostMapping("/authenicate")
    public ResponseEntity<?> authenticateUser(@RequestBody Credentials credentials){
        LOG.info("/users/authenticate" + credentials);

        try {
            String username = credentials.getUsername();
            String password = credentials.getPassword();
            Optional<Integer> totpCode = credentials.getTotpCode();

            if (authService.requiresTotp(username, password)) {
                // Make sure we have a totp code. Otherwise return a very specific error code
                // to indicate we need TOTP.
                if (totpCode.isEmpty()) return new ResponseEntity<String>("A TOTP code is required. Please try again.", HttpStatus.EXPECTATION_FAILED);
            }

            String sessionKey = authService.authenticate(username, password, totpCode);
            if (sessionKey == null) {
                return new ResponseEntity<String>("Username or password is incorrect, please try again.", HttpStatus.PRECONDITION_FAILED);
            } else {
                return new ResponseEntity<>(sessionKey, HttpStatus.OK);
            }
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Checks with the AuthService if a session key is still valid.
     * Meant to be used by the frontend to determine if a re-login is necessary.
     * @param key The session key to validate.
     * @return 200 OK and the user's data if the key is valid, otherwise 406 Not Acceptable
     */
    @GetMapping("/validate-key")
    public ResponseEntity<?> validateSessionKey(@RequestParam String key) {
        LOG.info("/users/validate-key?key=" + key);

        try {
            Long userId = authService.isAuthenticated(key);
            if (userId == null) {
                // This key is invalid or expired.
                return new ResponseEntity<>(HttpStatus.NOT_ACCEPTABLE);
            }
            else {
                // This key belongs to a user. Seems good.
                User userData = userService.getUser(userId);
                return new ResponseEntity<>(userData, HttpStatus.OK);
            }
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Logs user out by invalidating session key
     * @param sessionKey Session key to be invalidated
     * @return A Response Entity containing a user logged out message and OK status
     * or a Response Entity containing an already invalid key message and a Precondition Failed status
     */
    @PostMapping("/logout")
    public ResponseEntity<?> userLogOut(@RequestHeader("Session-Key") String sessionKey)
    {
        LOG.info("/users/logout");

        if (sessionKey == null){
            return new ResponseEntity<String>("Session Key does not exist", HttpStatus.NOT_FOUND);
        }
        else{
            Boolean loggedOut = authService.invalidate(sessionKey);
            if(loggedOut == true) return new ResponseEntity<String>("The user has been logged out.", HttpStatus.OK);
            else return new ResponseEntity<String>("Session Key is already invalid.", HttpStatus.PRECONDITION_FAILED);
        }
    }

    //#region Two-Factor Authentication
    /**
     * Checks if the user making this request has 2FA active.
     * @param sessionKey The session key for this user.
     * @return OK/true if the user has 2FA enabled, NO_CONTENT/false otherwise.
     */
    @GetMapping("/totp")
    public ResponseEntity<?> hasTotp(@RequestHeader("Session-Key") String sessionKey) {
        LOG.info("GET /users/totp");

        try {
            if (sessionKey == null) return notAuthenticatedResponse();

            Long userId = authService.isAuthenticated(sessionKey);
            if (userId == null) return notAuthenticatedResponse();

            // Something I didn't know until now: if you return NO_CONTENT, then
            // clients will literally ignore your response body, probably
            // because it's a slight efficiency. We can still use that to our
            // advantage though.
            if (authService.userHasTotp(userId, false, true)) return new ResponseEntity<String>("true", HttpStatus.OK);
            else return new ResponseEntity<String>("false", HttpStatus.NO_CONTENT);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Generates a TOTP secret key for the user who executes this request.
     * @param sessionKey The session key for this user.
     * @return A 20-byte TOTP secret key encoded in base32 (so a 32-length string) if the request is valid,
     *         otherwise an error response.
     */
    @PostMapping("/totp/start")
    public ResponseEntity<?> startTotp(@RequestHeader("Session-Key") String sessionKey) {
        LOG.info("POST /users/totp/start");

        try {
            if (sessionKey == null) return notAuthenticatedResponse();

            Long userId = authService.isAuthenticated(sessionKey);
            if (userId == null) return notAuthenticatedResponse();
            
            if (authService.userHasTotp(userId, false, true)) return new ResponseEntity<>("TOTP has already been enabled for this user.", HttpStatus.EXPECTATION_FAILED);
            else if (authService.userHasTotp(userId, true, false)) {
                // Another TOTP setup has been initiated, which probably means
                // this user never finished a previous attempt. Delete the
                // current test key and start a new one.

                // Technically, this is a problematic race condition if two clients
                // attempt to create 2FA for the same user at the same time. But this
                // is a circumstance that would *only* occur in a malicious circumstance,
                // so I think it's fine.
                authService.cancelTotpSetup(userId);
            }

            User user = userService.getUser(userId);
            String key = authService.startTotpSetup(userId);

            // Send the client the new key.
            return new ResponseEntity<String>(key, HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Completes an existing TOTP setup. The incoming code must match the expected code.
     * @param sessionKey The session key for this user.
     * @param code The code generated by the client's authenticator app.
     * @return OK if the code matched and the user's TOTP secret has been
     *         applied, EXPECTATION_FAILED if the code was not correct, and
     *         BAD_REQUEST if no TOTP setup is active.
     */
    @PostMapping("/totp/finish")
    public ResponseEntity<?> finishTotp(@RequestHeader("Session-Key") String sessionKey, @RequestParam int code) {
        LOG.info("POST /users/totp/finish?code=" + code);

        try {
            if (sessionKey == null) return notAuthenticatedResponse();

            Long userId = authService.isAuthenticated(sessionKey);
            if (userId == null) return notAuthenticatedResponse();

            // If the user does not have an active setup, return BAD_REQUEST
            if (!authService.userHasTotp(userId, true, false)) return new ResponseEntity<String[]>(new String[] { "Not currently setting up 2FA." }, HttpStatus.BAD_REQUEST);

            // Complete the setup.
            if (authService.finishTotpSetup(userId, code)) return new ResponseEntity<>(HttpStatus.OK);
            else return new ResponseEntity<String[]>(new String[] { "The code provided is not correct." }, HttpStatus.EXPECTATION_FAILED);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Cancels an existing TOTP setup.
     * @param sessionKey The session key for this user.
     * @return OK if we were currently setting up, NOT_FOUND if we were not.
     */
    @PostMapping("/totp/cancel")
    public ResponseEntity<?> cancelTotp(@RequestHeader("Session-Key") String sessionKey) {
        LOG.info("POST /users/totp/cancel");

        if (sessionKey == null) return notAuthenticatedResponse();

        Long userId = authService.isAuthenticated(sessionKey);
        if (userId == null) return notAuthenticatedResponse();

        // Cancel the setup and return OK.
        if (authService.cancelTotpSetup(userId)) return new ResponseEntity<>(HttpStatus.OK);
        else return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    /**
     * Deletes a permanent TOTP key, disabling 2FA with it.
     * @param sessionKey The session key for this user.
     * @return OK if the key got deleted successfully, or NOT_FOUND if the user
     *         did not already have a key set up.
     */
    @DeleteMapping("/totp")
    public ResponseEntity<?> removeTotp(@RequestHeader("Session-Key") String sessionKey) {
        LOG.info("DELETE /users/totp");

        try {
            if (sessionKey == null) return notAuthenticatedResponse();

            Long userId = authService.isAuthenticated(sessionKey);
            if (userId == null) return notAuthenticatedResponse();
            
            // If the user doesn't have a key set up, return NOT_FOUND.
            if (!authService.userHasTotp(userId, false, true)) return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            
            // Remove the key and return OK.
            if (authService.removeTotp(userId)) return new ResponseEntity<>(HttpStatus.OK);
            else return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR); // Should never happen.
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    //#endregion

    // Helper methods.
    private ResponseEntity<String> notAuthenticatedResponse() {
        return new ResponseEntity<>(
            "You must be logged in to execute this request.",
            HttpStatus.UNAUTHORIZED
        );
    }

    /**
     * Credentials class for the login credentials of a user
     */
    public static class Credentials{
        @JsonProperty("username") private String username;
        @JsonProperty("password") private String password;
        @JsonProperty("totpCode") private Optional<Integer> totpCode;

        public String getUsername() { return username; }
        public String getPassword() { return password; }
        public Optional<Integer> getTotpCode() { return totpCode; }

        // For unit testing purposes only. This class is, by all accounts, read-only.
        public void setUsername(String username) { this.username = username; }
        public void setPassword(String password) { this.password = password; }
        public void setTotpCode(Optional<Integer> totpCode) { this.totpCode = totpCode; }
    }
}
