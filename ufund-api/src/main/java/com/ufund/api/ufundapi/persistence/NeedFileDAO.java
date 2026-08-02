package com.ufund.api.ufundapi.persistence;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.logging.Logger;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.Priority;

/**
 * Implements the functionality for JSON file-based peristance for Needs
 *
 * {@literal @}Component Spring annotation instantiates a single instance of
 * this class and injects the instance into other classes as needed
 *
 * @author Kevin B, Orion M
 */
@Component
public class NeedFileDAO implements NeedDAO {
    //private static final String NEEDS_FILE_PATH = "data/need_data.json";

    private static final Logger DAO_LOG = Logger.getLogger(NeedFileDAO.class.getName());
    Map<Long, Need> needs;   // Provides a local cache of the need objects
    // so that we don't need to read from the file
    // each time
    private ObjectMapper objectMapper;  // Provides conversion between Need
                                        // objects and JSON text format written
                                        // to the file
    private final String filename;    // Filename to read from and write to

    public static final int NEED_NODE_ID = 1;
    private static final Snowflake IdGenerator = new Snowflake(NEED_NODE_ID);

    /**
     * Creates a Need File Data Access Object
     *
     * @param filename Filename to read from and write to
     * @param objectMapper Provides JSON Object to/from Java Object
     * serialization and deserialization
     *
     * @throws IOException when file cannot be accessed or read from
     */
    public NeedFileDAO(@Value("${needs.file}") String filename, ObjectMapper objectMapper) throws IOException {
        this.filename = filename;
        this.objectMapper = objectMapper;
        
        load();  // load the needs from the file
    }

    /**
     * Generates the next id for a new {@linkplain Need need}
     *
     * @return The next id
     */
    public synchronized static long nextID() {
        return IdGenerator.nextId();
    }

    /**
     * Generates an array of {@linkplain Need needs} from the tree map
     *
     * @return The array of {@link Need needs}, may be empty
     */
    private Need[] getNeedsArray() {
        return getNeedsArray(Optional.empty(), Optional.empty());
    }

    /**
     * Generates an array of {@linkplain Need needs} from the tree map for any
     * {@linkplain Need needs} with filters applied if present.
     * <br>
     * If nameContains is present, the array is filtered to include
     * {@linkplain Need needs} in the tree map whos name contains the text
     * specified by nameContains.
     * <br>
     * If priorityIs is present, the array is filtered to include
     * {@linkplain Need needs} in the tree map who satisfy previous conditions
     * and have the priority specified by priorityIs.
     *
     * @return The array of {@link Need needs}, may be empty
     */
    private Need[] getNeedsArray(Optional<String> nameContains, Optional<Priority> priorityIs) {
        DAO_LOG.info(String.format("getNeedsArray(%s, %s) START", nameContains, priorityIs));

        ArrayList<Need> needArrayList = new ArrayList<>();

        for (Need need : needs.values()) {
            if (need.getIsDeleted()) continue; // Soft-deleted; skip

            // Run filters.
            if (nameContains.isPresent() && !need.getName().toLowerCase().contains(nameContains.get().toLowerCase())) continue;
            if (priorityIs.isPresent() && !need.getPriority().equals(priorityIs.get())) continue;

            // If we get here, it's a need we should include.
            needArrayList.add(need);
        }

        Need[] needArray = new Need[needArrayList.size()];
        needArrayList.toArray(needArray);
        DAO_LOG.info(String.format("getNeedsArray(%s, %s) END", nameContains, priorityIs));
        return needArray;
    }

    /**
     * Saves the {@linkplain Need needs} from the map into the file as an array
     * of JSON objects
     *
     * @return true if the {@link Need needs} were written successfully
     *
     * @throws IOException when file cannot be accessed or written to
     */
    private boolean save() throws IOException {
        DAO_LOG.warning(String.format("Writing to Needs database START"));
        Need[] needArray = getNeedsArray();

        // Serializes the Java Objects to JSON objects into the file
        // writeValue will thrown an IOException if there is an issue
        // with the file or reading from the file
        objectMapper.writeValue(new File(filename),needArray);
        DAO_LOG.info(String.format("Writing to Needs database END"));
        return true;
    }

    /**
     * Loads {@linkplain Need needs} from the JSON file into the map
     * <br>
     *
     * @return true if the file was read successfully
     *
     * @throws IOException when file cannot be accessed or read from
     */
    private boolean load() throws IOException {
        DAO_LOG.info(String.format("Loading Needs from file START"));
        needs = new TreeMap<>();

        // Deserializes the JSON objects from the file into an array of needs
        // readValue will throw an IOException if there's an issue with the file
        // or reading from the file
        Need[] needArray = objectMapper.readValue(new File(filename), Need[].class);

        for (Need need : needArray) {
            needs.put(need.getID(), need);
        }

        DAO_LOG.info(String.format("Loading Needs from file END"));

        return true;
    }

