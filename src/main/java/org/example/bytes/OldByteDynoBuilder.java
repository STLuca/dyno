package org.example.bytes;

import org.example.Util;
import org.example.core.Dyno;

import java.util.Arrays;

public class OldByteDynoBuilder {

    static final byte TYPE_OBJECT   = 1;
    static final byte TYPE_ARRAY    = 2;
    static final byte TYPE_ENTRY    = 3;
    static final byte TYPE_ELEMENT  = 4;

    int currentByte;
    byte[] bytes;
    int currentParent = 0;
    int[] parents;
    byte[] parentType;

    // Need parser stuff for context type
    // Entry is a context type but not a structural type
    public OldByteDynoBuilder() {
        bytes = new byte[16553];
        currentByte = 0;
        parents = new int[128];
        parentType = new byte[128];
        parents[currentParent] = currentByte;
        parentType[currentParent] = TYPE_OBJECT;
        bytes[currentByte] = Structure.TYPE_OBJECT;
        currentByte += Structure.OBJECT_SIZE;
    }

    public OldByteDynoBuilder entry(String name, long value) {
        // Write name
        int[] chars = name.chars().toArray();
        int start = currentByte;
        currentByte += Structure.ENTRY_METADATA_SIZE;
        int nameStart = currentByte;
        currentByte += Structure.NAME_SIZE;
        int nameValueStart = currentByte;
        for (int i = 0; i < chars.length; i++) {
            int bytesWritten = Util.writeUTF8(bytes, currentByte, chars[i]);
            currentByte += bytesWritten;
        }
        Util.write(bytes, nameStart + Structure.NAME_LENGTH_OFFSET, currentByte - nameValueStart);

        // Write value
        bytes[currentByte] = Structure.TYPE_LONG;
        bytes[currentByte + Structure.LONG_VALUE_OFFSET] = (byte) value;
        currentByte += Structure.LONG_SIZE;

        // Write entry next
        Util.write(bytes, start + Structure.ENTRY_NEXT_OFFSET, currentByte);

        // Increment object count
        int parentAddress = parents[currentParent];
        int currentEntries = Util.read(bytes, parentAddress + Structure.OBJECT_LENGTH_OFFSET);
        Util.write(bytes, parentAddress + Structure.OBJECT_LENGTH_OFFSET, currentEntries + 1);

        return this;
    }

    public OldByteDynoBuilder entry(String name, double value) {

        return this;
    }

    public OldByteDynoBuilder entry(String name, boolean value) {
        // Write name
        int[] chars = name.chars().toArray();
        int start = currentByte;
        currentByte += Structure.ENTRY_METADATA_SIZE;
        int nameStart = currentByte;
        currentByte += Structure.NAME_SIZE;
        int nameValueStart = currentByte;
        for (int i = 0; i < chars.length; i++) {
            int bytesWritten = Util.writeUTF8(bytes, currentByte, chars[i]);
            currentByte += bytesWritten;
        }
        Util.write(bytes, nameStart + Structure.NAME_LENGTH_OFFSET, currentByte - nameValueStart);

        // Write value
        bytes[currentByte] = Structure.TYPE_BOOLEAN;
        bytes[currentByte + Structure.BOOLEAN_VALUE_OFFSET] = (byte) (value ? 1 : 0);
        currentByte += Structure.BOOLEAN_SIZE;

        // Write entry next
        Util.write(bytes, start + Structure.ENTRY_NEXT_OFFSET, currentByte);

        // Increment object count
        int parentAddress = parents[currentParent];
        int currentEntries = Util.read(bytes, parentAddress + Structure.OBJECT_LENGTH_OFFSET);
        Util.write(bytes, parentAddress + Structure.OBJECT_LENGTH_OFFSET, currentEntries + 1);

        return this;
    }

