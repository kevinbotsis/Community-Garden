package com.ufund.api.ufundapi.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ufund.api.ufundapi.service.AuthService;
import com.ufund.api.ufundapi.service.NeedImageService;
import com.ufund.api.ufundapi.service.NeedService;

/**
 * REST controller for NeedImage 
 *
 *   GET  /need-images/{needId}          - public  200 image bytes or 404
 *   POST /need-images/{needId}/generate - admin only 201 created, 404 need missing, 409 already exists
 *
 * 
 * @author sahil
 */
@RestController
@RequestMapping("need-images")
public class NeedImageController {

    private static final Logger LOG = Logger.getLogger(NeedImageController.class.getName());

    private final AuthService authService;
    private final NeedService needService;
    private final NeedImageService needImageService;

    public NeedImageController(
            AuthService authService,
            NeedService needService,
            NeedImageService needImageService) {
        this.authService      = authService;
        this.needService      = needService;
        this.needImageService = needImageService;
    }

    /**
     * Returns the image file bytes for a need.
     * No auth required - image tags in the browser cannot send custom headers.
     */
    @GetMapping("/{needId}")
    public ResponseEntity<?> getImage(@PathVariable long needId) {
        LOG.info("GET /need-images/" + needId);
        try {
            File imageFile = needImageService.getImageFile(needId);
            if (imageFile == null) return new ResponseEntity<>(HttpStatus.NOT_FOUND);

            byte[] bytes = Files.readAllBytes(imageFile.toPath());
            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_JPEG)
                    .body(bytes);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Generates and saves an image for the given need.
     * Returns 201 on success or 404 if not found
     */
    @PostMapping("/{needId}/generate")
    public ResponseEntity<?> generateImage(
            @PathVariable long needId,
            @RequestHeader("Session-Key") String sessionKey) {
        LOG.info("POST /need-images/" + needId + "/generate");
        try {
            if (sessionKey == null) return notAuthenticatedResponse();
            Long userId = authService.isAuthenticated(sessionKey);
            if (userId == null) return notAuthenticatedResponse();
            if (!authService.isAdmin(userId)) return notAdminResponse();

            if (!needService.needExists(needId)) {
                return new ResponseEntity<>("Need not found.", HttpStatus.NOT_FOUND);
            }

            if (needImageService.hasImage(needId)) {
                return new ResponseEntity<>(
                        "An image already exists for this need.",
                        HttpStatus.CONFLICT);
            }

            needImageService.generateImage(needId);
            return new ResponseEntity<>("{\"hasImage\":true}", HttpStatus.CREATED);

        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private ResponseEntity<String> notAuthenticatedResponse() {
        return new ResponseEntity<>(
                "You must be logged in to execute this request.",
                HttpStatus.UNAUTHORIZED);
    }

    private ResponseEntity<String> notAdminResponse() {
        return new ResponseEntity<>(
                "You do not have permission to execute this request.",
                HttpStatus.FORBIDDEN);
    }
}
