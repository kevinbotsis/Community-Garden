package com.ufund.api.ufundapi.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.ufund.api.ufundapi.AssertHelpers.*;
import com.ufund.api.ufundapi.persistence.NeedFileDAO;

/**
 * The unit test suite for the Need class
 *
 * * @author Sahil Bachu, Orion Mulgrew, Levi Haley
 */
@Tag("Model-tier")
public class NeedTest {
    private com.ufund.api.ufundapi.persistence.Snowflake needSnowflake = new com.ufund.api.ufundapi.persistence.Snowflake(com.ufund.api.ufundapi.persistence.NeedFileDAO.NEED_NODE_ID);


    @Test
    public void testCtorAndGetters() {
        // Setup
        long expected_id = needSnowflake.nextId();
        String expected_name = "Water Bottles";
        int expected_cost = 15;
        int expected_quantity_desired = 50;
        String expected_category = "Food & Drink";
        String expected_description = "Clean drinking water";
        Priority expexted_Priority = Priority.URGENT;

        // Invoke
        Need need = new Need(expected_id, expected_name, expected_cost, expected_quantity_desired, 0, expected_category, expected_description, expexted_Priority);

        // Analyze
        assertEquals(expected_id, need.getID());
        assertEquals(expected_name, need.getName());
        assertEquals(expected_cost, need.getCost());
        assertEquals(expected_quantity_desired, need.getQuantityDesired());
        assertEquals(expected_category, need.getCategory());
        assertEquals(expected_description, need.getDescription());
    }

    @Test
    public void testSetNameInvalid() {
        // Setup
        long id = needSnowflake.nextId();
        String name = "Water Bottles";
        int cost = 15;
        int quantity_desired = 50;
        String category = "Food & Drink";
        String description = "Clean drinking water";
        Priority priority = Priority.URGENT;
        Need need = new Need(id, name, cost, quantity_desired, 0, category, description, priority);

        // Invoke
        need.setName("");

        // Analyze
        assertEquals(Need.DEFAULT_STR, need.getName());
    }

    @Test
    public void testValidateCost() {
        // Setup
        int valid_cost = 500;
        int invalid_cost_low = -10;
        int invalid_cost_high = 2000000; // Greater than MAX_COST (1,000,000)

        // Invoke & Analyze
        assertEmpty(Need.validateCost(valid_cost));
        assertContains(Need.validateCost(invalid_cost_low), Need.ValidationStatus.INVALID_COST_LOW);
        assertContains(Need.validateCost(invalid_cost_high), Need.ValidationStatus.INVALID_COST_HIGH);
    }

    @Test
    public void testToString() {
        // Setup
        long id = needSnowflake.nextId();
        String name = "Water Bottles";
        int cost = 15;
        int quantity_desired = 50;
        String category = "Food & Drink";
        String description = "Clean drinking water";
        Priority priority = Priority.URGENT;


        // Note: quantity_desired is not part of the STRING_FORMAT in the Need class
        String expected_string = String.format(Need.STRING_FORMAT, id, name, cost, category, description, priority);
        Need need = new Need(id, name, cost, quantity_desired, 0, category, description, priority);

        // Invoke
        String actual_string = need.toString();

        // Analyze
        assertEquals(expected_string, actual_string);
    }

    @Test
    public void testNeedValidity() {
        // Setup
        long id = NeedFileDAO.nextID();
        String name = "Water Bottles";
        int cost = 15;
        int quantity_desired = 50;
        String category = "Food & Drink";
        String description = "Clean drinking water";
        Priority priority = Priority.URGENT;

        Need need = new Need(id, name, cost, quantity_desired, 0, category, description, priority);

        // Invoke & Analyze
        assertEmpty(Need.validateNeed(need, true));
    }

