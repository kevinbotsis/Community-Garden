package com.ufund;

/**
 * Base32 encoder/decoder class.
 * 
 * This encoder has been written to mimic the code layout of the Base64 class.
 * I've heard this is also implemented in the apache commons-codec library, but
 * that's an extra dependency that I don't feel like getting permission for.
 * 
 * @author Kyle G.
 */
public final class Base32 {
    public static Encoder getEncoder() { return new Encoder(); }
    public static Decoder getDecoder() { return new Decoder(); }

    public static class Encoder {
        private Encoder() { }

        public String encode(byte[] src) {
            int charCount = (int)Math.ceil(src.length / 5.0) * 8;
            char[] result = new char[charCount];

            int nextChar = 0, bitsRemaining = 5;
            int arrayIndex = 0;
            for (byte signedb : src) {
                int b = Byte.toUnsignedInt(signedb); // Bytes are signed in Java. Not annoying at all!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!

                nextChar = (int)(nextChar | (b >> (8 - bitsRemaining)));
                result[arrayIndex++] = valueToChar(nextChar);

                if (bitsRemaining < 4) {
                    nextChar = (int)((b >> (3 - bitsRemaining)) & 0b00011111);
                    result[arrayIndex++] = valueToChar(nextChar);
                    bitsRemaining += 5;
                }

                bitsRemaining -= 3;
                nextChar = (int)((b << bitsRemaining) & 0b00011111);
            }

            // If we didn't end up with a full char.
            if (arrayIndex != charCount) {
                result[arrayIndex++] = valueToChar(nextChar);
                while (arrayIndex != charCount) result[arrayIndex++] = '='; // Padding
            }

            return new String(result);
        }

        private static char valueToChar(int b) {
            if (b < 26) return (char)(b + 65);
            else if (b < 32) return (char)(b + 24); // Why is '1' not a valid b32 character? Similarity to I? Weird.
            else throw new Error("Invalid base32 value " + (int)b + "."); // Should never happen.
        }
    }
    public static class Decoder {
        private Decoder() { }

        public byte[] decode(String src) {
            int padding = src.indexOf('=');
            if (padding != -1) src = src.substring(0, padding);

            int byteCount = src.length() * 5 / 8;
            byte[] result = new byte[byteCount];

            byte curByte = 0, bitsRemaining = 8;
            int mask, arrayIndex = 0;

            for (char c : src.toCharArray()) {
                int cValue = charToValue(c);

                if (bitsRemaining > 5) {
                    mask = cValue << (bitsRemaining - 5);
                    curByte = (byte)(curByte | mask);
                    bitsRemaining -= 5;
                } else {
                    mask = cValue >> (5 - bitsRemaining);
                    curByte = (byte)(curByte | mask);
                    result[arrayIndex++] = curByte;
                    curByte = (byte)(cValue << (3 + bitsRemaining));
                    bitsRemaining += 3;
                }
            }

            // If we didn't end up with a full byte.
            if (arrayIndex != byteCount) {
                result[arrayIndex++] = curByte;
            }

            return result;
        }

        private static int charToValue(char c) {
            if (c < 91 && c > 64) return c - 65;       // 65.. 90 == uppercase letters
            else if (c < 56 && c > 49) return c - 24;  // 50.. 55 == numbers 2-7
            else if (c < 123 && c > 96) return c - 97; // 97..122 == lowercase letters
            else throw new Error("Invalid base32 char '" + c + "'."); // Should never happen.
        }
    }
}
