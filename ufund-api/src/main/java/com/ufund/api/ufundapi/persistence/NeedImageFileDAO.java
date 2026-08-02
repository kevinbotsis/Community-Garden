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
 *  file-based persistence for the needId and image-filename 
 *
 * JSON shape: { "needId": "need_<needId>.jpg", ... }
 */
@Component
public class NeedImageFileDAO implements NeedImageDAO {

    private static final Logger LOG = Logger.getLogger(NeedImageFileDAO.class.getName());

    private final String filename;
    private final ObjectMapper objectMapper;

    private Map<String, String> imageMap;

    public NeedImageFileDAO(
            @Value("${need-images.file}") String filename,
            ObjectMapper objectMapper) throws IOException {
        this.filename = filename;
        this.objectMapper = objectMapper;
        load();
    }

    private void load() throws IOException {
        File file = new File(filename);
        if (!file.exists()) {
            if (file.getParentFile() != null) file.getParentFile().mkdirs();
            imageMap = new HashMap<>();
            save();
            LOG.info("NeedImageFileDAO: created empty sidecar at " + filename);
        } else {
            imageMap = objectMapper.readValue(file, new TypeReference<Map<String, String>>() {});
            LOG.info("NeedImageFileDAO: loaded " + imageMap.size() + " entries from " + filename);
        }
    }

    private void save() throws IOException {
        objectMapper.writeValue(new File(filename), imageMap);
    }

    @Override
    public synchronized String getImageFilename(long needId) throws IOException {
        return imageMap.get(String.valueOf(needId));
    }

    @Override
    public synchronized void saveImageFilename(long needId, String filename) throws IOException {
        imageMap.put(String.valueOf(needId), filename);
        save();
        LOG.info("NeedImageFileDAO: saved " + needId + " -> " + filename);
    }

    @Override
    public synchronized boolean hasImage(long needId) throws IOException {
        return imageMap.containsKey(String.valueOf(needId));
    }
}