    @Test
    public void testNeedInvalidity() {
        // Setup
        long valid_id = needSnowflake.nextId();
        String valid_name = "Water Bottles";
        int valid_cost = 15;
        int valid_quantity_desired = 50;
        String valid_category = "Food & Drink";
        String valid_description = "Clean drinking water";
        Priority valid_priority = Priority.URGENT;

        String invalid_name = "";
        int invalid_cost = -10;
        int invalid_quantity_desired = -5;
        String invalid_category = "A".repeat(Need.MAX_CATEGORY_CHARS + 1);
        String invalid_description = "A".repeat(Need.MAX_DESCRIPTION_CHARS + 1);
        Priority invalid_priority = null;

        Need invalid_name_need = new Need(valid_id, valid_name, valid_cost, valid_quantity_desired, 0, valid_category, valid_description, valid_priority);
        Need invalid_cost_need = new Need(valid_id, valid_name, valid_cost, valid_quantity_desired, 0, valid_category, valid_description, valid_priority);
        Need invalid_quantity_desired_need = new Need(valid_id, valid_name, valid_cost, valid_quantity_desired, 0, valid_category, valid_description, valid_priority);
        Need invalid_category_need = new Need(valid_id, valid_name, valid_cost, valid_quantity_desired, 0, valid_category, valid_description, valid_priority);
        Need invalid_description_need = new Need(valid_id, valid_name, valid_cost, valid_quantity_desired, 0, valid_category, valid_description, valid_priority);
        Need invalid_priority_need = new Need(valid_id, valid_name, valid_cost, valid_quantity_desired, 0, valid_category, valid_description, invalid_priority);


        try {
            java.lang.reflect.Field nameField = Need.class.getDeclaredField("name");
            nameField.setAccessible(true);
            nameField.set(invalid_name_need, invalid_name);

            java.lang.reflect.Field costField = Need.class.getDeclaredField("cost");
            costField.setAccessible(true);
            costField.set(invalid_cost_need, invalid_cost);

            java.lang.reflect.Field quantity_desiredField = Need.class.getDeclaredField("quantity_desired");
            quantity_desiredField.setAccessible(true);
            quantity_desiredField.set(invalid_quantity_desired_need, invalid_quantity_desired);

            java.lang.reflect.Field categoryField = Need.class.getDeclaredField("category");
            categoryField.setAccessible(true);
            categoryField.set(invalid_category_need, invalid_category);

            java.lang.reflect.Field descriptionField = Need.class.getDeclaredField("description");
            descriptionField.setAccessible(true);
            descriptionField.set(invalid_description_need, invalid_description);

            java.lang.reflect.Field priorityField = Need.class.getDeclaredField("priority");
            priorityField.setAccessible(true);
            priorityField.set(invalid_priority_need, invalid_priority);
        } catch (Exception e) {
            e.printStackTrace();
        }


        // Invoke & Analyze
        assertNotEmpty(Need.validateNeed(invalid_name_need, true));
        assertNotEmpty(Need.validateNeed(invalid_cost_need, true));
        assertNotEmpty(Need.validateNeed(invalid_quantity_desired_need, true));
        assertNotEmpty(Need.validateNeed(invalid_category_need, true));
        assertNotEmpty(Need.validateNeed(invalid_description_need, true));
        assertNotEmpty(Need.validateNeed(invalid_priority_need, true));
    }
    
    @Test
    public void testEquals() {
        // Setup
        long expected_id = needSnowflake.nextId();
        String expected_name = "Water Bottles";
        int expected_cost = 15;
        int expected_quantity_desired = 50;
        String expected_category = "Food & Drink";
        String expected_description = "Clean drinking water";
        Priority expected_Priority = Priority.URGENT;

        // Invoke
        Need need = new Need(expected_id, expected_name, expected_cost, expected_quantity_desired, 0, expected_category, expected_description, expected_Priority);

        // A need should always be equal to itself.
        assertEquals(need, need);
    }

    @Test
    public void testMoreValidation() {
        assertTrue(Need.validateID(0).contains(Need.ValidationStatus.INVALID_ID));
        assertContains(Need.validateName("A".repeat(Need.MAX_NAME_CHARS + 1)), Need.ValidationStatus.INVALID_NAME_LONG);
        assertContains(Need.validateQuantityDesired(Need.MAX_QUANTITY_DESIRED + 1), Need.ValidationStatus.INVALID_QUANTITY_DESIRED_HIGH);
        assertContains(Need.validateCategory("A".repeat(Need.MAX_CATEGORY_CHARS + 1)), Need.ValidationStatus.INVALID_CATEGORY_LONG);
        assertContains(Need.validateDescription("A".repeat(Need.MAX_DESCRIPTION_CHARS + 1)), Need.ValidationStatus.INVALID_DESCRIPTION_LONG);
        assertEmpty(Need.validateCategory(null));
        assertEmpty(Need.validateDescription(null));
    }

    @Test
    public void testTimestampsAndIsValid() {
        long id = NeedFileDAO.nextID();
        Need need = new Need(id, "Valid Need", 10, 10, 0, "Cat", "Desc", Priority.MEDIUM);
        
        assertEquals(true, need.isValid());
        assertEquals(true, need.getCreationTimestamp() > 0);
        assertEquals(true, need.getLastUpdateTimestamp() > 0);
    }

