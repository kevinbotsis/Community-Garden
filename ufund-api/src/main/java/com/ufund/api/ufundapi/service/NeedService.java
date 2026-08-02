package com.ufund.api.ufundapi.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.Need.ValidationStatus;
import com.ufund.api.ufundapi.model.Priority;
import com.ufund.api.ufundapi.persistence.NeedDAO;

/**
 * Allows the NeedController to access the NeedDAO and converts all functions to 
 * an easier to manage format.
 * 
 * {@literal @}Component Spring annotation instantiates a single instance of this
 * class and injects the instance into other classes as needed
 * 
 * @author Kevin B, Kyle G, Levi Haley
 */
@Component
public class NeedService {
    private final NeedDAO needDAO;

    public NeedService(NeedDAO needDAO) {
        this.needDAO = needDAO;
    }

    /**
     * Get a need based on id
     * @param id id of need
     * @return Need associated with that id
     * @throws IOException
     */
    public Need getNeed(long id) throws IOException {
        return needDAO.getNeed(id);
    }

    /**
     * Get the entire cupboard
     * @return Array of needs containing every need in the cupboard
     * @throws IOException
     */
    public Need[] getNeeds() throws IOException {
        return needDAO.getNeeds();
    }

    /**
     * Finds all {@linkplain Need needs} whose values matches all specified
     * filters. If no filters are present, all needs are returned.
     * 
     * @param nameContains A string that must be contained in the Need's name.
     * @param priorityIs A priority that must match the Need's priority.
     * 
     * @return An array of {@link Need needs} that match the given filters.
     * 
     * @throws IOException If an issue with the underlying database occurs.
     */
    public Need[] findNeeds(Optional<String> nameContains, Optional<Priority> priorityIs) throws IOException {
        Need[] needs = needDAO.findNeeds(nameContains, priorityIs);
        Arrays.sort(needs, java.util.Comparator.comparing(Need::getPriority, java.util.Comparator.nullsLast(java.util.Comparator.reverseOrder())));
        return needs;
    }

    /**
     * Creates a need in the cupboard
     * @param need The need to be created and added into cupboard
     * @return Created need
     * @throws IOException
     */
    public Need createNeed(Need need) throws IOException {
        return needDAO.createNeed(need);
    }

    /**
     * Updates a need in the cupboard
     * @param need Updated need
     * @return The new, updated need
     * @throws IOException
     */
    public Need updateNeed(Need need) throws IOException {
        Need newNeed = needDAO.updateNeed(need);
        return newNeed;
    }

    /**
     * Finds soft-deleted needs
     * @return Array of all soft-deleted needs
     * @throws IOException
     */
    public Need[] getDeletedNeeds() throws IOException{
        return needDAO.getDeletedNeeds();
    }

    /**
     * Restores a soft-deleted need
     * @param id id of need
     * @return if need was restored
     * @throws IOException
     */
    public boolean restoreNeed(Long id) throws IOException{
        return needDAO.restoreNeed(id);
    }

    /**
     * Deletes a need from the cupboard
     * @param id id of need to be deleted
     * @return if need was deleted
     * @throws IOException
     */
    public boolean deleteNeed(Long id) throws IOException{
        Boolean deleted = needDAO.deleteNeed(id);
        return deleted;
    }

    /**
     * Hard-deletes a need from the cupboard
     * @param id id of need to be deleted permanently
     * @return if need was hard-deleted
     * @throws IOException
     */
    public boolean hardDeleteNeed(Long id) throws IOException{
        return needDAO.hardDeleteNeed(id);
    }

    /**
     * Checks if a need exists
     * @param id id of need to check the existance of
     * @return If the need exists or not
     * @throws IOException
     */
    public boolean needExists(Long id) throws IOException{
        return needDAO.needExists(id);
    }



    /**
     * Determines if the given need is valid, and returns a descriptive
     * error string if it is not.
     * @param need The need to validate.
     * @return Null if the need is valid, otherwise it returns a fully formatted
     * string with the correct error reason. This string is expected to be raised
     * to the request handler and returned as an error response.
     * @throws IOException If there is an underlying issue with the database, or if
     * an invalid state is returned by Need.validateNeed(). The latter should never
     * happen.
     */
    public String[] validateNeed(Need need) throws IOException {
        ArrayList<String> messages = new ArrayList<>();

        // First, ensure that another need does not share this name.
        // The weird conditional is for NeedServiceTest.testValidateNeedNameTooShort(),
        // which forcibly sets the need's name to null.
        Need[] sharedNames = needDAO.findNeeds(need.getName() == null ? Optional.empty() : Optional.of(need.getName()), Optional.empty()); // Should only ever contain 0 or 1 user.
        for (Need other : sharedNames) {
            if (other.getID() == need.getID()) continue; // Referencing itself, skip.
            // Ensure that case does not interfere with duplicate detection
            else if (other.getName().toLowerCase().equals(need.getName().toLowerCase())) {
                // This need has the same name as an existing need.
                // That's an error.
                messages.add("A need with this name already exists.");
                break; // Don't print this error more than once (though it shouldn't happen regardless).
            }
        }

        // Looks good. Now let's run the need's internal validation method.
        // For each error we get, return its error message.
        for (ValidationStatus status : Need.validateNeed(need, false)) {
            messages.add(status.getMessage());
        }

        // Convert our messages to an array and return.
        String[] result = new String[messages.size()];
        messages.toArray(result);
        return result;
    }
}
