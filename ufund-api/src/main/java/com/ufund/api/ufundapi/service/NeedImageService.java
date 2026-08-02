package com.ufund.api.ufundapi.service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.logging.Logger;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.persistence.NeedImageDAO;

/**
 * Uses pollination which doesnt need an api key and is free and can generate image BUT IT DOES HAVE A RATE LIMIT GUYS
 *
 * Pollinations URL pattern:
 *   https://image.pollinations.ai/prompt/{encoded-prompt}?width=512&height=512&seed=42&nologo=true&model=flux
 */
@Service
public class NeedImageService {

    private static final Logger LOG = Logger.getLogger(NeedImageService.class.getName());
    private static final String POLLINATIONS_BASE = "https://image.pollinations.ai/prompt/";
    private static final String TEXT_API_URL = "https://text.pollinations.ai/";
    private String apiKey = "sk_LfBhgG3xe7q1ICIvE7EFj2AyMclslAIJ";

    private final NeedService needService;
    private final NeedImageDAO imageDAO;
    private final String imageDir;

    public NeedImageService(
            NeedService needService,
            NeedImageDAO imageDAO,
            @Value("${need-images.dir}") String imageDir) {
        this.needService = needService;
        this.imageDAO = imageDAO;
        this.imageDir = imageDir;
    }

    private boolean isAppropriate(Need need) {
        try {
            String validationPrompt = "Review this item for a community garden: '" + need.getName() + "'. " +
                                      "If it is a real garden item (plant, tool, seeds, labor), reply only 'YES'. " +
                                      "If it is violent, crypto, or unrelated, reply only 'NO'.";
            
            String encodedPrompt = URLEncoder.encode(validationPrompt, StandardCharsets.UTF_8);
            URL url = new URL(TEXT_API_URL + encodedPrompt);
            
            java.util.Scanner scanner = new java.util.Scanner(url.openStream());
            String response = scanner.useDelimiter("\\A").next().trim();
            scanner.close();

            return response.equalsIgnoreCase("YES");
        } catch (Exception e) {
            LOG.warning("Validation failed, defaulting to inappropriate: " + e.getMessage());
            return false;
        }
    }

    /** Returns true if an image already exists for this needId */
    public boolean hasImage(long needId) throws IOException {
        return imageDAO.hasImage(needId);
    }

    /**
     * Returns the File for an existing image, or null if no mapping exists
     * 
     */
    public File getImageFile(long needId) throws IOException {
        String name = imageDAO.getImageFilename(needId);
        if (name == null) return null;
        File f = new File(imageDir, name);
        return f.exists() ? f : null;
    }

    /**
     * Builds a prompt from the need, downloads a JPEG from Pollinations,
     * saves it to disk, 
     *
     * 
     *
     * @throws IOException on download failure
     */
    public void generateImage(long needId) throws IOException {
        Need need = needService.getNeed(needId);
        if (need == null) throw new IOException("Need not found: " + needId);

        String prompt  = buildPrompt(need);
        String encoded = URLEncoder.encode(prompt, StandardCharsets.UTF_8);
        String imageUrl = POLLINATIONS_BASE + encoded
                + "?width=512&height=512&seed=42&nologo=true&model=flux";

        
        File dir = new File(imageDir);
        if (!dir.exists()) dir.mkdirs();

        String filename   = "need_" + needId + ".jpg";
        File   outputFile = new File(dir, filename);

        LOG.info("NeedImageService: downloading image from Pollinations for need " + needId);
        try (InputStream  in  = new URL(imageUrl).openStream();
             FileOutputStream out = new FileOutputStream(outputFile)) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
        }

        imageDAO.saveImageFilename(needId, filename);
        LOG.info("NeedImageService: image saved as " + filename);
    }

    private String buildPrompt(Need need) {
        StringBuilder sb = new StringBuilder();
        sb.append("A warm colorful illustration for a charity donation need: ");
        sb.append(need.getName());
        if (need.getDescription() != null && !need.getDescription().isBlank()) {
            sb.append(". ").append(need.getDescription());
        }
        if (need.getCategory() != null && !need.getCategory().isBlank()) {
            sb.append(". Category: ").append(need.getCategory());
        }
        sb.append(". Friendly nonprofit digital art style, no text.");
        return sb.toString();
    }
}
