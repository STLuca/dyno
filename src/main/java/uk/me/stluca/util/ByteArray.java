package uk.me.stluca.util;

public class ByteArray {

    public static void writeInt(byte[] bytes, int offset, int value) {
        bytes[offset]     = (byte) value;
        bytes[offset + 1] = (byte) (value >> 8);
        bytes[offset + 2] = (byte) (value >> 16);
        bytes[offset + 3] = (byte) (value >> 24);
    }

    public static int readInt(byte[] bytes, int offset) {
        return  (bytes[offset + 0] & 0xFF) << 0 |
                (bytes[offset + 1] & 0xFF) << 8 |
                (bytes[offset + 2] & 0xFF) << 16 |
                (bytes[offset + 3] & 0xFF) << 24;
    }
}