    /**
     ** {@inheritDoc}
     */
    @Override
    public Need[] getNeeds() {
        synchronized (needs) {
            return getNeedsArray();
        }
    }

    /**
     ** {@inheritDoc}
     */
    @Override
    public Need[] findNeeds(Optional<String> nameContains, Optional<Priority> priorityIs) {
        synchronized (needs) {
            return getNeedsArray(nameContains, priorityIs);
        }
    }

    /**
     ** {@inheritDoc}
     */
    @Override
    public boolean needExists(long id) {
        synchronized (needs) {
            return needs.containsKey(id) && !needs.get(id).getIsDeleted();
        }
    }

    /**
     ** {@inheritDoc}
     */
    @Override
    public Need getNeed(long id) {
        synchronized (needs) {
            if (needs.containsKey(id) && !needs.get(id).getIsDeleted()) {
                return needs.get(id); 
            }else {
                return null;
            }
        }
    }

    /**
     ** {@inheritDoc}
     */
    @Override
    public Need createNeed(Need need) throws IOException {
        synchronized (needs) {
            DAO_LOG.info(String.format("Create Need START"));
            // We create a new need object because the id field is immutable
            // and we need to assign the next unique id
            Need newNeed = new Need(nextID(), need.getName(), need.getCost(), need.getQuantityDesired(), need.getQuantityMet(), need.getCategory(), need.getDescription(), need.getPriority());
            needs.put(newNeed.getID(), newNeed);
            save(); // may throw an IOException

            DAO_LOG.info(String.format("Create Need END"));
            return newNeed;
        }
    }

    /**
     ** {@inheritDoc}
     */
    @Override
    public Need updateNeed(Need need) throws IOException {
        synchronized (needs) {
            DAO_LOG.info(String.format("Update Need START"));
            if (needs.containsKey(need.getID()) == false || needs.get(need.getID()).getIsDeleted()) {
                return null;  // need does not exist or is deleted
            }
            needs.put(need.getID(), need);
            save(); // may throw an IOException

            DAO_LOG.info(String.format("Update Need END"));
            return need;
        }
    }

    /**
     ** {@inheritDoc}
     */
    @Override
    public boolean deleteNeed(long id) throws IOException {
        synchronized (needs) {
            DAO_LOG.info(String.format("Delete Need START"));
            if (needs.containsKey(id) && !needs.get(id).getIsDeleted()) {
                Need need = needs.get(id);
                need.setIsDeleted(true);
                DAO_LOG.info(String.format("Delete Need END"));
                return save();
            } else {
                DAO_LOG.info(String.format("Delete Need END (No deletion performed)"));
                return false;
            }
        }
    }

    /**
     ** {@inheritDoc}
     */
    @Override
    public Need[] getDeletedNeeds() throws IOException {
        synchronized (needs) {
            DAO_LOG.info("getDeletedNeeds START");
            ArrayList<Need> deletedNeedsList = new ArrayList<>();
            for (Need need : needs.values()) {
                if (need.getIsDeleted()) {
                    deletedNeedsList.add(need);
                }
            }
            Need[] needArray = new Need[deletedNeedsList.size()];
            deletedNeedsList.toArray(needArray);
            DAO_LOG.info("getDeletedNeeds END");
            return needArray;
        }
    }

    /**
     ** {@inheritDoc}
     */
    @Override
    public boolean restoreNeed(long id) throws IOException {
        synchronized (needs) {
            DAO_LOG.info("restoreNeed START");
            if (needs.containsKey(id) && needs.get(id).getIsDeleted()) {
                Need need = needs.get(id);
                need.setIsDeleted(false);
                DAO_LOG.info("restoreNeed END");
                return save();
            } else {
                DAO_LOG.info("restoreNeed END (Not found or not deleted)");
                return false;
            }
        }
    }

    /**
     ** {@inheritDoc}
     */
    @Override
    public boolean hardDeleteNeed(long id) throws IOException {
        synchronized (needs) {
            DAO_LOG.info("hardDeleteNeed START");
            if (needs.containsKey(id)) {
                needs.remove(id);
                DAO_LOG.info("hardDeleteNeed END");
                return save();
            } else {
                DAO_LOG.info("hardDeleteNeed END (No deletion performed)");
                return false;
            }
        }
    }
}
