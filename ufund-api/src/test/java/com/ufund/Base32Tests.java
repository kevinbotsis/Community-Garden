package com.ufund;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * The unit test suite for the Base32 encoder and decoder tools.
 * 
 * @author Kyle G.
 */
@Tag("Helpers")
public class Base32Tests {
    private Base32.Encoder encoder;
    private Base32.Decoder decoder;

    @BeforeEach
    public void setupEncoders() {
        encoder = Base32.getEncoder();
        decoder = Base32.getDecoder();
    }

    @Test
    public void testEncoderExamples() {
        // Hard-code a few comprehensive conversion examples.
        assertEquals("JBSWY3DPFQQFO33SNRSCC===", encoder.encode("Hello, World!".getBytes()));
        assertEquals("ORUGS4ZANFZSAYJAORSXG5BO", encoder.encode("this is a test.".getBytes()));
    }

    @Test
    public void testEncoderDecoderParity() {
        // Generate a bunch of random test inputs.
        // The decoding of the encoding of an input should equal that same input
        // (e.g., the operations are inverses).

        Random rand = new Random();
        for (int i = 0; i < 1000; i++) {
            int bytes = rand.nextInt(16, 64);
            byte[] data = new byte[bytes];
            rand.nextBytes(data);

            assertArrayEquals(data, decoder.decode(encoder.encode(data)));
        }
    }
}
