package org.example.bytes;

import org.example.Util;
import org.example.core.Dyno;
import org.example.core.WritePointer;

import java.util.Arrays;

public class BytesDynoWritePointer implements WritePointer {

    static final int BYTES_INITIAL_SIZE = 65536;
    static final int CONTEXT_INITIAL_SIZE = 256;

    static final int CONTEXT_SIZE = 4;
    static final int CONTEXT_TYPE_ROOT      = 0;
    static final int CONTEXT_TYPE_OBJECT    = 1;
    static final int CONTEXT_TYPE_ARRAY     = 2;
    static final int CONTEXT_TYPE_ENTRY     = 3;
    static final int CONTEXT_TYPE_ELEMENT   = 4;

    static final int CONTEXT_TYPE_OFFSET = 0;

    static final int OBJECT_ADDRESS_OFFSET = 1;
    static final int OBJECT_DEPTH_OFFSET = 2;

    static final int ARRAY_ADDRESS_OFFSET = 1;
    static final int ARRAY_DEPTH_OFFSET = 2;

    static final int ENTRY_ADDRESS_OFFSET = 1;

    static final int ELEMENT_ADDRESS_OFFSET = 1;

    BytesDyno bytesDyno;
    int bytesIndex;
    byte[] bytes;
    int currContext;
    int[] context;

    public BytesDynoWritePointer(BytesDyno bytesDyno) {
        this.bytesDyno = bytesDyno;
        bytesIndex = 0;
        bytes = new byte[BYTES_INITIAL_SIZE];
        currContext = 0;
        context = new int[CONTEXT_INITIAL_SIZE];
        context[currContext + CONTEXT_TYPE_OFFSET] = CONTEXT_TYPE_ROOT;
        currContext += CONTEXT_SIZE;
    }

    @Override
    public WritePointer entry(String name, String value) {
        writeEntryName(name);
        writeValue(value);
        writeEntryNext();
        incrementObjectCount();
        return this;
    }

    @Override
    public WritePointer entry(String name, long value) {
        writeEntryName(name);
        writeValue(value);
        writeEntryNext();
        incrementObjectCount();
        return this;
    }

    @Override
    public WritePointer entry(String name, double value) {
        writeEntryName(name);
        writeValue(value);
        writeEntryNext();
        incrementObjectCount();
        return this;
    }

    @Override
    public WritePointer entry(String name, boolean value) {
        writeEntryName(name);
        writeValue(value);
        writeEntryNext();
        incrementObjectCount();
        return this;
    }

    @Override
    public WritePointer entry(String name) {
        writeEntryName(name);
        writeNullValue();
        writeEntryNext();
        incrementObjectCount();
        return this;
    }

    @Override
    public WritePointer entry(int[] nameChars, int offset, int length, int[] valueChars, int vOffset, int vLength) {
        writeEntryName(nameChars, offset, length);
        writeValue(valueChars, vOffset, vLength);
        writeEntryNext();
        incrementObjectCount();
        return this;
    }

    @Override
    public WritePointer entry(int[] chars, int offset, int length, long value) {
        writeEntryName(chars, offset, length);
        writeValue(value);
        writeEntryNext();
        incrementObjectCount();
        return this;
    }

    @Override
    public WritePointer entry(int[] nameChars, int offset, int length, double value) {
        writeEntryName(nameChars, offset, length);
        writeValue(value);
        writeEntryNext();
        incrementObjectCount();
        return this;
    }

    @Override
    public WritePointer entry(int[] nameChars, int offset, int length, boolean value) {
        writeEntryName(nameChars, offset, length);
        writeValue(value);
        writeEntryNext();
        incrementObjectCount();
        return this;
    }

    @Override
    public WritePointer entry(int[] nameChars, int offset, int length) {
        writeEntryName(nameChars, offset, length);
        writeNullValue();
        writeEntryNext();
        incrementObjectCount();
        return this;
    }

    @Override
    public WritePointer value(long value) {
        switch (context[currContext + CONTEXT_TYPE_OFFSET]) {
            case CONTEXT_TYPE_ARRAY -> {
                writeElement();
                writeValue(value);
                writeElementNext();
                incrementArrayCount();
            }
            case CONTEXT_TYPE_ROOT -> {
                writeValue(value);
            }
        }
        return this;
    }

