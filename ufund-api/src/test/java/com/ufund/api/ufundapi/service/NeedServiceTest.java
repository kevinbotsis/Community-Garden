package com.ufund.api.ufundapi.service;

import java.io.IOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static com.ufund.api.ufundapi.AssertHelpers.*;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.Priority;
import com.ufund.api.ufundapi.persistence.NeedDAO;
import com.ufund.api.ufundapi.persistence.NeedFileDAO;

/**
 * The unit tests for NeedService class
 *
 * @author Levi H.
 */
@Tag("Service-tier")
public class NeedServiceTest {

    private NeedService needService;
    private NeedDAO mockNeedDAO;

    private Need testNeed1;
    private Need testNeed2;

    /**
     * Set up needs and behaviors before each test
     * @throws IOException
     */
    @BeforeEach
    public void setUp() throws IOException {
        mockNeedDAO = mock(NeedDAO.class);

        testNeed1 = new Need(NeedFileDAO.nextID(), "Eggs", 10, 5, 0, "Food", "Description.", Priority.URGENT);
        testNeed2 = new Need(NeedFileDAO.nextID(), "Milk", 5, 3, 0, "Food", "Description.", Priority.HIGH);

        when(mockNeedDAO.findNeeds(Optional.of("Eggs"), Optional.empty())).thenReturn(new Need[] { testNeed1 });
        when(mockNeedDAO.findNeeds(Optional.of("Milk"), Optional.empty())).thenReturn(new Need[] { testNeed2 });
        when(mockNeedDAO.findNeeds(Optional.of("Unique Name"), Optional.empty())).thenReturn(new Need[] {});

        needService = new NeedService(mockNeedDAO);
    }

    /**
     * Test validating a need with a name that is too long returns an error
     * @throws Exception
     */
    @Test
    public void testValidateNeedNameTooLong() throws Exception {
        Need need = new Need(testNeed1.getID(), "Unique Name", 10, 5, 0, "Food", "Description.", Priority.URGENT);
        java.lang.reflect.Field field = Need.class.getDeclaredField("name");
        field.setAccessible(true);
        field.set(need, "abcdefghijklmnopqrstuvwxyz0123456789abcdefghijklmnopqrstuvwxyz0123456789");
        when(mockNeedDAO.findNeeds(any(), any())).thenReturn(new Need[] {});

        assertContains(needService.validateNeed(need), Need.ValidationStatus.INVALID_NAME_LONG.getMessage());
    }

    /**
     * Test validating a need with a null name returns an error
     * @throws Exception
     */
    @Test
    public void testValidateNeedNameTooShort() throws Exception {
        Need need = new Need(testNeed1.getID(), "Unique Name", 10, 5, 0, "Food", "Description.", Priority.URGENT);
        java.lang.reflect.Field field = Need.class.getDeclaredField("name");
        field.setAccessible(true);
        field.set(need, null);
        when(mockNeedDAO.findNeeds(any(), any())).thenReturn(new Need[] {});

        assertContains(needService.validateNeed(need), Need.ValidationStatus.INVALID_NAME_SHORT.getMessage());
    }

    /**
     * Test validating a need with a cost that is too low returns an error
     * @throws Exception
     */
    @Test
    public void testValidateNeedCostTooLow() throws Exception {
        Need need = new Need(testNeed1.getID(), "Unique Name", 10, 5, 0, "Food", "Description.", Priority.URGENT);
        java.lang.reflect.Field field = Need.class.getDeclaredField("cost");
        field.setAccessible(true);
        field.set(need, Need.MIN_COST - 1);
        when(mockNeedDAO.findNeeds(Optional.of("Unique Name"), Optional.empty())).thenReturn(new Need[] {});

        assertContains(needService.validateNeed(need), Need.ValidationStatus.INVALID_COST_LOW.getMessage());
    }

    /**
     * Test validating a need with a cost that is too high returns an error
     * @throws Exception
     */
    @Test
    public void testValidateNeedCostTooHigh() throws Exception {
        Need need = new Need(testNeed1.getID(), "Unique Name", 10, 5, 0, "Food", "Description.", Priority.URGENT);
        java.lang.reflect.Field field = Need.class.getDeclaredField("cost");
        field.setAccessible(true);
        field.set(need, Need.MAX_COST + 1);
        when(mockNeedDAO.findNeeds(Optional.of("Unique Name"), Optional.empty())).thenReturn(new Need[] {});

        assertContains(needService.validateNeed(need), Need.ValidationStatus.INVALID_COST_HIGH.getMessage());
    }

    /**
     * Test validating a need with a quantity_desired that is too low returns an error
     * @throws Exception
     */
    @Test
    public void testValidateNeedQuantityDesiredTooLow() throws Exception {
        Need need = new Need(testNeed1.getID(), "Unique Name", 10, 5, 0, "Food", "Description.", Priority.URGENT);
        java.lang.reflect.Field field = Need.class.getDeclaredField("quantity_desired");
        field.setAccessible(true);
        field.set(need, Need.MIN_QUANTITY_DESIRED - 1);
        when(mockNeedDAO.findNeeds(Optional.of("Unique Name"), Optional.empty())).thenReturn(new Need[] {});

        assertContains(needService.validateNeed(need), Need.ValidationStatus.INVALID_QUANTITY_DESIRED_LOW.getMessage());
    }