    public OldByteDynoBuilder entry(String name, String value) {
        // Write name
        int[] chars = name.chars().toArray();
        int start = currentByte;
        currentByte += Structure.ENTRY_METADATA_SIZE;
        int nameStart = currentByte;
        currentByte += Structure.NAME_SIZE;
        int nameValueStart = currentByte;
        for (int i = 0; i < chars.length; i++) {
            int bytesWritten = Util.writeUTF8(bytes, currentByte, chars[i]);
            currentByte += bytesWritten;
        }
        Util.write(bytes, nameStart + Structure.NAME_LENGTH_OFFSET, currentByte - nameValueStart);

        // Write value
        int stringStart = currentByte;
        bytes[currentByte] = Structure.TYPE_STRING;
        currentByte += Structure.STRING_SIZE;
        int stringValueStart = currentByte;
        int[] stringChars = value.chars().toArray();
        for (int i = 0; i < stringChars.length; i++) {
            int bytesWritten = Util.writeUTF8(bytes, currentByte, stringChars[i]);
            currentByte += bytesWritten;
        }
        Util.write(bytes, stringStart + Structure.STRING_LENGTH_OFFSET, currentByte - stringValueStart);

        // Write entry next
        Util.write(bytes, start + Structure.ENTRY_NEXT_OFFSET, currentByte);

        // Increment object count
        int parentAddress = parents[currentParent];
        int currentEntries = Util.read(bytes, parentAddress + Structure.OBJECT_LENGTH_OFFSET);
        Util.write(bytes, parentAddress + Structure.OBJECT_LENGTH_OFFSET, currentEntries + 1);

        return this;
    }

    public OldByteDynoBuilder entry(String name) {
        // Write name
        int[] chars = name.chars().toArray();
        int start = currentByte;
        currentByte += Structure.ENTRY_METADATA_SIZE;
        int nameStart = currentByte;
        currentByte += Structure.NAME_SIZE;
        int nameValueStart = currentByte;
        for (int i = 0; i < chars.length; i++) {
            int bytesWritten = Util.writeUTF8(bytes, currentByte, chars[i]);
            currentByte += bytesWritten;
        }
        Util.write(bytes, nameStart + Structure.NAME_LENGTH_OFFSET, currentByte - nameValueStart);

        // Write value
        bytes[currentByte] = Structure.TYPE_NULL;
        currentByte += Structure.NULL_SIZE;

        // Write entry next
        Util.write(bytes, start + Structure.ENTRY_NEXT_OFFSET, currentByte);

        // Increment object count
        int parentAddress = parents[currentParent];
        int currentEntries = Util.read(bytes, parentAddress + Structure.OBJECT_LENGTH_OFFSET);
        Util.write(bytes, parentAddress + Structure.OBJECT_LENGTH_OFFSET, currentEntries + 1);

        return this;
    }

    public OldByteDynoBuilder entryObject(String name) {
        // Write name
        int[] chars = name.chars().toArray();
        int start = currentByte;
        currentByte += Structure.ENTRY_METADATA_SIZE;
        int nameStart = currentByte;
        currentByte += Structure.NAME_SIZE;
        int nameValueStart = currentByte;
        for (int i = 0; i < chars.length; i++) {
            int bytesWritten = Util.writeUTF8(bytes, currentByte, chars[i]);
            currentByte += bytesWritten;
        }
        Util.write(bytes, nameStart + Structure.NAME_LENGTH_OFFSET, currentByte - nameValueStart);

        // Write value
        int objectStart = currentByte;
        bytes[currentByte] = Structure.TYPE_OBJECT;
        Util.write(bytes, currentByte + Structure.OBJECT_LENGTH_OFFSET, 0);
        bytes[currentByte + Structure.OBJECT_DEPTH_OFFSET] = 0;
        currentByte += Structure.OBJECT_SIZE;

        // Increment object count
        int parentAddress = parents[currentParent];
        int currentEntries = Util.read(bytes, parentAddress + Structure.OBJECT_LENGTH_OFFSET);
        Util.write(bytes, parentAddress + Structure.OBJECT_LENGTH_OFFSET, currentEntries + 1);

        // Add entry to context
        currentParent++;
        parents[currentParent] = start;
        parentType[currentParent] = TYPE_ENTRY;

        // Add object to context
        currentParent++;
        parents[currentParent] = objectStart;
        parentType[currentParent] = TYPE_OBJECT;

        return this;
    }

