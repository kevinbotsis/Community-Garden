package com.ufund.api.ufundapi.persistence;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.TreeMap;
import java.util.logging.Logger;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.ufundapi.model.CheckoutBasket;

/**
 * Implements the functionality for JSON file-based peristance for CheckoutBaskets
 * 
 * {@literal @}Component Spring annotation instantiates a single instance of this
 * class and injects the instance into other classes as needed
 * 
 * @author Orion M
 */
@Component
public class CheckoutBasketFileDAO implements CheckoutBasketDAO {
    private static final Logger DAO_LOG = Logger.getLogger(CheckoutBasketFileDAO.class.getName());
    Map<Long,CheckoutBasket> checkoutBaskets;   // Provides a local cache of the checkout basket objects
                                // so that we don't checkout basket to read from the file
                                // each time
    private ObjectMapper objectMapper;  // Provides conversion between CheckoutBasket
                                        // objects and JSON text format written
                                        // to the file
    private final String filename;    // Filename to read from and write to

    /**
     * Creates a CheckoutBasket File Data Access Object
     * 
     * @param filename Filename to read from and write to
     * @param objectMapper Provides JSON Object to/from Java Object serialization and deserialization
     * 
     * @throws IOException when file cannot be accessed or read from
     */
    public CheckoutBasketFileDAO(@Value("${checkout-basket.file}") String filename, ObjectMapper objectMapper) throws IOException {
        this.filename = filename;
        this.objectMapper = objectMapper;
        
        load();  // load the checkout baskets from the file
    }

    /**
     * Generates an array of {@linkplain CheckoutBasket checkout baskets} from the tree map
     * 
     * @return  The array of {@link CheckoutBasket checkout baskets}, may be empty
     */
    private CheckoutBasket[] getCheckoutBasketsArray() { // if containsText == null, no filter
        DAO_LOG.info(String.format("getCheckoutBasketsArray()"));
        
        return this.checkoutBaskets.values().toArray(new CheckoutBasket[this.checkoutBaskets.size()]);
    }

    /**
     * Saves the {@linkplain CheckoutBasket checkout baskets} from the map into the file as an array of JSON objects
     * 
     * @return true if the {@link CheckoutBasket checkout baskets} were written successfully
     * 
     * @throws IOException when file cannot be accessed or written to
     */
    private boolean save() throws IOException {
        DAO_LOG.warning(String.format("Writing to CheckoutBaskets database START"));
        CheckoutBasket[] checkoutBasketArray = getCheckoutBasketsArray();

        // Serializes the Java Objects to JSON objects into the file
        // writeValue will thrown an IOException if there is an issue
        // with the file or reading from the file
        objectMapper.writeValue(new File(filename), checkoutBasketArray);
        DAO_LOG.info(String.format("Writing to CheckoutBaskets database END"));
        return true;
    }

    /**
     * Loads {@linkplain CheckoutBasket checkout baskets} from the JSON file into the map
     * <br>
     * 
     * @return true if the file was read successfully
     * 
     * @throws IOException when file cannot be accessed or read from
     */
    private boolean load() throws IOException {
        DAO_LOG.info(String.format("Loading CheckoutBaskets from file START"));
        this.checkoutBaskets = new TreeMap<>();

        // Deserializes the JSON objects from the file into an array of checkout baskets
        // readValue will throw an IOException if there's an issue with the file
        // or reading from the file
        CheckoutBasket[] checkoutBasketArray = objectMapper.readValue(new File(filename), CheckoutBasket[].class);
        
        for (CheckoutBasket checkoutBasket : checkoutBasketArray) {
            this.checkoutBaskets.put(checkoutBasket.getUserID(), checkoutBasket);
        }

        DAO_LOG.info(String.format("Loading CheckoutBaskets from file END"));

        return true;
    }

    /**
    ** {@inheritDoc}
     */
    @Override
    public CheckoutBasket[] getCheckoutBaskets() {
        synchronized(this.checkoutBaskets) {
            return getCheckoutBasketsArray();
        }
    }

    /**
    ** {@inheritDoc}
     */
    @Override
    public boolean checkoutBasketExists(long id) {
        synchronized(this.checkoutBaskets) {
            return this.checkoutBaskets.containsKey(id) || getCheckoutBasket(id) != null;
        }
    }

    /**
    ** {@inheritDoc}
     */
    @Override
    public CheckoutBasket getCheckoutBasket(long id) {
        synchronized(this.checkoutBaskets) {
            if (this.checkoutBaskets.containsKey(id))
                return this.checkoutBaskets.get(id);
            else
                return null;
        }
    }

    /**
    ** {@inheritDoc}
     */
    @Override
    public CheckoutBasket createCheckoutBasket(CheckoutBasket checkoutBasket) throws IOException {
        synchronized(this.checkoutBaskets) {
            DAO_LOG.info(String.format("Create CheckoutBasket START"));
            // We create a new checkout basket object because the id field is immutable
            // and we checkout basket to assign the next unique id
            CheckoutBasket newCheckoutBasket = new CheckoutBasket(checkoutBasket);
            this.checkoutBaskets.put(newCheckoutBasket.getUserID(), newCheckoutBasket);
            save(); // may throw an IOException

            DAO_LOG.info(String.format("Create CheckoutBasket END"));
            return newCheckoutBasket;
        }
    }

    /**
    ** {@inheritDoc}
     */
    @Override
    public CheckoutBasket updateCheckoutBasket(CheckoutBasket checkoutBasket) throws IOException {
        synchronized(this.checkoutBaskets) {
            DAO_LOG.info(String.format("Update CheckoutBasket START"));
            if (!this.checkoutBaskets.containsKey(checkoutBasket.getUserID()))
                return null;  // checkout basket does not exist

            this.checkoutBaskets.put(checkoutBasket.getUserID(), checkoutBasket);
            save(); // may throw an IOException

            DAO_LOG.info(String.format("Update CheckoutBasket END"));
            return checkoutBasket;
        }
    }

    /**
    ** {@inheritDoc}
     */
    @Override
    public boolean deleteCheckoutBasket(long user_id) throws IOException {
        synchronized(this.checkoutBaskets) {
            DAO_LOG.info(String.format("Delete CheckoutBasket START"));
            if (this.checkoutBaskets.containsKey(user_id)) {
                this.checkoutBaskets.remove(user_id);
                DAO_LOG.info(String.format("Delete CheckoutBasket END"));
                return save();
            }
            else
            {
                DAO_LOG.info(String.format("Delete CheckoutBasket END (No deletion performed)"));
                return false;
            }
        }
    }
}
