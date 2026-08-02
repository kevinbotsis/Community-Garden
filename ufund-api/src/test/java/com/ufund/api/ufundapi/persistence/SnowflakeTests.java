package com.ufund.api.ufundapi.persistence;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.ufund.api.ufundapi.AssertHelpers.*;

@Tag("persistence-tier")
public class SnowflakeTests {
    private Snowflake idGen;

    @BeforeEach
    public void setUp() {
        idGen = new Snowflake();
    }

    @Test
    public void testIllegalNodeId() {
        // I can't access the Snowflake.maxNodeId, so I had to replicate it.
        final int minNodeId = 0;
        assertThrows(IllegalArgumentException.class, () -> new Snowflake(minNodeId - 1));
        assertThrows(IllegalArgumentException.class, () -> new Snowflake(Snowflake.maxNodeId + 1));
        
        // Ensure all other valid IDs do not throw.
        for (int i = minNodeId; i <= Snowflake.maxNodeId; i++)
        {
            int id = i;
            assertDoesNotThrow(() -> new Snowflake(id));
        }
    }

    @Test
    public void testParseParity() {
        // Ensure that whatever the value of getTimestamp() and the others,
        // they are always equal to parse().

        final int testCount = 1000;
        for (int i = 0; i < testCount; i++) {
            long id = idGen.nextId();
            long[] parts = Snowflake.parse(id);

            assertEquals(parts[0], Snowflake.getTimestamp(id));
            assertEquals(parts[1], Snowflake.getNodeID(id));
            assertEquals(parts[2], Snowflake.getSequence(id));
        }
    }

    @Test
    public void testTimestamp() {
        // Ensure that the timestamp is *roughly* correct.
        // Assumes that each test takes less than 1000 milliseconds.
        // Very likely to be true.

        final int testCount = 1000;
        final int toleranceMilli = 1000;
        for (int i = 0; i < testCount; i++) {
            long expected = Instant.now().toEpochMilli();

            long id = idGen.nextId();
            long actual = Snowflake.getTimestamp(id);

            assertSimilar(expected, actual, toleranceMilli);
        }
    }

    @Test
    public void testNodeId() {
        // The node ID should always be equal to what we set it to.
        final int testCount = 1000;

        // I can't access the Snowflake.maxNodeId, so I had to replicate it.
        final int minNodeId = 0, maxNodeId = 1023;
        for (int i = minNodeId; i <= maxNodeId; i++) {
            int nodeId = i;
            
            Snowflake specialIdGen = new Snowflake(nodeId);
            for (int j = 0; j < testCount; j++) {
                long id = specialIdGen.nextId();
                assertEquals(nodeId, Snowflake.getNodeID(id));
            }
        }
    }

    @Test
    public void testSequence() {
        // It's probably too timing-specific to track exactly
        // what sequence # we'll be, but we know for a fact that
        // it *must* either increment by exactly one or reset to
        // zero and have a greater timestamp.

        final int testCount = 10_000;
        long lastTimestamp = 0, lastSequence = 0;
        for (int i = 0; i < testCount; i++) {
            long id = idGen.nextId();
            
            long timestamp = Snowflake.getTimestamp(id);
            long sequence = Snowflake.getSequence(id);

            if (sequence == 0) {
                assertTrue(timestamp > lastTimestamp);
            } else {
                assertTrue(timestamp == lastTimestamp);
                long diff = sequence - lastSequence;
                assertTrue(diff == 1);
            }

            lastTimestamp = timestamp;
            lastSequence = sequence;
        }
    }

    @Test
    public void testToString() {
        String expected_snow_str = "Snowflake Settings [EPOCH_BITS=" + Snowflake.EPOCH_BITS + ", NODE_ID_BITS=" + Snowflake.NODE_ID_BITS
                + ", SEQUENCE_BITS=" + Snowflake.SEQUENCE_BITS + ", CUSTOM_EPOCH=" + Snowflake.DEFAULT_EPOCH
                + ", NodeId=" + idGen.getNodeId() + "]";

        String actual_snow_str = idGen.toString();
        
        assertNotNull(actual_snow_str);
        assertEquals(expected_snow_str, actual_snow_str);
    }
}
