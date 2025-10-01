package org.example.bytes;

import org.example.Util;

import java.util.Arrays;

public class OldParser {

    static final int BYTES_INITIAL_SIZE = 65536;
    static final int CONTEXT_INITIAL_SIZE = 256;

    static final int CONTEXT_SIZE = 4;
    static final int CONTEXT_TYPE_OBJECT    = 1;
    static final int CONTEXT_TYPE_ARRAY     = 2;
    static final int CONTEXT_TYPE_ENTRY     = 3;

    static final int CONTEXT_TYPE_OFFSET = 0;

    static final int OBJECT_ADDRESS_OFFSET = 1;

    static final int ARRAY_ADDRESS_OFFSET = 1;

    static final int ENTRY_ADDRESS_OFFSET = 1;

    public OldByteDynoBuilder builder() {
        return new OldByteDynoBuilder();
    }

    public BytesDyno fromJson(String json) {
        int charsIndex = 1;
        int[] chars = json.chars().toArray();
        int bytesIndex = 0;
        byte[] bytes = new byte[BYTES_INITIAL_SIZE];
        int currContext = 0;
        int[] context = new int[CONTEXT_INITIAL_SIZE];

        // Validate first and last
        if (chars[0] != '{' && chars[chars.length - 1] != '}') { throw new RuntimeException(); }

        // Add context for first object
        context[currContext + CONTEXT_TYPE_OFFSET] = CONTEXT_TYPE_OBJECT;
        context[currContext + OBJECT_ADDRESS_OFFSET] = bytesIndex;

        // Add the first index
        bytes[bytesIndex + Structure.VALUE_TYPE_OFFSET] = Structure.TYPE_OBJECT;
        Util.write(bytes, bytesIndex + Structure.OBJECT_LENGTH_OFFSET, 0);
        bytesIndex += Structure.OBJECT_SIZE;

        // Handle all
        while (charsIndex < chars.length) {
            int curr = chars[charsIndex];
            switch (curr) {
                case ':', ',', ' ', '\n', '\t' -> {
                    charsIndex += 1;
                }
                case '{' -> {
                    switch (context[currContext + CONTEXT_TYPE_OFFSET]) {
                        case CONTEXT_TYPE_ENTRY -> {
                            // Add object context
                            currContext += CONTEXT_SIZE;
                            context[currContext + CONTEXT_TYPE_OFFSET] = CONTEXT_TYPE_OBJECT;
                            context[currContext + OBJECT_ADDRESS_OFFSET] = bytesIndex;
                            // Add object value
                            bytes[bytesIndex + Structure.VALUE_TYPE_OFFSET] = Structure.TYPE_OBJECT;
                            bytes[bytesIndex + Structure.OBJECT_LENGTH_OFFSET] = 0;
                            bytesIndex += Structure.OBJECT_SIZE;
                        }
                        case CONTEXT_TYPE_ARRAY -> {
                            // Add element metadata
                            int elementAddress = bytesIndex;
                            bytesIndex += Structure.ELEMENT_METADATA_SIZE;
                            // Add object context
                            currContext += CONTEXT_SIZE;
                            context[currContext + CONTEXT_TYPE_OFFSET] = CONTEXT_TYPE_OBJECT;
                            context[currContext + OBJECT_ADDRESS_OFFSET] = bytesIndex;
                            // Add object value
                            bytes[bytesIndex + Structure.VALUE_TYPE_OFFSET] = Structure.TYPE_OBJECT;
                            bytes[bytesIndex + Structure.OBJECT_LENGTH_OFFSET] = 0;
                            bytesIndex += Structure.OBJECT_SIZE;
                        }
                    }
                    charsIndex += 1;
                }
                case '}' -> {
                    if (currContext == 0) {
                        charsIndex += 1;
                        continue;
                    }

                    // Lookup values before popping
                    int objectAddress = context[currContext + OBJECT_ADDRESS_OFFSET];
                    int elementAddress = objectAddress - Structure.ELEMENT_METADATA_SIZE;
                    byte objectDepth = bytes[objectAddress + Structure.OBJECT_DEPTH_OFFSET];

                    currContext -= CONTEXT_SIZE;
                    // Handle parent context
                    switch (context[currContext + CONTEXT_TYPE_OFFSET]) {
                        case CONTEXT_TYPE_ENTRY -> {
                            // Set entry next address
                            int entryAddress = context[currContext + ENTRY_ADDRESS_OFFSET];
                            Util.write(bytes, entryAddress + Structure.ENTRY_NEXT_OFFSET, bytesIndex);
                            // Increment object entry count
                            currContext -= CONTEXT_SIZE;
                            objectAddress = context[currContext + OBJECT_ADDRESS_OFFSET];
                            int prevCount = Util.read(bytes, objectAddress + Structure.OBJECT_LENGTH_OFFSET);
                            Util.write(bytes, objectAddress + Structure.OBJECT_LENGTH_OFFSET, prevCount + 1);
                            // Update object depth
                            byte currentDepth = bytes[objectAddress + Structure.OBJECT_DEPTH_OFFSET];
                            if (objectDepth >= currentDepth) {
                                bytes[objectAddress + Structure.OBJECT_DEPTH_OFFSET] = (byte) (objectDepth + 1);
                            }
                        }
                        case CONTEXT_TYPE_ARRAY -> {
                            // Set element next address
                            Util.write(bytes, elementAddress + Structure.ELEMENT_NEXT_OFFSET, bytesIndex);
                            // Increment array element count
                            int arrayAddress = context[currContext + ARRAY_ADDRESS_OFFSET];
                            int prevCount = Util.read(bytes, arrayAddress + Structure.ARRAY_LENGTH_OFFSET);
                            Util.write(bytes, arrayAddress + Structure.ARRAY_LENGTH_OFFSET, prevCount + 1);
                            // Update context array depth
                            byte currentDepth = bytes[objectAddress + Structure.ARRAY_DEPTH_OFFSET];
                            if (objectDepth >= currentDepth) {
                                bytes[objectAddress + Structure.ARRAY_DEPTH_OFFSET] = (byte) (objectDepth + 1);
                            }
                        }
                    }
                    charsIndex += 1;
                }
                case '[' -> {
                    switch (context[currContext + CONTEXT_TYPE_OFFSET]) {
                        case CONTEXT_TYPE_ENTRY -> {
                            // Add array context
                            currContext += CONTEXT_SIZE;
                            context[currContext + CONTEXT_TYPE_OFFSET] = CONTEXT_TYPE_ARRAY;
                            context[currContext + ARRAY_ADDRESS_OFFSET] = bytesIndex;
                            // Add array value
                            bytes[bytesIndex + Structure.VALUE_TYPE_OFFSET] = Structure.TYPE_ARRAY;
                            bytes[bytesIndex + Structure.ARRAY_LENGTH_OFFSET] = 0;
                            bytesIndex += Structure.ARRAY_SIZE;
                        }
                        case CONTEXT_TYPE_ARRAY -> {
                            // Add element metadata
                            int elementAddress = bytesIndex;
                            bytesIndex += Structure.ELEMENT_METADATA_SIZE;
                            // Add array context
                            currContext += CONTEXT_SIZE;
                            context[currContext + CONTEXT_TYPE_OFFSET] = CONTEXT_TYPE_ARRAY;
                            context[currContext + ARRAY_ADDRESS_OFFSET] = bytesIndex;
                            // Add array value
                            bytes[bytesIndex + Structure.VALUE_TYPE_OFFSET] = Structure.TYPE_ARRAY;
                            bytes[bytesIndex + Structure.ARRAY_LENGTH_OFFSET] = 0;
                            bytesIndex += Structure.ARRAY_SIZE;
                        }
                    }

                    charsIndex += 1;
                }
                case ']' -> {
                    if (currContext == 0) {
                        charsIndex += 1;
                        continue;
                    }

                    // Lookup values before popping
                    int arrayAddress = context[currContext + ARRAY_ADDRESS_OFFSET];
                    int elementAddress = arrayAddress - Structure.ELEMENT_METADATA_SIZE;
                    byte arrayDepth = bytes[arrayAddress + Structure.ARRAY_DEPTH_OFFSET];

                    currContext -= CONTEXT_SIZE;
                    switch (context[currContext + CONTEXT_TYPE_OFFSET]) {
                        case CONTEXT_TYPE_ENTRY -> {
                            // Set entry next address
                            int entryAddress = context[currContext + ENTRY_ADDRESS_OFFSET];
                            Util.write(bytes, entryAddress + Structure.ENTRY_NEXT_OFFSET, bytesIndex);
                            // Increment object entry count
                            currContext -= CONTEXT_SIZE;
                            int objectAddress = context[currContext + OBJECT_ADDRESS_OFFSET];
                            int prevCount = Util.read(bytes, objectAddress + Structure.OBJECT_LENGTH_OFFSET);
                            Util.write(bytes, objectAddress + Structure.OBJECT_LENGTH_OFFSET, prevCount + 1);
                            // Update context object depth
                            int currentDepth = bytes[objectAddress + Structure.OBJECT_DEPTH_OFFSET];
                            if (arrayDepth >= currentDepth) {
                                bytes[objectAddress + Structure.OBJECT_DEPTH_OFFSET] = (byte) (arrayDepth + 1);
                            }
                        }
                        case CONTEXT_TYPE_ARRAY -> {
                            // Set element next address
                            Util.write(bytes, elementAddress + Structure.ELEMENT_NEXT_OFFSET, bytesIndex);
                            // Increment array element count
                            arrayAddress = context[currContext + ARRAY_ADDRESS_OFFSET];
                            int prevCount = Util.read(bytes, arrayAddress + Structure.ARRAY_LENGTH_OFFSET);
                            Util.write(bytes, arrayAddress + Structure.ARRAY_LENGTH_OFFSET, prevCount + 1);
                            // Update context array depth
                            int currentDepth = bytes[arrayAddress + Structure.ARRAY_DEPTH_OFFSET];
                            if (arrayDepth >= currentDepth) {
                                bytes[arrayAddress + Structure.ARRAY_DEPTH_OFFSET] = (byte) (arrayDepth + 1);
                            }
                        }
                    }

                    charsIndex += 1;
                }
                case '"' -> {
                    // Calculate name length
                    int start = charsIndex + 1;
                    int end = start + 1;
                    while (chars[end] != '"' || chars[end - 1] == '\\') { end++; }
                    int charSize = end - start;

                    // Add value to object, entry or array
                    switch (context[currContext + CONTEXT_TYPE_OFFSET]) {
                        case CONTEXT_TYPE_OBJECT -> {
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
                            for (int i = 0; i < charSize; i++) {
                                int bytesWritten = Util.writeUTF8(bytes, bytesIndex, chars[start + i]);
                                bytesIndex += bytesWritten;
                            }
                            int byteSize = bytesIndex - nameStart;
                            Util.write(bytes, lengthAddress, byteSize);
                        }
                        case CONTEXT_TYPE_ENTRY -> {
                            // Add value
                            bytes[bytesIndex] = Structure.TYPE_STRING;
                            int lengthAddress = bytesIndex + Structure.STRING_LENGTH_OFFSET;
                            bytesIndex += Structure.STRING_SIZE;
                            int nameStart = bytesIndex;
                            for (int i = 0; i < charSize; i++) {
                                int bytesWritten = Util.writeUTF8(bytes, bytesIndex, chars[start + i]);
                                bytesIndex += bytesWritten;
                            }
                            int byteSize = bytesIndex - nameStart;
                            Util.write(bytes, lengthAddress, byteSize);
                            // Set entry next address
                            int entryAddress = context[currContext + ENTRY_ADDRESS_OFFSET];
                            Util.write(bytes, entryAddress + Structure.ENTRY_NEXT_OFFSET, bytesIndex);
                            // Increment object entry count
                            currContext -= CONTEXT_SIZE;
                            int objectAddress = context[currContext + OBJECT_ADDRESS_OFFSET];
                            int prevCount = Util.read(bytes, objectAddress + Structure.OBJECT_LENGTH_OFFSET);
                            Util.write(bytes, objectAddress + Structure.OBJECT_LENGTH_OFFSET, prevCount + 1);
                        }
                        case CONTEXT_TYPE_ARRAY -> {
                            // Add element metadata
                            int elementAddress = bytesIndex;
                            bytesIndex += Structure.ELEMENT_METADATA_SIZE;
                            // Add value
                            // Add value
                            bytes[bytesIndex] = Structure.TYPE_STRING;
                            int lengthAddress = bytesIndex + Structure.STRING_LENGTH_OFFSET;
                            bytesIndex += Structure.STRING_SIZE;
                            int nameStart = bytesIndex;
                            for (int i = 0; i < charSize; i++) {
                                int bytesWritten = Util.writeUTF8(bytes, bytesIndex, chars[start + i]);
                                bytesIndex += bytesWritten;
                            }
                            int byteSize = bytesIndex - nameStart;
                            Util.write(bytes, lengthAddress, byteSize);
                            // Set element next address
                            Util.write(bytes, elementAddress + Structure.ELEMENT_NEXT_OFFSET, bytesIndex);
                            // Increment array element count
                            int arrayAddress = context[currContext + ARRAY_ADDRESS_OFFSET];
                            int prevCount = Util.read(bytes, arrayAddress + Structure.ARRAY_LENGTH_OFFSET);
                            Util.write(bytes, arrayAddress + Structure.ARRAY_LENGTH_OFFSET, prevCount + 1);
                        }
                    }

                    charsIndex = end + 1;
                }
                case '0', '1', '2', '3', '4', '5', '6', '7', '8', '9' -> {
                    // Calculate value
                    int start = charsIndex;
                    int end = start + 1;
                    while (chars[end] >= '0' && chars[end] <= '9') { end += 1; }
                    if (chars[end] == '.') {
                        end += 1;
                        while (chars[end] >= '0' && chars[end] <= '9') { end += 1; }
                    }
                    byte val = Byte.parseByte(new String(chars, start, end - start));

                    // Add value to entry or array
                    switch (context[currContext + CONTEXT_TYPE_OFFSET]) {
                        case CONTEXT_TYPE_ENTRY -> {
                            // Add value
                            bytes[bytesIndex] = Structure.TYPE_LONG;
                            bytes[bytesIndex + Structure.LONG_VALUE_OFFSET] = val;
                            bytesIndex += Structure.LONG_SIZE;
                            // Set entry next address
                            int entryAddress = context[currContext + ENTRY_ADDRESS_OFFSET];
                            Util.write(bytes, entryAddress + Structure.ENTRY_NEXT_OFFSET, bytesIndex);
                            // Increment object entry count
                            currContext -= CONTEXT_SIZE;
                            int objectAddress = context[currContext + OBJECT_ADDRESS_OFFSET];
                            int prevCount = Util.read(bytes, objectAddress + Structure.OBJECT_LENGTH_OFFSET);
                            Util.write(bytes, objectAddress + Structure.OBJECT_LENGTH_OFFSET, prevCount + 1);
                        }
                        case CONTEXT_TYPE_ARRAY -> {
                            // Element metadata
                            int elementAddress = bytesIndex;
                            bytesIndex += Structure.ELEMENT_METADATA_SIZE;
                            // Add value
                            bytes[bytesIndex] = Structure.TYPE_LONG;
                            bytes[bytesIndex + Structure.LONG_VALUE_OFFSET] = val;
                            bytesIndex += Structure.LONG_SIZE;
                            // Set element next address
                            Util.write(bytes, elementAddress + Structure.ELEMENT_NEXT_OFFSET, bytesIndex);
                            // Increment array element count
                            int arrayAddress = context[currContext + ARRAY_ADDRESS_OFFSET];
                            int prevCount = Util.read(bytes, arrayAddress + Structure.ARRAY_LENGTH_OFFSET);
                            Util.write(bytes, arrayAddress + Structure.ARRAY_LENGTH_OFFSET, prevCount + 1);
                        }
                    }

                    charsIndex = end;
                }
                case 'f', 't' -> {
                    // calculate val
                    if (curr == 'f' &&
                        chars[charsIndex + 1] != 'a' &&
                        chars[charsIndex + 2] != 'l' &&
                        chars[charsIndex + 3] != 's' &&
                        chars[charsIndex + 4] != 'e'
                    ) {
                        throw new RuntimeException("expecting 'false'");
                    }
                    if (curr == 't' &&
                        chars[charsIndex + 1] != 'r' &&
                        chars[charsIndex + 2] != 'u' &&
                        chars[charsIndex + 3] != 'e'
                    ) {
                        throw new RuntimeException("expecting 'true'");
                    }

                    boolean val = curr == 't';

                    // Add value to entry or array
                    switch (context[currContext + CONTEXT_TYPE_OFFSET]) {
                        case CONTEXT_TYPE_ENTRY -> {
                            // Add value
                            bytes[bytesIndex] = Structure.TYPE_BOOLEAN;
                            bytes[bytesIndex + Structure.BOOLEAN_VALUE_OFFSET] = (byte) (val ? 1 : 0);
                            bytesIndex += Structure.BOOLEAN_SIZE;
                            // Set entry next address
                            int entryAddress = context[currContext + ENTRY_ADDRESS_OFFSET];
                            Util.write(bytes, entryAddress + Structure.ENTRY_NEXT_OFFSET, bytesIndex);
                            // Increment object entry count
                            currContext -= CONTEXT_SIZE;
                            int objectAddress = context[currContext + OBJECT_ADDRESS_OFFSET];
                            int prevCount = Util.read(bytes, objectAddress + Structure.OBJECT_LENGTH_OFFSET);
                            Util.write(bytes, objectAddress + Structure.OBJECT_LENGTH_OFFSET, prevCount + 1);
                        }
                        case CONTEXT_TYPE_ARRAY -> {
                            int elementAddress = bytesIndex;
                            bytesIndex += Structure.ELEMENT_METADATA_SIZE;
                            // Add value
                            bytes[bytesIndex] = Structure.TYPE_BOOLEAN;
                            bytes[bytesIndex + Structure.BOOLEAN_VALUE_OFFSET] = (byte) (val ? 1 : 0);
                            bytesIndex += Structure.BOOLEAN_SIZE;
                            // Set element next address
                            Util.write(bytes, elementAddress + Structure.ELEMENT_NEXT_OFFSET, bytesIndex);
                            // Increment array element count
                            int arrayAddress = context[currContext + ARRAY_ADDRESS_OFFSET];
                            int prevCount = Util.read(bytes, arrayAddress + Structure.ARRAY_LENGTH_OFFSET);
                            Util.write(bytes, arrayAddress + Structure.ARRAY_LENGTH_OFFSET, prevCount + 1);
                        }
                    }

                    int charsSize = val ? 4 : 5;
                    charsIndex += charsSize;
                }
                case 'n' -> {
                    if (chars[charsIndex + 1] != 'u' &&
                        chars[charsIndex + 2] != 'n' &&
                        chars[charsIndex + 3] != 'n') {
                        throw new RuntimeException("Expecting 'null'");
                    }

                    // Add value to entry or array
                    switch (context[currContext + CONTEXT_TYPE_OFFSET]) {
                        case CONTEXT_TYPE_ENTRY -> {
                            // Add value
                            bytes[bytesIndex] = Structure.TYPE_NULL;
                            bytesIndex += Structure.NULL_SIZE;
                            // Set entry next address
                            int entryAddress = context[currContext + ENTRY_ADDRESS_OFFSET];
                            Util.write(bytes, entryAddress + Structure.ENTRY_NEXT_OFFSET, bytesIndex);
                            // Increment object entry count
                            currContext -= CONTEXT_SIZE;
                            int objectAddress = context[currContext + OBJECT_ADDRESS_OFFSET];
                            int prevCount = Util.read(bytes, objectAddress + Structure.OBJECT_LENGTH_OFFSET);
                            Util.write(bytes, objectAddress + Structure.OBJECT_LENGTH_OFFSET, prevCount + 1);
                        }
                        case CONTEXT_TYPE_ARRAY -> {
                            // Add element metadata
                            int elementAddress = bytesIndex;
                            bytesIndex += Structure.ELEMENT_METADATA_SIZE;
                            // Add value
                            bytes[bytesIndex] = Structure.TYPE_NULL;
                            bytesIndex += Structure.NULL_SIZE;
                            // Set element next address
                            Util.write(bytes, elementAddress + Structure.ELEMENT_NEXT_OFFSET, bytesIndex);
                            // Increment array element count
                            int arrayAddress = context[currContext + ARRAY_ADDRESS_OFFSET];
                            int prevCount = Util.read(bytes, arrayAddress + Structure.ARRAY_LENGTH_OFFSET);
                            Util.write(bytes, arrayAddress + Structure.ARRAY_LENGTH_OFFSET, prevCount + 1);
                        }
                    }

                    charsIndex += 4;
                }
            }
        }

        BytesDyno beo = new BytesDyno();
        beo.bytes = Arrays.copyOf(bytes, bytesIndex);
        return beo;
    }

}
