package com.ufund.api.ufundapi.persistence;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.File;
import java.io.IOException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * The unit tests for NeedImageFileDAO
 * 
 * @author Levi Haley
 */
@Tag("Persistence-tier")
public class NeedImageFileDAOTest {
    
    private NeedImageFileDAO needImageFileDAO;
    private File tempFile;

    /**
     * Setup before every test
     * @throws IOException
     */
    @BeforeEach
    public void setUp() throws IOException{
        tempFile = File.createTempFile("need-image", ".json");
        tempFile.delete();
        tempFile.deleteOnExit();
        needImageFileDAO = new NeedImageFileDAO(tempFile.getAbsolutePath(), new ObjectMapper());
    }

    /**
     * Test saving and getting an image
     * @throws IOException
     */
    @Test
    public void testSaveandGetImage() throws IOException{
        needImageFileDAO.saveImageFilename(1L, "need_1.jpg");

        String result = needImageFileDAO.getImageFilename(1L);

        assertEquals("need_1.jpg", result);
    }

    /**
     * Test getting an image on a need that doesn't have one
     * @throws IOException
     */
    @Test
    public void testGetImageNotExist() throws IOException{
        String result = needImageFileDAO.getImageFilename(1L);

        assertNull(result);
    }

    /**
     * Test has image when image exists
     * @throws IOException
     */
    @Test
    public void testHasImage() throws IOException{
        needImageFileDAO.saveImageFilename(1L, "need_1.jpg");

        boolean result = needImageFileDAO.hasImage(1L);

        assertTrue(result);
    }

    /**
     * Test has image when no image exists for that need
     * @throws IOException
     */
    @Test
    public void testHasNoImage() throws IOException{
        boolean result = needImageFileDAO.hasImage(1L);

        assertFalse(result);
    }

    /**
     * Test loading from a file that already exists with data
     * @throws IOException
     */
    @Test
    public void testLoadExistingFile() throws IOException{
        File existFile = File.createTempFile("need-image-exists", ".json");
        existFile.deleteOnExit();
        new ObjectMapper().writeValue(existFile, java.util.Map.of("1", "need_1.jpg"));

        NeedImageFileDAO dao = new NeedImageFileDAO(existFile.getAbsolutePath(), new ObjectMapper());

        assertEquals("need_1.jpg", dao.getImageFilename(1L));
    }

    /**
     * Test loading from a file with no parent directory
     * @throws IOException
     */
    @Test
    public void testLoadNoParentDir() throws IOException{
        String filename = "no_parent_" + System.currentTimeMillis() + ".json";
        File file = new File(filename);
        file.deleteOnExit();

        NeedImageFileDAO dao = new NeedImageFileDAO(filename, new ObjectMapper());

        assertTrue(file.exists());
        assertNull(dao.getImageFilename(1L));
        file.delete();
    }
}