    public OldByteDynoBuilder entryArray(String name) {
        // Write name
        int[] chars = name.chars().toArray();
        int start = currentByte;
        currentByte += Structure.ENTRY_METADATA_SIZE;
        int nameStart = currentByte;
        currentByte += Structure.NAME_SIZE;
        int nameValueStart = currentByte;
        for (int i = 0; i < chars.length; i++) {
            int bytesWritten = Util.writeUTF8(bytes, currentByte, chars[i]);
            currentByte += bytesWritten;
        }
        Util.write(bytes, nameStart + Structure.NAME_LENGTH_OFFSET, currentByte - nameValueStart);

        // Write value
        int objectStart = currentByte;
        bytes[currentByte] = Structure.TYPE_ARRAY;
        Util.write(bytes, currentByte + Structure.ARRAY_LENGTH_OFFSET, 0);
        bytes[currentByte + Structure.ARRAY_DEPTH_OFFSET] = 0;
        currentByte += Structure.ARRAY_SIZE;

        // Increment object count
        int parentAddress = parents[currentParent];
        int currentEntries = Util.read(bytes, parentAddress + Structure.OBJECT_LENGTH_OFFSET);
        Util.write(bytes, parentAddress + Structure.OBJECT_LENGTH_OFFSET, currentEntries + 1);

        // Add entry to context
        currentParent++;
        parents[currentParent] = start;
        parentType[currentParent] = TYPE_ENTRY;

        // Add array to context
        currentParent++;
        parents[currentParent] = objectStart;
        parentType[currentParent] = TYPE_ARRAY;

        return this;
    }

    public OldByteDynoBuilder element(long value) {
        int elementAddress = currentByte;
        currentByte += Structure.ELEMENT_METADATA_SIZE;

        // Write value
        bytes[currentByte] = Structure.TYPE_LONG;
        bytes[currentByte + Structure.LONG_VALUE_OFFSET] = (byte) value;
        currentByte += Structure.LONG_SIZE;

        // Write entry next
        Util.write(bytes, elementAddress + Structure.ELEMENT_NEXT_OFFSET, currentByte);

        // Increment array count
        int arrayAddress = parents[currentParent];
        int currentEntries = Util.read(bytes, arrayAddress + Structure.ARRAY_LENGTH_OFFSET);
        Util.write(bytes, arrayAddress + Structure.ARRAY_LENGTH_OFFSET, currentEntries + 1);

        return this;
    }

    public OldByteDynoBuilder element(double value) {

        return this;
    }

    public OldByteDynoBuilder element(boolean value) {
        int elementAddress = currentByte;
        currentByte += Structure.ELEMENT_METADATA_SIZE;

        // Write value
        bytes[currentByte] = Structure.TYPE_BOOLEAN;
        bytes[currentByte + Structure.BOOLEAN_VALUE_OFFSET] = (byte) (value ? 1 : 0);
        currentByte += Structure.BOOLEAN_SIZE;

        // Write entry next
        Util.write(bytes, elementAddress + Structure.ELEMENT_NEXT_OFFSET, currentByte);

        // Increment array count
        int arrayAddress = parents[currentParent];
        int currentEntries = Util.read(bytes, arrayAddress + Structure.ARRAY_LENGTH_OFFSET);
        Util.write(bytes, arrayAddress + Structure.ARRAY_LENGTH_OFFSET, currentEntries + 1);

        return this;
    }

    public OldByteDynoBuilder element(String value) {
        int elementAddress = currentByte;
        currentByte += Structure.ELEMENT_METADATA_SIZE;

        // Write value
        int stringStart = currentByte;
        bytes[currentByte] = Structure.TYPE_STRING;
        currentByte += Structure.STRING_SIZE;
        int stringValueStart = currentByte;
        int[] stringChars = value.chars().toArray();
        for (int i = 0; i < stringChars.length; i++) {
            int bytesWritten = Util.writeUTF8(bytes, currentByte, stringChars[i]);
            currentByte += bytesWritten;
        }
        Util.write(bytes, stringStart + Structure.STRING_LENGTH_OFFSET, currentByte - stringValueStart);

        // Write entry next
        Util.write(bytes, elementAddress + Structure.ELEMENT_NEXT_OFFSET, currentByte);

        // Increment array count
        int arrayAddress = parents[currentParent];
        int currentEntries = Util.read(bytes, arrayAddress + Structure.ARRAY_LENGTH_OFFSET);
        Util.write(bytes, arrayAddress + Structure.ARRAY_LENGTH_OFFSET, currentEntries + 1);

        return this;
    }

    public OldByteDynoBuilder element() {
        int elementAddress = currentByte;
        currentByte += Structure.ELEMENT_METADATA_SIZE;

        // Write value
        bytes[currentByte] = Structure.TYPE_NULL;
        currentByte += Structure.NULL_SIZE;

        // Write entry next
        Util.write(bytes, elementAddress + Structure.ELEMENT_NEXT_OFFSET, currentByte);

        // Increment array count
        int arrayAddress = parents[currentParent];
        int currentEntries = Util.read(bytes, arrayAddress + Structure.ARRAY_LENGTH_OFFSET);
        Util.write(bytes, arrayAddress + Structure.ARRAY_LENGTH_OFFSET, currentEntries + 1);

        return this;
    }

