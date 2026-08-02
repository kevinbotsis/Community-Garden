package com.ufund.api.ufundapi.persistence;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Implements the functionality of the SecretsDAO abstract class
 * using a JSON file for persistence.
 * 
 * @author Kyle G.
 */
@Component
public class SecretsFileDAO extends SecretsDAO {
    // Forgive my brevity when it comes to comments. I'm eepy.
    private static final Logger LOG = Logger.getLogger(SecretsFileDAO.class.getName());

    private Map<Long, String> secrets;
    private ObjectMapper mapper;
    private final String filename;

    public SecretsFileDAO(@Value("${secrets.file}") String filename, ObjectMapper mapper) throws IOException {
        this.filename = filename;
        this.mapper = mapper;
        load();
    }

    private boolean load() throws IOException {
        LOG.info("Loading secrets from file START");

        File file = new File(filename);
        secrets = mapper.readValue(file, new TypeReference<HashMap<Long, String>>() {});
        LOG.info("Loading secrets from file END");

        return true;
    }

    private boolean save() throws IOException {
        LOG.info("Writing secrets to file START");

        File file = new File(filename);
        mapper.writeValue(file, secrets);
        LOG.info("Writing secrets to file END");

        return true;
    }

    @Override
    public String getTotpKey(long userId) {
        if (secrets.containsKey(userId)) return secrets.get(userId);
        else return null;
    }
    @Override
    public String setTotpKey(long userId, String newSecret) throws IOException {
        String result;
        if (newSecret == null) {
            // Delete
            if (secrets.containsKey(userId)) secrets.remove(userId);
            result = null;
        } else {
            // Update
            result = secrets.put(userId, newSecret);
        }
        save();
        return result;
    }
}
