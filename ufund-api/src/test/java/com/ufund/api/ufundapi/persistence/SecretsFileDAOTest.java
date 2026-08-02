package com.ufund.api.ufundapi.persistence;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@Tag("Persistence-tier")
public class SecretsFileDAOTest {
    SecretsFileDAO secretsFileDAO;
    Map<Long, String> testSecrets;
    ObjectMapper mockObjectMapper;

    @SuppressWarnings("unchecked")
    @BeforeEach
    public void setupSecretsFileDAO() throws IOException {
        mockObjectMapper = mock(ObjectMapper.class);

        testSecrets = new HashMap<>();
        testSecrets.put(1L, "SECRETKEY_USER1");
        testSecrets.put(2L, "SECRETKEY_USER2");
        testSecrets.put(3L, "SECRETKEY_USER3");

        when(mockObjectMapper.readValue(any(File.class), any(TypeReference.class))).thenReturn(testSecrets);

        secretsFileDAO = new SecretsFileDAO("doesnt_matter.txt", mockObjectMapper);
    }

    @Test
    public void testGetTotpKeyExists() {
        String key = secretsFileDAO.getTotpKey(1L);

        assertNotNull(key);
        assertEquals("SECRETKEY_USER1", key);
    }

    @Test
    public void testGetTotpKeyNotFound() {
        String key = secretsFileDAO.getTotpKey(999L);

        assertNull(key);
    }

    @Test
    public void testSetTotpKeyCreate() {
        String result = assertDoesNotThrow(
            () -> secretsFileDAO.setTotpKey(42L, "BRAND_NEW_SECRET"),
            "Unexpected exception thrown"
        );

        assertNull(result);
        assertEquals("BRAND_NEW_SECRET", secretsFileDAO.getTotpKey(42L));
    }

    @Test
    public void testSetTotpKeyUpdate() {
        String result = assertDoesNotThrow(
            () -> secretsFileDAO.setTotpKey(1L, "UPDATED_SECRET"),
            "Unexpected exception thrown"
        );

        assertEquals("SECRETKEY_USER1", result);
        assertEquals("UPDATED_SECRET", secretsFileDAO.getTotpKey(1L));
    }

    @Test
    public void testSetTotpKeyDeleteExists() {
        String result = assertDoesNotThrow(
            () -> secretsFileDAO.setTotpKey(1L, null),
            "Unexpected exception thrown"
        );

        assertNull(result);
        assertNull(secretsFileDAO.getTotpKey(1L));
    }

    @Test
    public void testSetTotpKeyDeleteNotFound() {
        String result = assertDoesNotThrow(
            () -> secretsFileDAO.setTotpKey(999L, null),
            "Unexpected exception thrown"
        );

        assertNull(result);
        assertNull(secretsFileDAO.getTotpKey(999L));
    }

    @Test
    public void testSaveExceptionOnSetTotpKey() throws IOException {
        doThrow(new IOException()).when(mockObjectMapper).writeValue(any(File.class), any());

        assertThrows(IOException.class,
            () -> secretsFileDAO.setTotpKey(1L, "SOME_SECRET"),
            "IOException not thrown"
        );
    }

    @Test
    public void testSaveExceptionOnDelete() throws IOException {
        doThrow(new IOException()).when(mockObjectMapper).writeValue(any(File.class), any());

        assertThrows(IOException.class,
            () -> secretsFileDAO.setTotpKey(1L, null),
            "IOException not thrown"
        );
    }

    @SuppressWarnings("unchecked")
    @Test
    public void testConstructorException() throws IOException {
        ObjectMapper mockObjectMapper = mock(ObjectMapper.class);

        doThrow(new IOException()).when(mockObjectMapper).readValue(any(File.class), any(TypeReference.class));

        assertThrows(IOException.class,
            () -> new SecretsFileDAO("doesnt_matter.txt", mockObjectMapper),
            "IOException not thrown"
        );
    }
}