    @Test
    public void testDeepEquals() {
        long testId = needSnowflake.nextId();
        Need need1 = new Need(testId, "Water", 15, 50, 0, "Drink", "Clean water", Priority.HIGH);
        Need need2 = new Need(testId, "Water", 15, 50, 0, "Drink", "Clean water", Priority.HIGH);
        Need needDifferent = new Need(testId, "Fire", 15, 50, 0, "Drink", "Clean water", Priority.HIGH);
        Object notNeed = new Object();
        
        assertEquals(true, need1.equals(need2, true));
        assertEquals(false, need1.equals(needDifferent, true));
        assertEquals(false, need1.equals(notNeed));
    }

    @Test
    public void testDeepEqualsMore() {
        long id = needSnowflake.nextId();
        Need need1 = new Need(id, "Water", 15, 50, 0, "Drink", "Clean water", Priority.HIGH);
        
        Need diffCost = new Need(id, "Water", 10, 50, 0, "Drink", "Clean water", Priority.HIGH);
        assertEquals(false, need1.equals(diffCost, true));

        Need diffQuan = new Need(id, "Water", 15, 60, 0, "Drink", "Clean water", Priority.HIGH);
        assertEquals(false, need1.equals(diffQuan, true));

        Need diffCat = new Need(id, "Water", 15, 50, 0, "Eats", "Clean water", Priority.HIGH);
        assertEquals(false, need1.equals(diffCat, true));

        Need diffDesc = new Need(id, "Water", 15, 50, 0, "Drink", "Dirty water", Priority.HIGH);
        assertEquals(false, need1.equals(diffDesc, true));
        
        Need diffId = new Need(needSnowflake.nextId(), "Water", 15, 50, 0, "Drink", "Clean water", Priority.HIGH);
        assertEquals(false, need1.equals(diffId, false));

        Need diffPrio = new Need(id, "Water", 15, 50, 0, "Drink", "Clean water", Priority.URGENT);
        assertEquals(false, need1.equals(diffPrio, true));
    }

    @Test
    public void testIsValidFalse() {
        Need badNeed = new Need(99L, "Bad", 0, 0, 0, "", "", null);
        assertEquals(false, badNeed.isValid());
    }

    @Test
    public void testIsDeleted() {
        long id = needSnowflake.nextId();
        Need need = new Need(id, "Canned Beans", 15, 50, 0, "Food", "Beans", Priority.LOW);
        assertEquals(false, need.getIsDeleted());
        need.setIsDeleted(true);
        assertEquals(true, need.getIsDeleted());
    }

  
    @Test
    public void testValidateNeedInvalidQuantityMet() {
        Need need = new Need(NeedFileDAO.nextID(), "Water Bottles", 15, 50, 0, "Food & Drink", "Clean drinking water", Priority.URGENT);

        try {
            java.lang.reflect.Field quantityMetField = Need.class.getDeclaredField("quantity_met");
            quantityMetField.setAccessible(true);
            quantityMetField.set(need, -1);
        } catch (Exception e) {
            e.printStackTrace();
        }

        assertTrue(Need.validateNeed(need, false).contains(Need.ValidationStatus.INVALID_QUANTITY_MET_LOW));
    }

    @Test
    public void testValidateQuantityMetHigh() {
        assertTrue(Need.validateQuantityMet(Need.MAX_QUANTITY_MET + 1).contains(Need.ValidationStatus.INVALID_QUANTITY_MET_HIGH));
    }

    @Test
    public void testIncreaseQuantityMet(){
        Need need = new Need(NeedFileDAO.nextID(), "Water Bottles", 15, 50, 0, "Drink", "Clean drinking water", Priority.URGENT);
        need.increaseQuantityMet(5);

        assertEquals(5, need.getQuantityMet());
    }

    @Test
    public void testSetQuantityMetInvalid() {
        Need need = new Need(NeedFileDAO.nextID(), "Water Bottles", 15, 50, 0, "Food & Drink", "Clean drinking water", Priority.URGENT);
        need.setQuantityMet(-1);

        assertEquals(-1, need.getQuantityMet());
    }

    @Test
    public void testDeepEqualsDifferentDesired(){
        long id = needSnowflake.nextId();
        Need need1 = new Need(id, "Water", 15, 50, 0, "Drink", "Clean water", Priority.HIGH);
        Need need2 = new Need(id, "Water", 15, 50, 5, "Drink", "Clean water", Priority.HIGH);

        assertEquals(false, need1.equals(need2, true));
    }

    @Test
    public void testDeepEqualsDifferentIDs(){
        Need need1 = new Need(1L, "Water", 15, 50, 0, "Drink", "Clean water", Priority.HIGH);
        Need need2 = new Need(2L, "Water", 15, 50, 5, "Drink", "Clean water", Priority.HIGH);

        assertEquals(false, need1.equals(need2, true));
    }
}
