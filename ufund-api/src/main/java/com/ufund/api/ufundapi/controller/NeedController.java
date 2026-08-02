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

import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.Priority;
import com.ufund.api.ufundapi.service.AuthService;
import com.ufund.api.ufundapi.service.NeedService;
import com.ufund.api.ufundapi.service.NeedTextService;

import java.io.IOException;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;


/**
 * Handles the REST API requests for the Need resource
 * <p>
 * {@literal @}RestController Spring annotation identifies this class as a REST API
 * method handler to the Spring framework
 * 
 * @author Levi H., Kyle G, Kevin B
 */

@RestController
@RequestMapping("needs")
public class NeedController {
    private static final Logger LOG = Logger.getLogger(NeedController.class.getName());
    
    private final AuthService authService;
    private final NeedService needService;
    private final NeedTextService needTextService;

    public NeedController(
        AuthService authService,
        NeedService needService,
        NeedTextService needTextService
    ) {
        this.authService = authService;
        this.needService = needService;
        this.needTextService = needTextService;
    }

    /**
     * Retrieves a specific need based on its id
     * @param id The unique id associated with a need
     * @return A Response Entity containing the specific need and an OK status 
     * or a NOT_FOUND status if the need does not exist
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getNeed(@PathVariable long id,
        @RequestHeader String sessionKey
    ) {
        LOG.info("GET /needs/" + id);

        try {
            // Make sure we're authenticated.
            if (sessionKey == null) return notAuthenticatedResponse();

            Long userId = authService.isAuthenticated(sessionKey);
            if (userId == null) return notAuthenticatedResponse();

            // We don't need to check for admin, this is not a protected request.

            // Try to get need from ID.
            Need need = needService.getNeed(id);

            // If the need is null, return 404,
            // otherwise return the need.
            if (need != null) return new ResponseEntity<Need>(need,HttpStatus.OK);
            else return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (IOException e) {

            // Some random DAO error, return a server error.
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

     /**
      * Retrieves all needs in cupboard
      * @return A Response Entity containing an array of all needs and an OK status 
      * or a NOT_FOUND status if the cupboard is empty
      */
    @GetMapping("")
    public ResponseEntity<?> getNeeds(@RequestParam Optional<String> name, @RequestParam Optional<Priority> priority,
        @RequestHeader String sessionKey
    ) {
        LOG.info("GET /needs?name=" + name);

        // Get a list of all currently available needs.
        try {
            // Make sure we're authenticated.
            if (sessionKey == null) return notAuthenticatedResponse();

            Long userId = authService.isAuthenticated(sessionKey);
            if (userId == null) return notAuthenticatedResponse();

            // We don't need to check for admin, this is not a protected request.

            // The Mr. Phil N. Thropist™ Fix. If a query is empty,
            // do not complete a search.
            if (name.isPresent() && name.get().trim().isEmpty()) return new ResponseEntity<>("Please specify a query.", HttpStatus.EXPECTATION_FAILED);

            Need[] needArray = needService.findNeeds(name, priority);
            return new ResponseEntity<Need[]>(needArray, HttpStatus.OK);
        } catch (IOException e) {

            // Some random DAO error, return a server error.
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Creates a new need in the cupboard
     * @param need Need to be created
     * @return A Response Entity containing the new need and an OK status 
      * or an error is the new need is not valid
     */
    @PostMapping("")
    public ResponseEntity<?> createNeed(@RequestBody Need need,
        @RequestHeader("Session-Key") String sessionKey
    ) {
        LOG.info("POST /needs " + need);
        
        // Create a need with the given data.
        try {
            // Make sure we're authenticated.
            if (sessionKey == null) return notAuthenticatedResponse();

            Long userId = authService.isAuthenticated(sessionKey);
            if (userId == null) return notAuthenticatedResponse();

            // Make sure we have the correct perms.
            if (!authService.isAdmin(userId)) return notAdminResponse();

            // Ensure the need is a valid one.
            String[] errors = needService.validateNeed(need);
            if (errors.length > 0) return new ResponseEntity<String[]>(errors, HttpStatus.PRECONDITION_FAILED); // Found an error.

            if(need.getDescription() == null || need.getDescription().isEmpty()){
                need.setDescription(needTextService.generateDescription(need.getName(), need.getCategory()));
            }

            if(need.getCost() == 0){
                need.setCost(needTextService.generateCost(need.getName()));
            }

            // We do not need to ensure the ID is unique, because
            // createNeed() always ensures the result has a unique ID.
            Need newNeed = needService.createNeed(need);
            return new ResponseEntity<Need>(newNeed, HttpStatus.CREATED);
        } catch (IOException e) {
            
            // Some random DAO error, return a server error.
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Updates a need in the cupboard
     * @param need The updated need
     * @return A Response Entity containing the updated need and an OK status 
      * or a NOT_FOUND status if the need does not exist
      * or an error if the updated need is not valid
     */
    @PutMapping("")
    public ResponseEntity<?> updateNeed(@RequestBody Need need,
        @RequestHeader("Session-Key") String sessionKey
    ) {
        LOG.info("PUT /needs " + need);

        try {
            // Make sure we're authenticated.
            if (sessionKey == null) return notAuthenticatedResponse();

            Long userId = authService.isAuthenticated(sessionKey);
            if (userId == null) return notAuthenticatedResponse();

            // Make sure we have the correct perms.
            if (!authService.isAdmin(userId)) return notAdminResponse();

            // Try and update the need with its given ID to a new set of data.
            // If the ID does not exist, we have to return an error.
            if (needService.needExists(need.getID())) {
                // Ensure the need is a valid one.
                String[] errors = needService.validateNeed(need);
                if (errors.length > 0) return new ResponseEntity<String[]>(errors, HttpStatus.PRECONDITION_FAILED); // Found an error.

                // Update the need with new data.
                Need updatedNeed = needService.updateNeed(need);
                return new ResponseEntity<Need>(updatedNeed, HttpStatus.OK);
            } else {
                // No need exists, return error.
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);                
            }
        }
        catch (IOException e) {

            // Some random DAO error, return a server error.
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Deletes a need from cupboard
     * @param id id of need to be deleted
     * @return A Response Entity containing an OK status 
      * or a NOT_FOUND status if the need does not exist
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteNeed(@PathVariable long id,
        @RequestHeader("Session-Key") String sessionKey
    ) {
        LOG.info("DELETE /needs/" + id);

        try {
            // Make sure we're authenticated.
            if (sessionKey == null) return notAuthenticatedResponse();

            Long userId = authService.isAuthenticated(sessionKey);
            if (userId == null) return notAuthenticatedResponse();

            // Make sure we have the correct perms.
            if (!authService.isAdmin(userId)) return notAdminResponse();


            // Delete the need with a given ID.
            // If the ID doesn't exist, return an error.
            boolean deleted = needService.deleteNeed(id);
            if (deleted) return new ResponseEntity<>(HttpStatus.OK); // Exists, deleted.
            else return new ResponseEntity<>(HttpStatus.NOT_FOUND);  // Didn't exist.
        }
        catch (IOException e) {
            
            // Some random DAO error, return a server error.
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    



    @GetMapping("/deleted")
    public ResponseEntity<?> getDeletedNeeds(
        @RequestHeader(value = "Session-Key", required = false) String sessionKey
    ) {
        LOG.info("GET /needs/deleted");

        try {
            if (sessionKey == null) return notAuthenticatedResponse();
            Long userId = authService.isAuthenticated(sessionKey);
            if (userId == null) return notAuthenticatedResponse();
            if (!authService.isAdmin(userId)) return notAdminResponse();

            Need[] needArray = needService.getDeletedNeeds();
            if (needArray.length != 0) return new ResponseEntity<Need[]>(needArray, HttpStatus.OK);
            else return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/{id}/restore")
    public ResponseEntity<?> restoreNeed(
        @PathVariable long id,
        @RequestHeader("Session-Key") String sessionKey
    ) {
        LOG.info("POST /needs/" + id + "/restore");

        try {
            if (sessionKey == null) return notAuthenticatedResponse();
            Long userId = authService.isAuthenticated(sessionKey);
            if (userId == null) return notAuthenticatedResponse();
            if (!authService.isAdmin(userId)) return notAdminResponse();

            boolean restored = needService.restoreNeed(id);
            if (restored) return new ResponseEntity<>(HttpStatus.OK);
            else return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/{id}/hard")
    public ResponseEntity<?> hardDeleteNeed(
        @PathVariable long id,
        @RequestHeader("Session-Key") String sessionKey
    ) {
        LOG.info("DELETE /needs/" + id + "/hard");

        try {
            if (sessionKey == null) return notAuthenticatedResponse();
            Long userId = authService.isAuthenticated(sessionKey);
            if (userId == null) return notAuthenticatedResponse();
            if (!authService.isAdmin(userId)) return notAdminResponse();

            boolean deleted = needService.hardDeleteNeed(id);
            if (deleted) return new ResponseEntity<>(HttpStatus.OK);
            else return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/generate-description")
    public ResponseEntity<String> generateDescription(@RequestParam String name, @RequestParam String category){
        String description = needTextService.generateDescription(name, category);
        return new ResponseEntity<String>(description, HttpStatus.OK);
    }

    @GetMapping("/generate-cost")
    public ResponseEntity<Integer> generateCost(@RequestParam String name){
        int cost = needTextService.generateCost(name);
        return new ResponseEntity<Integer>(cost, HttpStatus.OK);
    }

    // Helper methods.
    private ResponseEntity<String> notAuthenticatedResponse() {
        return new ResponseEntity<>(
            "You must be logged in to execute this request.",
            HttpStatus.UNAUTHORIZED
        );
    }
    private ResponseEntity<String> notAdminResponse() {
        return new ResponseEntity<>(
            "You do not have permission to execute this request.",
            HttpStatus.FORBIDDEN
        );
    }
}
