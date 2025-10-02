package uk.me.stluca.bytes;

import uk.me.stluca.core.Dyno;
import uk.me.stluca.core.ReadPointer;
import uk.me.stluca.core.WritePointer;
import uk.me.stluca.util.ByteArray;

import java.nio.charset.StandardCharsets;

/*
Structure
    Entry:   nameLength | nameBytes | valueType | valueStuff
    Element:                          valueType | valueStuff

    values
        object: length
        array: length
        string: length | bytes
        boolean: value
        long: bytes
        double: bytes
*/
public class OrderedBytesDyno implements Dyno {

    byte[] bytes;

    OrderedBytesDyno() {}

    public static OrderedBytesDyno empty() {
        OrderedBytesDyno dyno = new OrderedBytesDyno();
        dyno.bytes = new byte[INITIAL_SIZE];
        dyno.bytes[0] = TYPE_NONE;
        return dyno;
    }

    public static OrderedBytesDyno nullValue() {
        OrderedBytesDyno dyno = new OrderedBytesDyno();
        dyno.bytes = new byte[] { TYPE_NULL };
        return dyno;
    }

    @Override
    public ReadPointer readPointer() {
        return new OrderedBytesDynoReadPointer(this, 0);
    }

    @Override
    public WritePointer writePointer() {
        return new OrderedBytesDynoWritePointer(this);
    }

    void resizeCheck(int address, int bytesNeeded) {
        if (address + bytesNeeded < bytes.length) {
            return;
        }
        if (bytes.length == MAX_SIZE) {
            throw new RuntimeException();
        }
        byte[] newBytes = new byte[bytes.length * 2];
        System.arraycopy(bytes, 0, newBytes, 0, bytes.length);
        this.bytes = newBytes;
    }

    Type type(int address) {
        return switch (bytes[address + VALUE_TYPE_OFFSET]) {
            case TYPE_NONE -> Type.NONE;
            case TYPE_OBJECT -> Type.OBJECT;
            case TYPE_ARRAY -> Type.ARRAY;
            case TYPE_STRING -> Type.STRING;
            case TYPE_BOOLEAN -> Type.BOOLEAN;
            case TYPE_LONG -> Type.LONG;
            case TYPE_DOUBLE -> Type.DOUBLE;
            case TYPE_NULL -> Type.NULL;
            default -> throw new IllegalArgumentException();
        };
    }

    // OBJECT

    int readObjectLength(int objectAddress) {
        return ByteArray.readInt(bytes, objectAddress + OBJECT_LENGTH_OFFSET);
    }

    byte readObjectDepth(int objectAddress) {
        return bytes[objectAddress + OBJECT_DEPTH_OFFSET];
    }

    int readObjectFirstEntry(int objectAddress) {
        return objectAddress + OBJECT_SIZE;
    }

    int writeValueObject(int objectAddress) {
        resizeCheck(objectAddress, OBJECT_SIZE);
        bytes[objectAddress + VALUE_TYPE_OFFSET] = TYPE_OBJECT;
        bytes[objectAddress + OBJECT_LENGTH_OFFSET] = 0;
        return objectAddress + OBJECT_SIZE;
    }

    void writeObjectDepth(int objectAddress, byte depth) {
        bytes[objectAddress + OBJECT_DEPTH_OFFSET] = depth;
    }

    void incrementObjectCount(int objectAddress) {
        int prevCount = ByteArray.readInt(bytes, objectAddress + OBJECT_LENGTH_OFFSET);
        ByteArray.writeInt(bytes, objectAddress + OBJECT_LENGTH_OFFSET, prevCount + 1);
    }

    // ARRAY

    int readArrayLength(int arrayAddress) {
        return ByteArray.readInt(bytes, arrayAddress + ARRAY_LENGTH_OFFSET);
    }

    int readArrayFirstElement(int arrayAddress) {
        return arrayAddress + ARRAY_SIZE;
    }

    int writeArrayValue(int arrayAddress) {
        resizeCheck(arrayAddress, ARRAY_SIZE);
        bytes[arrayAddress + VALUE_TYPE_OFFSET] = TYPE_ARRAY;
        bytes[arrayAddress + ARRAY_LENGTH_OFFSET] = 0;
        return arrayAddress + ARRAY_SIZE;
    }

    void writeArrayDepth(int arrayDepth, byte depth) {
        bytes[arrayDepth + ARRAY_DEPTH_OFFSET] = depth;
    }

