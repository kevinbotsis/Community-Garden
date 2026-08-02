package com.ufund.api.ufundapi.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

import java.io.File;
import java.io.IOException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.ufund.api.ufundapi.persistence.NeedImageDAO;
import com.ufund.api.ufundapi.model.Need;

/**
 * The unit tests for NeedImageService class
 * 
 * @author Levi Haley
 */
public class NeedImageServiceTest {
    
    private NeedImageService needImageService;
    private NeedImageDAO mockImageDAO;
    private NeedService mockNeedService;

    /**
     * Set up service and behaviors before each test
     */
    @BeforeEach
    public void setUp() throws IOException {
        mockImageDAO = mock(NeedImageDAO.class);
        mockNeedService = mock(NeedService.class);
        needImageService = new NeedImageService(mockNeedService, mockImageDAO, System.getProperty("java.io.tmpdir"));
    }

    /**
     * Test has image with need that has an image
     * @throws IOException
     */
    @Test
    public void testHasImage() throws IOException{
        when(mockImageDAO.hasImage(1L)).thenReturn(true);

        boolean result = needImageService.hasImage(1L);

        assertTrue(result);
    }

    /**
     * Test has image with need that doesn't have an image
     * @throws IOException
     */
    @Test
    public void testHasImageFalse() throws IOException{
        when(mockImageDAO.hasImage(1L)).thenReturn(false);

        boolean result = needImageService.hasImage(1L);

        assertFalse(result);
    }

    /**
     * Test get image file when file exists
     * @throws IOException
     */
    @Test
    public void testGetImageFile() throws IOException{
        File tempFile = File.createTempFile("need_1", ".jpg");
        tempFile.deleteOnExit();
        when(mockImageDAO.getImageFilename(1L)).thenReturn(tempFile.getName());

        File result = needImageService.getImageFile(1L);

        assertNotNull(result);
        assertEquals(tempFile.getName(), result.getName());
    }

    /**
     * Test get image file when file does not exist
     * @throws IOException
     */
    @Test
    public void testGetImageFileDNE() throws IOException{
        when(mockImageDAO.getImageFilename(1L)).thenReturn("nonexistant.jpg");

        File result = needImageService.getImageFile(1L);
        
        assertNull(result);
    }

    /**
     * Test get image file when there is no file name
     * @throws IOException
     */
    @Test
    public void testGetImageFileNoName() throws IOException{
        when(mockImageDAO.getImageFilename(1L)).thenReturn(null);

        File result = needImageService.getImageFile(1L);

        assertNull(result);
    }

    /**
    * Test generateImage throws IOException when need does not exist
    */
    @Test
    public void testGenerateImageNeedNotFound() throws IOException {
        when(mockNeedService.getNeed(1L)).thenReturn(null);

        assertThrows(IOException.class, () -> needImageService.generateImage(1L));
    }

    /**
     * Test Generating an Image
     * @throws IOException
     */
    @Test
    public void testGenerateImage() throws IOException {
        Need mockNeed = mock(Need.class);
        when(mockNeed.getName()).thenReturn("Shovel");
        when(mockNeed.getDescription()).thenReturn("A tool for digging");
        when(mockNeed.getCategory()).thenReturn("Tool");
        when(mockNeedService.getNeed(1L)).thenReturn(mockNeed);

        needImageService.generateImage(1L);

        verify(mockImageDAO).saveImageFilename(anyLong(), any());
    }

    /**
    * Test generating an image on a need with null category
    */
    @Test
    public void testGenerateImageCategoryNull() throws IOException {
        Need mockNeed = mock(Need.class);
        when(mockNeed.getName()).thenReturn("Shovel");
        when(mockNeed.getDescription()).thenReturn("A digging tool.");
        when(mockNeed.getCategory()).thenReturn(null);
        when(mockNeedService.getNeed(1L)).thenReturn(mockNeed);

        needImageService.generateImage(1L);

        verify(mockImageDAO).saveImageFilename(anyLong(), any());
    }

    /**
    * Test generating an image on a need with null description and null category
    */
    @Test
    public void testGenerateImageDescriptionAndCategoryNull() throws IOException {
        Need mockNeed = mock(Need.class);
        when(mockNeed.getName()).thenReturn("Shovel");
        when(mockNeed.getDescription()).thenReturn(null);
        when(mockNeed.getCategory()).thenReturn(null);
        when(mockNeedService.getNeed(1L)).thenReturn(mockNeed);

        needImageService.generateImage(1L);

        verify(mockImageDAO).saveImageFilename(anyLong(), any());
    }

    /**
    * Test generating an image on a need with blank description
    */
    @Test
    public void testGenerateImageDescriptionBlank() throws IOException {
        Need mockNeed = mock(Need.class);
        when(mockNeed.getName()).thenReturn("Shovel");
        when(mockNeed.getDescription()).thenReturn("");
        when(mockNeed.getCategory()).thenReturn("Tools");
        when(mockNeedService.getNeed(1L)).thenReturn(mockNeed);

        needImageService.generateImage(1L);

        verify(mockImageDAO).saveImageFilename(anyLong(), any());
    }

    /**
     * Test generating an image on a need with blank category
     */
    @Test
    public void testGenerateImageCategoryBlank() throws IOException {
        Need mockNeed = mock(Need.class);
        when(mockNeed.getName()).thenReturn("Shovel");
        when(mockNeed.getDescription()).thenReturn("A digging tool.");
        when(mockNeed.getCategory()).thenReturn("");
        when(mockNeedService.getNeed(1L)).thenReturn(mockNeed);

        needImageService.generateImage(1L);

        verify(mockImageDAO).saveImageFilename(anyLong(), any());
    }

    /**
     * Test generating an image with a directory that doesn't exist
     * @throws IOException
     */
    @Test
    public void testGenerateImageDirNotExist() throws IOException{
        Need mockNeed = mock(Need.class);
        when(mockNeed.getName()).thenReturn("Shovel");
        when(mockNeed.getDescription()).thenReturn("A tool for digging");
        when(mockNeed.getCategory()).thenReturn("Tool");
        when(mockNeedService.getNeed(1L)).thenReturn(mockNeed);
        
        File tempDir = new File(System.getProperty("java.io.tmpdir"), "test_dir_" + System.currentTimeMillis());
        tempDir.deleteOnExit();
        NeedImageService serviceWithNewDir = new NeedImageService(mockNeedService, mockImageDAO, tempDir.getAbsolutePath());

        serviceWithNewDir.generateImage(1L);

        verify(mockImageDAO).saveImageFilename(anyLong(), any());
    }
}
