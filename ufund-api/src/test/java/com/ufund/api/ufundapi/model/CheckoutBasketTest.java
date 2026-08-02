package com.ufund.api.ufundapi.model;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.ufund.api.ufundapi.model.CheckoutBasket.CheckoutNeed;
import com.ufund.api.ufundapi.persistence.NeedFileDAO;
import com.ufund.api.ufundapi.persistence.Snowflake;
import com.ufund.api.ufundapi.persistence.UserFileDAO;

@Tag("Model-tier")
public class CheckoutBasketTest {

    private Snowflake userSnowflake = new Snowflake(UserFileDAO.USER_NODE_ID);
    private Snowflake needSnowflake = new Snowflake(NeedFileDAO.NEED_NODE_ID);

    @Test
    public void testCtorAndGetters() {
        long userId = userSnowflake.nextId();
        long[] needIds = {
            needSnowflake.nextId(),
            needSnowflake.nextId()
        };
        int[] quantities = {2, 5};

        CheckoutBasket basket = new CheckoutBasket(userId, needIds, quantities);

        assertEquals(userId, basket.getUserID());
        assertEquals(String.valueOf(userId), basket.getUserIDAsString());
        assertArrayEquals(needIds, basket.getNeedIDs());
        
        String[] expectedNeedIdsStr = {String.valueOf(needIds[0]), String.valueOf(needIds[1])};
        assertArrayEquals(expectedNeedIdsStr, basket.getNeedIDsAsStrings());
    }

    @Test
    public void testCopyConstructor() {
        long userId = userSnowflake.nextId();
        long[] needIds = {needSnowflake.nextId()};
        int[] quantities = {3};

        CheckoutBasket original = new CheckoutBasket(userId, needIds, quantities);
        CheckoutBasket copy = new CheckoutBasket(original);
        CheckoutBasket updatedUserCopy = new CheckoutBasket(userId + 1, original);

        assertEquals(userId, copy.getUserID());
        assertArrayEquals(needIds, copy.getNeedIDs());
        
        assertEquals(userId + 1, updatedUserCopy.getUserID());
        assertArrayEquals(needIds, updatedUserCopy.getNeedIDs());
    }

    @Test
    public void testValidateUserID() {
        long validUserId = userSnowflake.nextId();
        long invalidUserId = needSnowflake.nextId(); // Wrong node ID
        long zeroUserId = 0;

        assertEquals(CheckoutBasket.ValidationStatus.VALID, CheckoutBasket.validateUserID(validUserId));
        assertEquals(CheckoutBasket.ValidationStatus.INVALID_USER_ID, CheckoutBasket.validateUserID(invalidUserId));
        assertEquals(CheckoutBasket.ValidationStatus.INVALID_USER_ID, CheckoutBasket.validateUserID(zeroUserId));
    }

    @Test
    public void testValidateNeedIDs() {
        long validNeedId = needSnowflake.nextId();
        long invalidNeedId = userSnowflake.nextId(); // Wrong node ID

        assertEquals(CheckoutBasket.ValidationStatus.VALID, CheckoutBasket.validateNeedIDs(new long[]{validNeedId}));
        assertEquals(CheckoutBasket.ValidationStatus.INVALID_NEED_ID, CheckoutBasket.validateNeedIDs(new long[]{validNeedId, invalidNeedId}));
        assertEquals(CheckoutBasket.ValidationStatus.INVALID_NEED_ID, CheckoutBasket.validateNeedIDs(null));
    }

    @Test
    public void testValidateQuantities() {
        assertEquals(CheckoutBasket.ValidationStatus.VALID, CheckoutBasket.validateQuantities(new int[]{1, 5, CheckoutBasket.MAX_QUANTITY}));
        assertEquals(CheckoutBasket.ValidationStatus.INVALID_QUANTITY_LOW, CheckoutBasket.validateQuantities(new int[]{1, CheckoutBasket.MIN_QUANTITY - 1}));
        assertEquals(CheckoutBasket.ValidationStatus.INVALID_QUANTITY_HIGH, CheckoutBasket.validateQuantities(new int[]{1, CheckoutBasket.MAX_QUANTITY + 1}));
        assertEquals(CheckoutBasket.ValidationStatus.INVALID_QUANTITY_LOW, CheckoutBasket.validateQuantities(null));
    }