    public OldByteDynoBuilder elementObject() {
        int elementAddress = currentByte;
        currentByte += Structure.ELEMENT_METADATA_SIZE;

        // Write value
        int objectStart = currentByte;
        bytes[currentByte] = Structure.TYPE_OBJECT;
        Util.write(bytes, currentByte + Structure.OBJECT_LENGTH_OFFSET, 0);
        bytes[currentByte + Structure.OBJECT_DEPTH_OFFSET] = 0;
        currentByte += Structure.OBJECT_SIZE;

        // Increment object count
        int parentAddress = parents[currentParent];
        int currentEntries = Util.read(bytes, parentAddress + Structure.ARRAY_LENGTH_OFFSET);
        Util.write(bytes, parentAddress + Structure.ARRAY_LENGTH_OFFSET, currentEntries + 1);

        // Add element to context
        currentParent++;
        parents[currentParent] = elementAddress;
        parentType[currentParent] = TYPE_ELEMENT;

        // Add object to context
        currentParent++;
        parents[currentParent] = objectStart;
        parentType[currentParent] = TYPE_OBJECT;

        return this;
    }

    public OldByteDynoBuilder elementArray() {
        int elementAddress = currentByte;
        currentByte += Structure.ELEMENT_METADATA_SIZE;

        // Write value
        int objectStart = currentByte;
        bytes[currentByte] = Structure.TYPE_ARRAY;
        Util.write(bytes, currentByte + Structure.ARRAY_LENGTH_OFFSET, 0);
        bytes[currentByte + Structure.ARRAY_DEPTH_OFFSET] = 0;
        currentByte += Structure.ARRAY_SIZE;

        // Increment array count
        int parentAddress = parents[currentParent];
        int currentEntries = Util.read(bytes, parentAddress + Structure.ARRAY_LENGTH_OFFSET);
        Util.write(bytes, parentAddress + Structure.ARRAY_LENGTH_OFFSET, currentEntries + 1);

        // Add entry to context
        currentParent++;
        parents[currentParent] = elementAddress;
        parentType[currentParent] = TYPE_ELEMENT;

        // Add array to context
        currentParent++;
        parents[currentParent] = objectStart;
        parentType[currentParent] = TYPE_ARRAY;

        return this;
    }

    public OldByteDynoBuilder popContext() {
        if (currentParent == 0) {
            return this;
        }

        // Get the contexts depth
        int contextAddress = parents[currentParent];
        byte contextType = parentType[currentParent];
        int depth;
        switch (contextType) {
            case TYPE_OBJECT -> {
                depth = bytes[contextAddress + Structure.OBJECT_DEPTH_OFFSET];
            }
            case TYPE_ARRAY -> {
                depth = bytes[contextAddress + Structure.ARRAY_DEPTH_OFFSET];
            }
            default -> throw new RuntimeException();
        }


        currentParent--;
        int parentAddress = parents[currentParent];
        byte parentType = this.parentType[currentParent];
        switch (parentType) {
            case TYPE_ENTRY -> {
                Util.write(bytes, parentAddress + Structure.ENTRY_NEXT_OFFSET, currentByte);
                currentParent--;
                int objectAddress = parents[currentParent];
                byte objectType = this.parentType[currentParent];

                byte objectDepth = bytes[objectAddress + Structure.OBJECT_DEPTH_OFFSET];
                if (depth >= objectDepth) {
                    bytes[objectAddress + Structure.OBJECT_DEPTH_OFFSET] = (byte) (depth + 1);
                }
            }
            case TYPE_ELEMENT -> {
                Util.write(bytes, parentAddress + Structure.ELEMENT_NEXT_OFFSET, currentByte);
                currentParent--;
                int arrayAddress = parents[currentParent];
                byte arrayDepth = bytes[arrayAddress + Structure.ARRAY_DEPTH_OFFSET];
                if (depth >= arrayDepth) {
                    bytes[arrayAddress + Structure.ARRAY_DEPTH_OFFSET] = (byte) (depth + 1);
                }
            }
        }

        return this;
    }

    public Dyno build() {
        BytesDyno eo = new BytesDyno();
        eo.bytes = Arrays.copyOf(bytes, currentByte);
        return eo;
    }
}