    @Override
    public WritePointer value(double value) {
        switch (context[currContext + CONTEXT_TYPE_OFFSET]) {
            case CONTEXT_TYPE_ARRAY -> {
                writeElement();
                writeValue(value);
                writeElementNext();
                incrementArrayCount();
            }
            case CONTEXT_TYPE_ROOT -> {
                writeValue(value);
            }
        }
        return this;
    }

    @Override
    public WritePointer value(boolean value) {
        switch (context[currContext + CONTEXT_TYPE_OFFSET]) {
            case CONTEXT_TYPE_ARRAY -> {
                writeElement();
                writeValue(value);
                writeElementNext();
                incrementArrayCount();
            }
            case CONTEXT_TYPE_ROOT -> {
                writeValue(value);
            }
        }
        return this;
    }

    @Override
    public WritePointer value(String value) {
        switch (context[currContext + CONTEXT_TYPE_OFFSET]) {
            case CONTEXT_TYPE_ARRAY -> {
                writeElement();
                writeValue(value);
                writeElementNext();
                incrementArrayCount();
            }
            case CONTEXT_TYPE_ROOT -> {
                writeValue(value);
            }
        }
        return this;
    }

    @Override
    public WritePointer value(int[] chars, int offset, int length) {
        writeElement();
        writeValue(chars, offset, length);
        writeElementNext();
        incrementArrayCount();
        return this;
    }

    @Override
    public WritePointer value() {
        switch (context[currContext + CONTEXT_TYPE_OFFSET]) {
            case CONTEXT_TYPE_ARRAY -> {
                writeElement();
                writeNullValue();
                writeElementNext();
                incrementArrayCount();
            }
            case CONTEXT_TYPE_ROOT -> {
                writeNullValue();
            }
        }
        return this;
    }

    @Override
    public WritePointer entryObject(int[] chars, int offset, int length) {
        writeEntryName(chars, offset, length);
        writeObjectValue();
        return this;
    }

    @Override
    public WritePointer entryObject(String name) {
        writeEntryName(name);
        writeObjectValue();
        return this;
    }

    @Override
    public WritePointer valueObject() {
        switch (context[currContext + CONTEXT_TYPE_OFFSET]) {
            case CONTEXT_TYPE_ARRAY -> {
                writeElement();
                writeObjectValue();
            }
            case CONTEXT_TYPE_ROOT -> {
                writeObjectValue();
            }
        }
        return this;
    }

    @Override
    public WritePointer closeObject() {
        byte depth = writeObjectDepth();
        currContext -= CONTEXT_SIZE;
        switch (context[currContext + CONTEXT_TYPE_OFFSET]) {
            case CONTEXT_TYPE_ELEMENT -> {
                writeElementNext();
                incrementArrayCount();
                updateArrayContextDepth(depth);
            }
            case CONTEXT_TYPE_ENTRY -> {
                writeEntryNext();
                incrementObjectCount();
                updateObjectContextDepth(depth);
            }
        }
        return this;
    }

    @Override
    public WritePointer entryArray(int[] chars, int offset, int length) {
        writeEntryName(chars, offset, length);
        writeArrayValue();
        return this;
    }

    @Override
    public WritePointer entryArray(String name) {
        writeEntryName(name);
        writeArrayValue();
        return this;
    }

    @Override
    public WritePointer valueArray() {
        switch (context[currContext + CONTEXT_TYPE_OFFSET]) {
            case CONTEXT_TYPE_ARRAY -> {
                writeElement();
                writeArrayValue();
            }
            case CONTEXT_TYPE_ROOT -> {
                writeArrayValue();
            }
        }
        return this;
    }

    @Override
    public WritePointer closeArray() {
        byte depth = writeArrayDepth();
        currContext -= CONTEXT_SIZE;
        switch (context[currContext + CONTEXT_TYPE_OFFSET]) {
            case CONTEXT_TYPE_ELEMENT -> {
                writeElementNext();
                incrementArrayCount();
                updateArrayContextDepth(depth);
            }
            case CONTEXT_TYPE_ENTRY -> {
                writeEntryNext();
                incrementObjectCount();
                updateObjectContextDepth(depth);
            }
        }
        return this;
    }

