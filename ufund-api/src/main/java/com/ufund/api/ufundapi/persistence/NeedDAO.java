package com.ufund.api.ufundapi.persistence;

import java.io.IOException;
import java.util.Optional;

import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.Priority;

/**
 * Defines the interface for Need object persistence
 * 
 * @author Orion M
 */
public interface NeedDAO {
    /**
     * Retrieves all {@linkplain Need needs}
     * 
     * @return An array of {@link Need need} objects, may be empty
     * 
     * @throws IOException if an issue with underlying storage
     */
    Need[] getNeeds() throws IOException;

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
    Need[] findNeeds(Optional<String> nameContains, Optional<Priority> priorityIs) throws IOException;

    /**
     * Checks if a given {@linkplain Need need} with the given id exists
     * 
     * @param id The id of the {@link Need need} to check
     * 
     * @return status of object exists with the matching id
     * <br>
     * false if no {@link Need need} with a matching id is found
     * 
     * @throws IOException if an issue with underlying storage
     */
    boolean needExists(long id) throws IOException;

    /**
     * Retrieves a {@linkplain Need need} with the given id
     * 
     * @param id The id of the {@link Need need} to get
     * 
     * @return a {@link Need need} object with the matching id
     * <br>
     * null if no {@link Need need} with a matching id is found
     * 
     * @throws IOException if an issue with underlying storage
     */
    Need getNeed(long id) throws IOException;

    /**
     * Creates and saves a {@linkplain Need need}
     * 
     * @param need {@linkplain Need need} object to be created and saved
     * <br>
     * The id of the need object is ignored and a new uniqe id is assigned
     *
     * @return new {@link Need need} if successful, false otherwise 
     * 
     * @throws IOException if an issue with underlying storage
     */
    Need createNeed(Need need) throws IOException;

    /**
     * Updates and saves a {@linkplain Need need}
     * 
     * @param {@link Need need} object to be updated and saved
     * 
     * @return updated {@link Need need} if successful, null if
     * {@link Need need} could not be found
     * 
     * @throws IOException if underlying storage cannot be accessed
     */
    Need updateNeed(Need need) throws IOException;

    /**
     * Deletes a {@linkplain Need need} with the given id
     * 
     * @param id The id of the {@link Need need}
     * 
     * @return true if the {@link Need need} was deleted
     * <br>
     * false if need with the given id does not exist
     * 
     * @throws IOException if underlying storage cannot be accessed
     */
    boolean deleteNeed(long id) throws IOException;

    /**
     * Retrieves all soft-deleted {@linkplain Need needs}
     * 
     * @return An array of soft-deleted {@link Need need} objects, may be empty
     * 
     * @throws IOException if an issue with underlying storage
     */
    Need[] getDeletedNeeds() throws IOException;

    /**
     * Restores a soft-deleted {@linkplain Need need}
     * 
     * @param id The id of the {@link Need need} to restore
     * 
     * @return true if the {@link Need need} was restored
     * <br>
     * false if need with the given id does not exist or is not deleted
     * 
     * @throws IOException if an issue with underlying storage
     */
    boolean restoreNeed(long id) throws IOException;

    /**
     * Permanently deletes a {@linkplain Need need} with the given id
     * 
     * @param id The id of the {@link Need need}
     * 
     * @return true if the {@link Need need} was permanently deleted
     * <br>
     * false if need with the given id does not exist
     * 
     * @throws IOException if underlying storage cannot be accessed
     */
    boolean hardDeleteNeed(long id) throws IOException;
}
