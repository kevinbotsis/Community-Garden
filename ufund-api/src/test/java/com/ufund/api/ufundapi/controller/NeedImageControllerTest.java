package com.ufund.api.ufundapi.controller;

import java.io.File;
import java.io.FileOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.io.IOException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;

import com.ufund.api.ufundapi.service.NeedImageService;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.service.AuthService;
import com.ufund.api.ufundapi.service.NeedService;

/**
 * NeedImageControllerTest Suite
 * 
 * @author Levi Haley
 */
@Tag("Controller-tier")
public class NeedImageControllerTest {

    private NeedImageController needImageController;
    private NeedImageService mockNeedImageService;
    private AuthService mockAuthService;
    private NeedService mockNeedService;
    private Need testNeed1;
    private Need testNeed2;
    private Need testNeed3;
    private Need testNeedNullImage;

    private File tempImageFile1;
    private File tempImageFile2;
    private File tempImageFile3;
    
    private byte[] testImageData1;
    private byte[] testImageData2;
    private byte[] testImageData3;

    /**
     * Sets up services, needs, and controller before each test
     * @throws IOException
     */
    @BeforeEach
    public void setUp() throws IOException{

        mockNeedImageService = mock(NeedImageService.class);
        mockAuthService = mock(AuthService.class);
        mockNeedService = mock(NeedService.class);

        testNeed1 = mock(Need.class);
        testNeed2 = mock(Need.class);
        testNeed3 = mock(Need.class);
        testNeedNullImage = mock(Need.class);

        tempImageFile1 = java.io.File.createTempFile("test-image1", ".jpg");
        tempImageFile2 = java.io.File.createTempFile("test-image2", ".jpg");
        tempImageFile3 = java.io.File.createTempFile("test-image3", ".jpg");

        tempImageFile1.deleteOnExit();
        tempImageFile2.deleteOnExit();
        tempImageFile3.deleteOnExit();

        testImageData1 = "fake image1 data".getBytes();
        testImageData2 = "fake image2 data".getBytes();
        testImageData3 = "fake image3 data".getBytes();

        try (FileOutputStream fos1 = new FileOutputStream(tempImageFile1)) { fos1.write(testImageData1); }
        try (FileOutputStream fos2 = new FileOutputStream(tempImageFile2)) { fos2.write(testImageData2); }
        try (FileOutputStream fos3 = new FileOutputStream(tempImageFile3)) { fos3.write(testImageData3); }

        when(testNeed1.getID()).thenReturn(10L);
        when(testNeed2.getID()).thenReturn(20L);
        when(testNeed3.getID()).thenReturn(30L);
        when(testNeedNullImage.getID()).thenReturn(40L);

        when(mockNeedImageService.getImageFile(testNeed1.getID())).thenReturn(tempImageFile1);
        when(mockNeedImageService.getImageFile(testNeed2.getID())).thenReturn(tempImageFile2);
        when(mockNeedImageService.getImageFile(testNeed3.getID())).thenReturn(tempImageFile3);
        when(mockNeedImageService.getImageFile(testNeedNullImage.getID())).thenReturn(null);

        needImageController = new NeedImageController(mockAuthService, mockNeedService, mockNeedImageService);
    }

    /**
     * Test getting image file bytes for a need
     */
    @Test
    public void testGetImage(){
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);

        ResponseEntity<?> response = needImageController.getImage(testNeed1.getID());


        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(MediaType.IMAGE_JPEG, response.getHeaders().getContentType());
        assertArrayEquals(testImageData1, (byte[]) response.getBody());
    }

    /**
     * Test getting image file bits when image is null.
     */
    @Test
    public void testGetImageNull(){
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);

        ResponseEntity<?> response = needImageController.getImage(testNeedNullImage.getID());

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    /**
     * Test Successfully Generating an Image
     */
    @Test
    public void testGenerateImage() throws IOException{
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockAuthService.isAdmin(1L)).thenReturn(true);
        when(mockNeedService.needExists(testNeed1.getID())).thenReturn(true);
        when(mockNeedImageService.hasImage(testNeed1.getID())).thenReturn(false);

        ResponseEntity<?> response = needImageController.generateImage(testNeed1.getID(), "session-1");

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    /**
     * Test generating an image when not authenticated
     */
    @Test
    public void testGenerateImageUnauthorized() throws IOException{
        when(mockAuthService.isAuthenticated("bad-session")).thenReturn(null);

        ResponseEntity<?> response = needImageController.generateImage(testNeed1.getID(), "bad-session");

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    /**
     * Test generating an image with a null session key
     */
    @Test
    public void testGenerateImageNullSession(){
        ResponseEntity<?> response = needImageController.generateImage(testNeed1.getID(), null);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    /**
     * Test generating an image when not Admin
     */
    @Test
    public void testGenerateImageNotAdmin() throws IOException{
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockAuthService.isAdmin(1L)).thenReturn(false);
        
        ResponseEntity<?> response = needImageController.generateImage(testNeed1.getID(), "session-1");

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    /**
     * Test generation an image for a need that doesn't exist
     */
    @Test
    public void testGenerateImageNeedNotExist() throws IOException{
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockAuthService.isAdmin(1L)).thenReturn(true);
        when(mockNeedService.needExists(testNeed1.getID())).thenReturn(false);

        ResponseEntity<?> response = needImageController.generateImage(testNeed1.getID(), "session-1");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    /**
     * Test generating an image for a need that already has one
     */
    @Test
    public void testGenerateImageAlreadyExists() throws IOException{
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockAuthService.isAdmin(1L)).thenReturn(true);
        when(mockNeedService.needExists(testNeed1.getID())).thenReturn(true);
        when(mockNeedImageService.hasImage(testNeed1.getID())).thenReturn(true);

        ResponseEntity<?> response = needImageController.generateImage(testNeed1.getID(), "session-1");

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

   /**
    * Test generating an image when an IOException is thrown
    */
    @Test
    public void testGenerateImageIOException() throws IOException {
        when(mockAuthService.isAuthenticated("session-1")).thenReturn(1L);
        when(mockAuthService.isAdmin(1L)).thenReturn(true);
        when(mockNeedService.needExists(testNeed1.getID())).thenReturn(true);
        doReturn(false).when(mockNeedImageService).hasImage(10L);
        doThrow(new IOException()).when(mockNeedImageService).generateImage(10L);

        ResponseEntity<?> response = needImageController.generateImage(testNeed1.getID(), "session-1");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    /**
     * Test getting an image when an IOException is thrown
     */
    @Test
    public void testGetImageIOException() throws IOException{
        doThrow(new IOException()).when(mockNeedImageService).getImageFile(10L);

        ResponseEntity<?> response = needImageController.getImage(testNeed1.getID());

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }
}