    void writeValue(int[] chars, int offset, int length) {
        bytes[bytesIndex] = Structure.TYPE_STRING;
        int lengthAddress = bytesIndex + Structure.STRING_LENGTH_OFFSET;
        bytesIndex += Structure.STRING_SIZE;
        int nameStart = bytesIndex;
        for (int i = 0; i < length; i++) {
            int bytesWritten = Util.writeUTF8(bytes, bytesIndex, chars[offset + i]);
            bytesIndex += bytesWritten;
        }
        int byteSize = bytesIndex - nameStart;
        Util.write(bytes, lengthAddress, byteSize);
    }

    void writeValue(String value) {
        int[] chars = value.chars().toArray();
        int offset = 0;
        int length = value.length();

        bytes[bytesIndex] = Structure.TYPE_STRING;
        int lengthAddress = bytesIndex + Structure.STRING_LENGTH_OFFSET;
        bytesIndex += Structure.STRING_SIZE;
        int nameStart = bytesIndex;
        for (int i = 0; i < length; i++) {
            int bytesWritten = Util.writeUTF8(bytes, bytesIndex, chars[offset + i]);
            bytesIndex += bytesWritten;
        }
        int byteSize = bytesIndex - nameStart;
        Util.write(bytes, lengthAddress, byteSize);

    }

    void writeValue(long value) {
        bytes[bytesIndex] = Structure.TYPE_LONG;
        Util.write(bytes, bytesIndex + Structure.LONG_VALUE_OFFSET, (int) value);
        bytesIndex += Structure.LONG_SIZE;
    }

    void writeValue(double value) {
        throw new UnsupportedOperationException();
    }

    void writeValue(boolean value) {
        bytes[bytesIndex] = Structure.TYPE_BOOLEAN;
        bytes[bytesIndex + Structure.BOOLEAN_VALUE_OFFSET] = (byte) (value ? 1 : 0);
        bytesIndex += Structure.BOOLEAN_SIZE;
    }

    void writeNullValue() {
        bytes[bytesIndex] = Structure.TYPE_NULL;
        bytesIndex += Structure.NULL_SIZE;
    }

    void writeObjectValue() {
        // Add object context
        currContext += CONTEXT_SIZE;
        context[currContext + CONTEXT_TYPE_OFFSET] = CONTEXT_TYPE_OBJECT;
        context[currContext + OBJECT_ADDRESS_OFFSET] = bytesIndex;
        // Add object value
        bytes[bytesIndex + Structure.VALUE_TYPE_OFFSET] = Structure.TYPE_OBJECT;
        bytes[bytesIndex + Structure.OBJECT_LENGTH_OFFSET] = 0;
        bytesIndex += Structure.OBJECT_SIZE;
    }

    void writeArrayValue() {
        // Add object context
        currContext += CONTEXT_SIZE;
        context[currContext + CONTEXT_TYPE_OFFSET] = CONTEXT_TYPE_ARRAY;
        context[currContext + ARRAY_ADDRESS_OFFSET] = bytesIndex;
        // Add object value
        bytes[bytesIndex + Structure.VALUE_TYPE_OFFSET] = Structure.TYPE_ARRAY;
        bytes[bytesIndex + Structure.ARRAY_LENGTH_OFFSET] = 0;
        bytesIndex += Structure.ARRAY_SIZE;
    }

    void writeEntryName(int[] chars, int offset, int length) {
        // Add entry context
        currContext += CONTEXT_SIZE;
        context[currContext + CONTEXT_TYPE_OFFSET] = CONTEXT_TYPE_ENTRY;
        context[currContext + ENTRY_ADDRESS_OFFSET] = bytesIndex;

        // Add entry
        bytes[bytesIndex + Structure.ENTRY_NEXT_OFFSET] = -1;
        bytesIndex += Structure.ENTRY_METADATA_SIZE;

        // Add entry name
        int lengthAddress = bytesIndex + Structure.NAME_LENGTH_OFFSET;
        bytesIndex += Structure.NAME_SIZE;
        int nameStart = bytesIndex;
        for (int i = offset; i < offset + length; i++) {
            int bytesWritten = Util.writeUTF8(bytes, bytesIndex, chars[i]);
            bytesIndex += bytesWritten;
        }
        int byteSize = bytesIndex - nameStart;
        Util.write(bytes, lengthAddress, byteSize);
    }

