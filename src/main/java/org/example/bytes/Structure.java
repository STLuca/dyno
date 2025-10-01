package org.example.bytes;

/*
Maybe value type should move to after string because then the root would be
    TYPE_OBJECT | ENTRY_COUNT
without the valueType afterwards, it would be
    ENTRY_COUNT
It's more consistent with element then too

Bytes
    Entry:   next | nameLength | nameBytes | valueType | valueStuff
    Element: next |                          valueType | valueStuff

    values
        object: length
        array: length
        string: length | bytes
        boolean: value
        long: bytes
        double: bytes
*/
public class Structure {

    static final byte TYPE_OBJECT   = 1;
    static final byte TYPE_ARRAY    = 2;
    static final byte TYPE_STRING   = 3;
    static final byte TYPE_BOOLEAN  = 4;
    static final byte TYPE_LONG     = 5;
    static final byte TYPE_DOUBLE   = 6;
    static final byte TYPE_NULL     = 7;

    static final byte ENTRY_METADATA_SIZE       = 4;
    static final byte ENTRY_NEXT_OFFSET         = 0;

    static final byte NAME_SIZE             = 4;
    static final byte NAME_LENGTH_OFFSET    = 0;
    static final byte NAME_VALUE_OFFSET     = 4;

    static final byte ELEMENT_METADATA_SIZE       = 4;
    static final byte ELEMENT_NEXT_OFFSET         = 0;

    static final byte VALUE_TYPE_OFFSET = 0;

    static final byte OBJECT_SIZE = 6;
    static final byte OBJECT_LENGTH_OFFSET = 1;
    static final byte OBJECT_DEPTH_OFFSET = 5;

    static final byte ARRAY_SIZE = 6;
    static final byte ARRAY_LENGTH_OFFSET = 1;
    static final byte ARRAY_DEPTH_OFFSET = 5;

    static final byte LONG_SIZE = 5;
    static final byte LONG_VALUE_OFFSET = 1;

    static final byte BOOLEAN_SIZE = 2;
    static final byte BOOLEAN_VALUE_OFFSET = 1;

    static final byte STRING_SIZE = 5;
    static final byte STRING_LENGTH_OFFSET = 1;
    static final byte STRING_VALUE_OFFSET = 5;

    static final byte NULL_SIZE = 1;

}
