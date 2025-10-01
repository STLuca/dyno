package org.example;

public class Util {

    public static void write(byte[] bytes, int offset, int value) {
        bytes[offset]     = (byte) value;
        bytes[offset + 1] = (byte) (value >> 8);
        bytes[offset + 2] = (byte) (value >> 16);
        bytes[offset + 3] = (byte) (value >> 24);
    }

    public static int read(byte[] bytes, int offset) {
        return  (bytes[offset + 0] & 0xFF) << 0 |
                (bytes[offset + 1] & 0xFF) << 8 |
                (bytes[offset + 2] & 0xFF) << 16 |
                (bytes[offset + 3] & 0xFF) << 24;
    }

    public static int writeUTF8(byte[] bytes, int offset, int codePoint) {
        if (codePoint < 0x80) {
            // 1-byte sequence (0xxxxxxx)
            bytes[offset] = (byte) codePoint;
            return 1;
        } else if (codePoint < 0x800) {
            // 2-byte sequence (110xxxxx 10xxxxxx)
            bytes[offset] = (byte) codePoint;
            bytes[offset + 1] = (byte) (codePoint << 8);
            return 2;
        } else if (codePoint < 0x10000) {
            // 3-byte sequence (1110xxxx 10xxxxxx 10xxxxxx)
            bytes[offset] = (byte) codePoint;
            bytes[offset + 1] = (byte) (codePoint << 8);
            bytes[offset + 2] = (byte) (codePoint << 16);
            return 3;
        } else if (codePoint <= 0x10FFFF) {
            // 4-byte sequence (11110xxx 10xxxxxx 10xxxxxx 10xxxxxx)
            bytes[offset] = (byte) codePoint;
            bytes[offset + 1] = (byte) (codePoint << 8);
            bytes[offset + 2] = (byte) (codePoint << 16);
            bytes[offset + 3] = (byte) (codePoint << 24);
            return 4;
        } else {
            throw new IllegalArgumentException("Invalid Unicode code point: " + codePoint);
        }
    }

}