    void incrementArrayCount(int arrayAddress) {
        int prevCount = ByteArray.readInt(bytes, arrayAddress + ARRAY_LENGTH_OFFSET);
        ByteArray.writeInt(bytes, arrayAddress + ARRAY_LENGTH_OFFSET, prevCount + 1);
    }

    // ENTRY

    int writeEntry(int entryAddress, byte[] chars, int offset, int length) {
        if (length > Byte.MAX_VALUE || length <= 0) {
            throw new IllegalArgumentException();
        }
        resizeCheck(entryAddress, length + ENTRY_METADATA_SIZE + NAME_SIZE);
        int nameAddress = entryAddress + ENTRY_METADATA_SIZE;
        bytes[nameAddress + NAME_LENGTH_OFFSET] = (byte) length;
        int nameValueAddress = nameAddress + NAME_SIZE;
        System.arraycopy(chars, offset, bytes, nameValueAddress, length);
        return nameValueAddress + length;
    }

    int writeEntry(int entryAddress, String name) {
        return writeEntry(entryAddress, name.getBytes(StandardCharsets.UTF_8), 0, name.length());
    }

    int readEntryValueAddress(int entryAddress) {
        byte entryNameSize = bytes[entryAddress + ENTRY_METADATA_SIZE + NAME_LENGTH_OFFSET];
        return entryAddress + ENTRY_METADATA_SIZE + NAME_SIZE + entryNameSize;
    }

    int readNextEntryAddress(int entryAddress) {
        byte nameSize = bytes[entryAddress + NAME_LENGTH_OFFSET];
        int valueAddress = entryAddress + NAME_SIZE + nameSize;
        switch (type(valueAddress)) {
            case BOOLEAN -> {
                return valueAddress + BOOLEAN_SIZE;
            }
            case LONG -> {
                return valueAddress + LONG_SIZE;
            }
            case DOUBLE -> {
                return valueAddress + DOUBLE_SIZE;
            }
            case STRING -> {
                int stringLength = ByteArray.readInt(bytes, valueAddress + STRING_LENGTH_OFFSET);
                return valueAddress + STRING_SIZE + stringLength;
            }
            case NULL -> {
                return valueAddress + NULL_SIZE;
            }
            case OBJECT -> {
                int objectLength = ByteArray.readInt(bytes, valueAddress + OBJECT_LENGTH_OFFSET);
                valueAddress += OBJECT_SIZE;
                for (int i = 0; i < objectLength; i++) {
                    valueAddress = readNextEntryAddress(valueAddress);
                }
                return valueAddress;
            }
            case ARRAY -> {
                int arrayLength = ByteArray.readInt(bytes, valueAddress + ARRAY_LENGTH_OFFSET);
                valueAddress += ARRAY_SIZE;
                for (int i = 0; i < arrayLength; i++) {
                    valueAddress = readNextElementAddress(valueAddress);
                }
                return valueAddress;
            }
            case null, default -> {
                throw new IllegalStateException();
            }
        }
    }

    String readEntryName(int entryAddress) {
        int entryNameAddress = entryAddress + ENTRY_METADATA_SIZE;
        byte entryNameSize = bytes[entryNameAddress + NAME_LENGTH_OFFSET];
        return new String(bytes, entryNameAddress + NAME_VALUE_OFFSET, entryNameSize);
    }

    // ELEMENT

    int writeElement(int elementAddress) {
        resizeCheck(elementAddress, ELEMENT_METADATA_SIZE);
        return elementAddress + ELEMENT_METADATA_SIZE;
    }

    int readElementValueAddress(int elementAddress) {
        return elementAddress + ELEMENT_METADATA_SIZE;
    }

    int readNextElementAddress(int elementAddress) {
        int valueAddress = elementAddress;
        switch (type(valueAddress)) {
            case BOOLEAN -> {
                return valueAddress + BOOLEAN_SIZE;
            }
            case LONG -> {
                return valueAddress + LONG_SIZE;
            }
            case DOUBLE -> {
                return valueAddress + DOUBLE_SIZE;
            }
            case STRING -> {
                int stringLength = ByteArray.readInt(bytes, valueAddress + STRING_LENGTH_OFFSET);
                return valueAddress + STRING_SIZE + stringLength;
            }
            case NULL -> {
                return valueAddress + NULL_SIZE;
            }
            case OBJECT -> {
                int objectLength = ByteArray.readInt(bytes, valueAddress + OBJECT_LENGTH_OFFSET);
                valueAddress += OBJECT_SIZE;
                for (int i = 0; i < objectLength; i++) {
                    valueAddress = readNextEntryAddress(valueAddress);
                }
                return valueAddress;
            }
            case ARRAY -> {
                int arrayLength = ByteArray.readInt(bytes, valueAddress + ARRAY_LENGTH_OFFSET);
                valueAddress += ARRAY_SIZE;
                for (int i = 0; i < arrayLength; i++) {
                    valueAddress = readNextElementAddress(valueAddress);
                }
                return valueAddress;
            }
            case null, default -> {
                throw new IllegalStateException();
            }
        }
    }