    void writeEntryName(String name) {
        int[] chars = name.chars().toArray();
        int offset = 0;
        int length = name.length();
        // Add entry context
        currContext += CONTEXT_SIZE;
        context[currContext + CONTEXT_TYPE_OFFSET] = CONTEXT_TYPE_ENTRY;
        context[currContext + ENTRY_ADDRESS_OFFSET] = bytesIndex;

        // Add entry
        bytes[bytesIndex + Structure.ENTRY_NEXT_OFFSET] = -1;
        bytesIndex += Structure.ENTRY_METADATA_SIZE;

        // Add entry name
        int lengthAddress = bytesIndex + Structure.NAME_LENGTH_OFFSET;
        bytesIndex += Structure.NAME_SIZE;
        int nameStart = bytesIndex;
        for (int i = offset; i < offset + length; i++) {
            int bytesWritten = Util.writeUTF8(bytes, bytesIndex, chars[i]);
            bytesIndex += bytesWritten;
        }
        int byteSize = bytesIndex - nameStart;
        Util.write(bytes, lengthAddress, byteSize);
    }

    void writeEntryNext() {
        int entryAddress = context[currContext + ENTRY_ADDRESS_OFFSET];
        Util.write(bytes, entryAddress + Structure.ENTRY_NEXT_OFFSET, bytesIndex);
    }

    void incrementObjectCount() {
        currContext -= CONTEXT_SIZE;
        int objectAddress = context[currContext + OBJECT_ADDRESS_OFFSET];
        int prevCount = Util.read(bytes, objectAddress + Structure.OBJECT_LENGTH_OFFSET);
        Util.write(bytes, objectAddress + Structure.OBJECT_LENGTH_OFFSET, prevCount + 1);
    }

    void writeElement() {
        // Add entry context
        currContext += CONTEXT_SIZE;
        context[currContext + CONTEXT_TYPE_OFFSET] = CONTEXT_TYPE_ELEMENT;
        context[currContext + ELEMENT_ADDRESS_OFFSET] = bytesIndex;
        // Write element
        bytesIndex += Structure.ELEMENT_METADATA_SIZE;
    }

    void writeElementNext() {
        // Set element next address
        int elementAddress = context[currContext + ELEMENT_ADDRESS_OFFSET];
        Util.write(bytes, elementAddress + Structure.ELEMENT_NEXT_OFFSET, bytesIndex);
    }

    void incrementArrayCount() {
        currContext -= CONTEXT_SIZE;
        // Increment array element count
        int arrayAddress = context[currContext + ARRAY_ADDRESS_OFFSET];
        int prevCount = Util.read(bytes, arrayAddress + Structure.ARRAY_LENGTH_OFFSET);
        Util.write(bytes, arrayAddress + Structure.ARRAY_LENGTH_OFFSET, prevCount + 1);
    }

    byte writeObjectDepth() {
        int objectAddress = context[currContext + OBJECT_ADDRESS_OFFSET];
        byte depth = (byte) context[currContext + OBJECT_DEPTH_OFFSET];
        bytes[objectAddress + Structure.OBJECT_DEPTH_OFFSET] = depth;
        return depth;
    }

    void updateObjectContextDepth(byte depth) {
        byte parentDepth = (byte) context[currContext + OBJECT_DEPTH_OFFSET];
        if (depth >= parentDepth) {
            context[currContext + OBJECT_DEPTH_OFFSET] = depth + 1;
        }
    }

    byte writeArrayDepth() {
        int arrayAddress = context[currContext + ARRAY_ADDRESS_OFFSET];
        byte depth = (byte) context[currContext + ARRAY_DEPTH_OFFSET];
        bytes[arrayAddress + Structure.ARRAY_DEPTH_OFFSET] = depth;
        return depth;
    }

    void updateArrayContextDepth(byte depth) {
        byte parentDepth = (byte) context[currContext + ARRAY_DEPTH_OFFSET];
        if (depth >= parentDepth) {
            context[currContext + ARRAY_DEPTH_OFFSET] = depth + 1;
        }
    }

    @Override
    public boolean commit() {
        bytesDyno.bytes = Arrays.copyOf(bytes, bytesIndex);
        return true;
    }
}
