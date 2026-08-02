package com.ufund.api.ufundapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestTemplate;

/**
 * The unit tests for NeedTextService class
 *
 * @author Levi H.
 */
@Tag("Service-tier")
public class NeedTextServiceTest {

    private NeedTextService needTextService;
    private RestTemplate mockRestTemplate;

    /**
     * Set up service and behaviors before each test
     */
    @BeforeEach
    public void setUp() {
        mockRestTemplate = mock(RestTemplate.class);
        needTextService = new NeedTextService(mockRestTemplate);
    }

    /**
     * Test generating a cost with a clean numeric response
     */
    @Test
    public void testGenerateCost() {
        when(mockRestTemplate.getForObject(any(String.class), any(Class.class))).thenReturn("25");

        int cost = needTextService.generateCost("shovel");

        assertEquals(25, cost);
    }

    /**
     * Test generating a cost when the response contains extra text
     */
    @Test
    public void testGenerateCostMessyResponse() {
        when(mockRestTemplate.getForObject(any(String.class), any(Class.class))).thenReturn("The cost is $25.");

        int cost = needTextService.generateCost("shovel");

        assertEquals(25, cost);
    }

    /**
     * Test generating a cost when the response contains no digits
     */
    @Test
    public void testGenerateCostNoDigits() {
        when(mockRestTemplate.getForObject(any(String.class), any(Class.class))).thenReturn("unknown");

        int cost = needTextService.generateCost("shovel");

        assertEquals(0, cost);
    }

    /**
     * Test generating a cost when the API call fails
     */
    @Test
    public void testGenerateCostException() {
        when(mockRestTemplate.getForObject(any(String.class), any(Class.class))).thenThrow(new RuntimeException());

        int cost = needTextService.generateCost("shovel");

        assertEquals(0, cost);
    }

    /**
     * Test generating a description with a valid name and category
     */
    @Test
    public void testGenerateDescription() {
        when(mockRestTemplate.getForObject(any(String.class), any(Class.class))).thenReturn("A sturdy digging tool used for moving soil.");

        String description = needTextService.generateDescription("shovel", "tools");

        assertEquals("A sturdy digging tool used for moving soil.", description);
    }

    /**
     * Test generating a description when the API call fails
     */
    @Test
    public void testGenerateDescriptionException() {
        when(mockRestTemplate.getForObject(any(String.class), any(Class.class))).thenThrow(new RuntimeException());

        String description = needTextService.generateDescription("shovel", "tools");

        assertEquals("Error generating response", description);
    }

    /**
    * Test the default constructor creates a valid instance
    */
    @Test
    public void testDefaultConstructor() {
        NeedTextService service = new NeedTextService();

        assert(service != null);
    }
}