    @Test
    public void testValidateCheckoutBasket() {
        long userId = userSnowflake.nextId();
        long needId = needSnowflake.nextId();
        
        CheckoutBasket validBasket = new CheckoutBasket(userId, new long[]{needId}, new int[]{2});
        assertEquals(CheckoutBasket.ValidationStatus.VALID, CheckoutBasket.validateCheckoutBasket(validBasket));
        assertTrue(validBasket.isValid());

        CheckoutBasket invalidUserBasket = new CheckoutBasket(0, new long[]{needId}, new int[]{2});
        assertEquals(CheckoutBasket.ValidationStatus.INVALID_USER_ID, CheckoutBasket.validateCheckoutBasket(invalidUserBasket));
        assertFalse(invalidUserBasket.isValid());

        CheckoutBasket invalidNeedBasket = new CheckoutBasket(userId, new long[]{0}, new int[]{2});
        assertEquals(CheckoutBasket.ValidationStatus.INVALID_NEED_ID, CheckoutBasket.validateCheckoutBasket(invalidNeedBasket));

        CheckoutBasket invalidQuanityBasket = new CheckoutBasket(userId, new long[]{needId}, new int[]{0});
        assertEquals(CheckoutBasket.ValidationStatus.INVALID_QUANTITY_LOW, CheckoutBasket.validateCheckoutBasket(invalidQuanityBasket));
    }

    @Test
    public void testGetSetCheckoutNeeds() {
        long userId = userSnowflake.nextId();
        CheckoutBasket basket = new CheckoutBasket(userId, new long[0], new int[0]);

        long needId1 = needSnowflake.nextId();
        long needId2 = needSnowflake.nextId();

        CheckoutNeed[] needs = {
            new CheckoutNeed(needId1, 2),
            new CheckoutNeed(needId2, 3)
        };

        basket.setCheckoutNeeds(needs);

        CheckoutNeed[] retrieved = basket.getCheckoutNeeds();
        assertEquals(2, retrieved.length);
        assertEquals(needId1, retrieved[0].need_id);
        assertEquals(2, retrieved[0].quantity);
        assertEquals(needId2, retrieved[1].need_id);
        assertEquals(3, retrieved[1].quantity);
    }

    @Test
    public void testAddCheckoutNeed() {
        long userId = userSnowflake.nextId();
        long needId1 = needSnowflake.nextId();
        CheckoutBasket basket = new CheckoutBasket(userId, new long[]{needId1}, new int[]{1});

        long needId2 = needSnowflake.nextId();
        basket.addCheckoutNeed(new CheckoutNeed(needId2, 5));

        CheckoutNeed[] needs = basket.getCheckoutNeeds();
        assertEquals(2, needs.length);
        assertEquals(needId1, needs[0].need_id);
        assertEquals(1, needs[0].quantity);
        assertEquals(needId2, needs[1].need_id);
        assertEquals(5, needs[1].quantity);
    }

    @Test
    public void testRemoveCheckoutNeed() {
        long userId = userSnowflake.nextId();
        long needId1 = needSnowflake.nextId();
        long needId2 = needSnowflake.nextId();
        CheckoutBasket basket = new CheckoutBasket(userId, new long[]{needId1, needId2}, new int[]{1, 2});

        basket.removeCheckoutNeed(0);

        CheckoutNeed[] needs = basket.getCheckoutNeeds();
        assertEquals(1, needs.length);
        assertEquals(needId2, needs[0].need_id);
        assertEquals(2, needs[0].quantity);
        
        assertThrows(IndexOutOfBoundsException.class, () -> basket.removeCheckoutNeed(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> basket.removeCheckoutNeed(1));
    }

    @Test
    public void testEqual() {
        long userId1 = userSnowflake.nextId();
        long userId2 = userSnowflake.nextId();
        
        CheckoutBasket basket1 = new CheckoutBasket(userId1, new long[0], new int[0]);
        CheckoutBasket basket2 = new CheckoutBasket(userId1, new long[0], new int[0]);
        CheckoutBasket basket3 = new CheckoutBasket(userId2, new long[0], new int[0]);

        assertTrue(basket1.equal(basket2));
        assertTrue(CheckoutBasket.isEqual(basket1, basket2));
        assertFalse(basket1.equal(basket3));
    }

    @Test
    public void testToString() {
        long userId = userSnowflake.nextId();
        long needId = needSnowflake.nextId();
        long[] needIds = {needId};
        int[] quantities = {5};
        
        CheckoutBasket basket = new CheckoutBasket(userId, needIds, quantities);
        String expected = String.format(CheckoutBasket.STRING_FORMAT, userId, needIds, quantities);
        
        assertEquals(expected, basket.toString());
    }

    @Test
    public void testAddCheckoutNeedAlreadyExists(){
        long userId = userSnowflake.nextId();
        long needId = needSnowflake.nextId();
        CheckoutBasket basket = new CheckoutBasket(userId, new long[]{needId}, new int[]{1});

        basket.addCheckoutNeed(new CheckoutNeed(needId, 3));

        assertEquals(4, basket.getCheckoutNeeds()[0].quantity);
    }
}