    // NULL

    int writeValueNull(int nullAddress) {
        resizeCheck(nullAddress, NULL_SIZE);
        bytes[nullAddress] = TYPE_NULL;
        return nullAddress + NULL_SIZE;
    }

    // BOOLEAN

    int writeValueBoolean(int booleanAddress, boolean value) {
        resizeCheck(booleanAddress, BOOLEAN_SIZE);
        bytes[booleanAddress] = TYPE_BOOLEAN;
        bytes[booleanAddress + BOOLEAN_VALUE_OFFSET] = (byte) (value ? 1 : 0);
        return booleanAddress + BOOLEAN_SIZE;
    }

    boolean readBoolean(int booleanAddress) {
        return bytes[booleanAddress + BOOLEAN_VALUE_OFFSET] != 0;
    }

    // LONG

    int writeValueLong(int longAddress, long value) {
        resizeCheck(longAddress, LONG_SIZE);
        bytes[longAddress] = TYPE_LONG;
        ByteArray.writeInt(bytes, longAddress + LONG_VALUE_OFFSET, (int) value);
        return longAddress + LONG_SIZE;
    }

    int readLong(int longAddress) {
        return ByteArray.readInt(bytes, longAddress + LONG_VALUE_OFFSET);
    }

    // DOUBLE

    int writeValueDouble(int doubleAddress, double value) {
        throw new UnsupportedOperationException();
    }

    // STRING

    int writeValueString(int stringAddress, byte[] chars, int charOffset, int length) {
        resizeCheck(stringAddress, length + STRING_SIZE);
        bytes[stringAddress] = TYPE_STRING;
        ByteArray.writeInt(bytes, stringAddress + STRING_LENGTH_OFFSET, length);
        int stringValueAddress = stringAddress + STRING_SIZE;
        System.arraycopy(chars, charOffset, bytes, stringValueAddress, length);
        return stringValueAddress + length;
    }

    int writeValueString(int stringAddress, String value) {
        return writeValueString(stringAddress, value.getBytes(StandardCharsets.UTF_8), 0, value.length());
    }

    String readString(int stringAddress) {
        int stringSize = ByteArray.readInt(bytes, stringAddress + STRING_LENGTH_OFFSET);
        int stringValueAddress = stringAddress + STRING_VALUE_OFFSET;
        return new String(bytes, stringValueAddress, stringSize);
    }

    static final int INITIAL_SIZE = 1024;
    static final int MAX_SIZE = 65536;

    static final byte TYPE_NONE     = 0;
    static final byte TYPE_OBJECT   = 1;
    static final byte TYPE_ARRAY    = 2;
    static final byte TYPE_STRING   = 3;
    static final byte TYPE_BOOLEAN  = 4;
    static final byte TYPE_LONG     = 5;
    static final byte TYPE_DOUBLE   = 6;
    static final byte TYPE_NULL     = 7;

    static final byte ENTRY_METADATA_SIZE = 0;

    static final byte NAME_SIZE             = 1;
    static final byte NAME_LENGTH_OFFSET    = 0;
    static final byte NAME_VALUE_OFFSET     = 1;

    static final byte ELEMENT_METADATA_SIZE       = 0;

    static final byte VALUE_TYPE_OFFSET = 0;

    static final byte OBJECT_SIZE = 6;
    static final byte OBJECT_LENGTH_OFFSET = 1;
    static final byte OBJECT_DEPTH_OFFSET = 5;

    static final byte ARRAY_SIZE = 6;
    static final byte ARRAY_LENGTH_OFFSET = 1;
    static final byte ARRAY_DEPTH_OFFSET = 5;

    static final byte LONG_SIZE = 5;
    static final byte LONG_VALUE_OFFSET = 1;

    static final byte DOUBLE_SIZE = 5;
    static final byte DOUBLE_VALUE_OFFSET = 1;

    static final byte BOOLEAN_SIZE = 2;
    static final byte BOOLEAN_VALUE_OFFSET = 1;

    static final byte STRING_SIZE = 5;
    static final byte STRING_LENGTH_OFFSET = 1;
    static final byte STRING_VALUE_OFFSET = 5;

    static final byte NULL_SIZE = 1;
}
