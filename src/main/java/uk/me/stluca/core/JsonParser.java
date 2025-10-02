package uk.me.stluca.core;

import java.nio.charset.StandardCharsets;

class JsonParser {

    static final int CONTEXT_INITIAL_SIZE = 256;

    static final int CONTEXT_SIZE = 4;
    static final int CONTEXT_TYPE_OBJECT    = 1;
    static final int CONTEXT_TYPE_ARRAY     = 2;
    static final int CONTEXT_TYPE_ENTRY     = 3;

    static final int CONTEXT_TYPE_OFFSET = 0;

    static final int OBJECT_ADDRESS_OFFSET = 1;

    static final int ARRAY_ADDRESS_OFFSET = 1;

    static final int ENTRY_ADDRESS_OFFSET = 1;
    static final int ENTRY_NAME_OFFSET_OFFSET = 2;
    static final int ENTRY_NAME_SIZE_OFFSET = 3;

    public static boolean fromJson(String json, WritePointer builder) {
        int charsIndex = 0;
        byte[] chars = json.getBytes(StandardCharsets.UTF_8);
        int currContext = 0;
        int[] context = new int[CONTEXT_INITIAL_SIZE];

        // Handle all
        while (charsIndex < chars.length) {
            byte curr = chars[charsIndex];
            switch (curr) {
                case ':', ',', ' ', '\n', '\t' -> {
                    charsIndex += 1;
                }
                case '{' -> {
                    switch (context[currContext + CONTEXT_TYPE_OFFSET]) {
                        case CONTEXT_TYPE_ENTRY -> {
                            int entryNameOffset = context[currContext + ENTRY_NAME_OFFSET_OFFSET];
                            int entryNameSize = context[currContext + ENTRY_NAME_SIZE_OFFSET];
                            builder.entryObject(chars, entryNameOffset, entryNameSize);
                        }
                        default -> {
                            builder.valueObject();
                        }
                    }
                    currContext += CONTEXT_SIZE;
                    context[currContext + CONTEXT_TYPE_OFFSET] = CONTEXT_TYPE_OBJECT;
                    charsIndex += 1;
                }
                case '}' -> {
                    builder.closeObject();
                    currContext -= CONTEXT_SIZE;
                    switch (context[currContext + CONTEXT_TYPE_OFFSET]) {
                        case CONTEXT_TYPE_ENTRY -> {
                            currContext -= CONTEXT_SIZE;
                        }
                    }
                    charsIndex += 1;
                }
                case '[' -> {
                    switch (context[currContext + CONTEXT_TYPE_OFFSET]) {
                        case CONTEXT_TYPE_ENTRY -> {
                            int entryNameOffset = context[currContext + ENTRY_NAME_OFFSET_OFFSET];
                            int entryNameSize = context[currContext + ENTRY_NAME_SIZE_OFFSET];
                            builder.entryArray(chars, entryNameOffset, entryNameSize);
                        }
                        default -> {
                            builder.valueArray();
                        }
                    }
                    currContext += CONTEXT_SIZE;
                    context[currContext + CONTEXT_TYPE_OFFSET] = CONTEXT_TYPE_ARRAY;
                    charsIndex += 1;
                }
                case ']' -> {
                    builder.closeArray();
                    currContext -= CONTEXT_SIZE;
                    switch (context[currContext + CONTEXT_TYPE_OFFSET]) {
                        case CONTEXT_TYPE_ENTRY -> {
                            currContext -= CONTEXT_SIZE;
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
                            context[currContext + ENTRY_NAME_OFFSET_OFFSET] = start;
                            context[currContext + ENTRY_NAME_SIZE_OFFSET] = charSize;
                        }
                        case CONTEXT_TYPE_ENTRY -> {
                            int entryNameOffset = context[currContext + ENTRY_NAME_OFFSET_OFFSET];
                            int entryNameSize = context[currContext + ENTRY_NAME_SIZE_OFFSET];
                            builder.entry(chars, entryNameOffset, entryNameSize, chars, start, charSize);
                            currContext -= CONTEXT_SIZE;
                        }
                        default -> {
                            builder.value(chars, start, charSize);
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
                    long val = Long.parseLong(new String(chars, start, end - start));

                    // Add value to entry or array
                    switch (context[currContext + CONTEXT_TYPE_OFFSET]) {
                        case CONTEXT_TYPE_ENTRY -> {
                            int entryNameOffset = context[currContext + ENTRY_NAME_OFFSET_OFFSET];
                            int entryNameSize = context[currContext + ENTRY_NAME_SIZE_OFFSET];
                            builder.entry(chars, entryNameOffset, entryNameSize, val);
                            currContext -= CONTEXT_SIZE;
                        }
                        default -> {
                            builder.value(val);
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
                            int entryNameOffset = context[currContext + ENTRY_NAME_OFFSET_OFFSET];
                            int entryNameSize = context[currContext + ENTRY_NAME_SIZE_OFFSET];
                            builder.entry(chars, entryNameOffset, entryNameSize, val);
                            currContext -= CONTEXT_SIZE;
                        }
                        case CONTEXT_TYPE_ARRAY -> {
                            builder.value(val);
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
                            int entryNameOffset = context[currContext + ENTRY_NAME_OFFSET_OFFSET];
                            int entryNameSize = context[currContext + ENTRY_NAME_SIZE_OFFSET];
                            builder.entry(chars, entryNameOffset, entryNameSize);
                            currContext -= CONTEXT_SIZE;
                        }
                        case CONTEXT_TYPE_ARRAY -> {
                            builder.value();
                        }
                    }

                    charsIndex += 4;
                }
            }
        }

        return builder.commit();
    }

}