    /**
     * Test validating a need with a quantity_desired that is too high returns an error
     * @throws Exception
     */
    @Test
    public void testValidateNeedQuantityDesiredTooHigh() throws Exception {
        Need need = new Need(testNeed1.getID(), "Unique Name", 10, 5, 0, "Food", "Description.", Priority.URGENT);
        java.lang.reflect.Field field = Need.class.getDeclaredField("quantity_desired");
        field.setAccessible(true);
        field.set(need, Need.MAX_QUANTITY_DESIRED + 1);
        when(mockNeedDAO.findNeeds(Optional.of("Unique Name"), Optional.empty())).thenReturn(new Need[] {});

        assertContains(needService.validateNeed(need), Need.ValidationStatus.INVALID_QUANTITY_DESIRED_HIGH.getMessage());
    }

    /**
     * Test validating a need with a category that is too long returns an error
     * @throws Exception
     */
    @Test
    public void testValidateNeedCategoryTooLong() throws Exception {
        Need need = new Need(testNeed1.getID(), "Unique Name", 10, 5, 0, "Food", "Description.", Priority.URGENT);
        java.lang.reflect.Field field = Need.class.getDeclaredField("category");
        field.setAccessible(true);
        field.set(need, "abcdefghijklmnopqrstuvwxyz0123456789abcdefghijklmnopqrstuvwxyz0123456789");
        when(mockNeedDAO.findNeeds(Optional.of("Unique Name"), Optional.empty())).thenReturn(new Need[] {});

        assertContains(needService.validateNeed(need), Need.ValidationStatus.INVALID_CATEGORY_LONG.getMessage());
    }

    /**
     * Test validating a need with a description that is too long returns an error
     * @throws Exception
     */
    @Test
    public void testValidateNeedDescriptionTooLong() throws Exception {
        Need need = new Need(testNeed1.getID(), "Unique Name", 10, 5, 0, "Food", "Description.", Priority.URGENT);
        java.lang.reflect.Field field = Need.class.getDeclaredField("description");
        field.setAccessible(true);
        char[] chars = new char[Need.MAX_DESCRIPTION_CHARS + 1];
        java.util.Arrays.fill(chars, 'a');
        field.set(need, new String(chars));
        when(mockNeedDAO.findNeeds(Optional.of("Unique Name"), Optional.empty())).thenReturn(new Need[] {});

        assertContains(needService.validateNeed(need), Need.ValidationStatus.INVALID_DESCRIPTION_LONG.getMessage());
    }


    @Test
    public void testValidateNeedPriority() throws Exception {
        Need need = new Need(testNeed1.getID(), "Unique Name", 10, 5, 0, "Food", "Description.", Priority.URGENT);
        java.lang.reflect.Field field = Need.class.getDeclaredField("priority");
        field.setAccessible(true);
        field.set(need, null);
        when(mockNeedDAO.findNeeds(Optional.of("Unique Name"), Optional.empty())).thenReturn(new Need[] {});

        assertContains(needService.validateNeed(need), Need.ValidationStatus.INVALID_PRIORITY.getMessage());
    }

    @Test
    public void testGetDeletedNeeds() throws IOException {
        Need[] expectedNeeds = {new Need(1234, "TestNeed", 1000, 100, 0, "TestCategory", "TestDescription", Priority.URGENT)};
        when(mockNeedDAO.getDeletedNeeds()).thenReturn(expectedNeeds);

        Need[] resultNeeds = needService.getDeletedNeeds();

        assertArrayEquals(expectedNeeds, resultNeeds);
        verify(mockNeedDAO).getDeletedNeeds();
    }

    @Test
    public void testRestoreNeed() throws IOException {
        when(mockNeedDAO.restoreNeed(1234)).thenReturn(true);

        boolean result = needService.restoreNeed(1234L);

        assertTrue(result);
        verify(mockNeedDAO).restoreNeed(1234L);
    }

    @Test
    public void testGetNeeds() throws IOException{
        Need[] expectedNeeds= {testNeed1, testNeed2};
        when(mockNeedDAO.getNeeds()).thenReturn(expectedNeeds);

        Need[] result = needService.getNeeds();

        assertArrayEquals(expectedNeeds, result);
    }

    @Test
    public void testHardDeleteNeed() throws IOException{
        when(mockNeedDAO.hardDeleteNeed(testNeed1.getID())).thenReturn(true);

        boolean result =  needService.hardDeleteNeed(testNeed1.getID());

        assertTrue(result);
    }

    @Test
    public void testValidateNeedSameNameSameID() throws IOException {
        String[] result = needService.validateNeed(testNeed1);

        assertEquals(0, result.length);
    }

    @Test
    public void testValidateNeedDuplicateName() throws IOException {
        Need need = new Need(NeedFileDAO.nextID(), "Eggs", 10, 5, 0, "Food", "Description.", Priority.URGENT);
        when(mockNeedDAO.findNeeds(Optional.of("Eggs"), Optional.empty())).thenReturn(new Need[] { testNeed1 });

        String[] result = needService.validateNeed(need);

        assertTrue(result.length > 0);
        assertTrue(result[0].contains("already exists"));
    }

    @Test
    public void testValidateNeedDifferentName() throws IOException {
        Need need = new Need(NeedFileDAO.nextID(), "Eggs", 10, 5, 0, "Food", "Description.", Priority.URGENT);
        Need otherNeed = new Need(NeedFileDAO.nextID(), "Milk", 10, 5, 0, "Food", "Description.", Priority.URGENT);
        when(mockNeedDAO.findNeeds(Optional.of("Eggs"), Optional.empty())).thenReturn(new Need[] { otherNeed });

        String[] result = needService.validateNeed(need);

        assertEquals(0, result.length);
    }
}
