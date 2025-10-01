package org.example.bytes;

import org.example.Util;
import org.example.core.Dyno;
import org.example.core.ReadPointer;

class BytesDynoReadPointer implements ReadPointer {

    static final int CONTEXT_SIZE = 5;
    static final int OFFSET_CONTEXT_TYPE = 0;
    static final int OFFSET_CURRENT = 1;
    static final int OFFSET_ENTRY = 2;
    static final int OFFSET_ENTRY_COUNT = 3;
    static final int OFFSET_PARENT = 4;

    static final int TYPE_ROOT = 0;
    static final int TYPE_OBJECT = 1;
    static final int TYPE_ARRAY = 2;

    int root;
    int currentParent;
    int[] ctx;
    byte[] bytes;

    public BytesDynoReadPointer(byte[] bytes, int index) {
        this.bytes = bytes;
        root = index;
        int depth = bytes[root + Structure.OBJECT_DEPTH_OFFSET];
        currentParent = 0;
        ctx = new int[(depth + 2) * CONTEXT_SIZE];

        ctx[currentParent + OFFSET_CURRENT] = root;
        ctx[currentParent + OFFSET_ENTRY] = 0;
        ctx[currentParent + OFFSET_PARENT] = root;
        ctx[currentParent + OFFSET_CONTEXT_TYPE] = TYPE_ROOT;
        ctx[currentParent + OFFSET_ENTRY_COUNT] = 0;
    }

    @Override
    public boolean isRoot() {
        return ctx[currentParent + OFFSET_CURRENT] == root;
    }

    @Override
    public boolean hasSibling() {
        return ctx[currentParent + OFFSET_ENTRY] + 1 < ctx[currentParent + OFFSET_ENTRY_COUNT];
    }

    @Override
    public boolean hasChildren() {
        switch (valueType()) {
            case OBJECT -> {
                return objectLength() > 0;
            }
            case ARRAY -> {
                return arrayLength() > 0;
            }
            default -> {
                return false;
            }
        }
    }

    @Override
    public boolean hasParent() {
        return currentParent > 0;
    }

    @Override
    public void getSibling() {
        if (ctx[currentParent + OFFSET_ENTRY] + 1 >= ctx[currentParent + OFFSET_ENTRY_COUNT]) {
            return;
        }
        switch (ctx[currentParent + OFFSET_CONTEXT_TYPE]) {
            case TYPE_OBJECT -> {
                ctx[currentParent + OFFSET_CURRENT] = Util.read(bytes, ctx[currentParent + OFFSET_CURRENT] + Structure.ENTRY_NEXT_OFFSET);
                ctx[currentParent + OFFSET_ENTRY]++;
            }
            case TYPE_ARRAY -> {
                ctx[currentParent + OFFSET_CURRENT] = Util.read(bytes, ctx[currentParent + OFFSET_CURRENT] + Structure.ELEMENT_NEXT_OFFSET);
                ctx[currentParent + OFFSET_ENTRY]++;
            }
            default -> {
                throw new IllegalStateException();
            }
        }
    }

    @Override
    public void getChildren() {
        int valueAddress;
        switch (ctx[currentParent + OFFSET_CONTEXT_TYPE]) {
            case TYPE_OBJECT -> {
                int entryNameAddress = ctx[currentParent + OFFSET_CURRENT] + Structure.ENTRY_METADATA_SIZE;
                int entryNameSize = Util.read(bytes, entryNameAddress + Structure.NAME_LENGTH_OFFSET);
                valueAddress = entryNameAddress + Structure.NAME_SIZE + entryNameSize;
            }
            case TYPE_ARRAY -> {
                valueAddress = ctx[currentParent + OFFSET_CURRENT] + Structure.ELEMENT_METADATA_SIZE;
            }
            case TYPE_ROOT -> {
                valueAddress = ctx[currentParent + OFFSET_CURRENT];
            }
            default -> {
                throw new RuntimeException();
            }
        }

        byte valueType = bytes[valueAddress + Structure.VALUE_TYPE_OFFSET];
        switch (valueType) {
            case Structure.TYPE_OBJECT -> {
                currentParent += CONTEXT_SIZE;
                ctx[currentParent + OFFSET_CURRENT] = valueAddress + Structure.OBJECT_SIZE;
                ctx[currentParent + OFFSET_ENTRY] = 0;
                ctx[currentParent + OFFSET_PARENT] = valueAddress;
                ctx[currentParent + OFFSET_CONTEXT_TYPE] = TYPE_OBJECT;
                ctx[currentParent + OFFSET_ENTRY_COUNT] = Util.read(bytes, valueAddress + Structure.OBJECT_LENGTH_OFFSET);
            }
            case Structure.TYPE_ARRAY -> {
                currentParent += CONTEXT_SIZE;
                ctx[currentParent + OFFSET_CURRENT] = valueAddress + Structure.ARRAY_SIZE;
                ctx[currentParent + OFFSET_ENTRY] = 0;
                ctx[currentParent + OFFSET_PARENT] = valueAddress;
                ctx[currentParent + OFFSET_CONTEXT_TYPE] = TYPE_ARRAY;
                ctx[currentParent + OFFSET_ENTRY_COUNT] = Util.read(bytes, valueAddress + Structure.ARRAY_LENGTH_OFFSET);
            }
        }
    }

    @Override
    public void getParent() {
        if (currentParent == 0) {
            throw new IllegalStateException();
        }
        currentParent -= CONTEXT_SIZE;
    }

    @Override
    public Dyno.Context context() {
        switch (ctx[currentParent + OFFSET_CONTEXT_TYPE]) {
            case TYPE_OBJECT -> {
                return Dyno.Context.OBJECT;
            }
            case TYPE_ARRAY -> {
                return Dyno.Context.ARRAY;
            }
            case TYPE_ROOT -> {
                return Dyno.Context.ROOT;
            }
        }
        throw new IllegalStateException();
    }

    @Override
    public String entryName() {
        int entryNameAddress = ctx[currentParent + OFFSET_CURRENT] + Structure.ENTRY_METADATA_SIZE;
        int entryNameSize = Util.read(bytes, entryNameAddress + Structure.NAME_LENGTH_OFFSET);
        return new String(bytes, entryNameAddress + Structure.NAME_VALUE_OFFSET, entryNameSize);
    }

    @Override
    public boolean entryNameEquals(String name) {
        return entryName().equals(name);
    }

    @Override
    public Dyno.Type valueType() {
        int valueAddress;
        switch (ctx[currentParent + OFFSET_CONTEXT_TYPE]) {
            case TYPE_OBJECT -> {
                int entryNameAddress = ctx[currentParent + OFFSET_CURRENT] + Structure.ENTRY_METADATA_SIZE;
                int entryNameSize = Util.read(bytes, entryNameAddress + Structure.NAME_LENGTH_OFFSET);
                valueAddress = entryNameAddress + Structure.NAME_SIZE + entryNameSize;
            }
            case TYPE_ARRAY -> {
                valueAddress = ctx[currentParent + OFFSET_CURRENT] + Structure.ELEMENT_METADATA_SIZE;
            }
            case TYPE_ROOT -> {
                valueAddress = ctx[currentParent + OFFSET_CURRENT];
            }
            default -> {
                throw new IllegalStateException();
            }
        }

        byte valueType = bytes[valueAddress + Structure.VALUE_TYPE_OFFSET];
        return switch (valueType) {
            case Structure.TYPE_OBJECT -> Dyno.Type.OBJECT;
            case Structure.TYPE_ARRAY -> Dyno.Type.ARRAY;
            case Structure.TYPE_BOOLEAN -> Dyno.Type.BOOLEAN;
            case Structure.TYPE_LONG -> Dyno.Type.LONG;
            case Structure.TYPE_STRING -> Dyno.Type.STRING;
            case Structure.TYPE_NULL -> Dyno.Type.NULL;
            case Structure.TYPE_DOUBLE -> Dyno.Type.DOUBLE;
            default -> {
                throw new RuntimeException();
            }
        };
    }

    @Override
    public long longValue() {
        switch (ctx[currentParent + OFFSET_CONTEXT_TYPE]) {
            case TYPE_OBJECT -> {
                int entryNameAddress = ctx[currentParent + OFFSET_CURRENT] + Structure.ENTRY_METADATA_SIZE;
                int entryNameSize = Util.read(bytes, entryNameAddress + Structure.NAME_LENGTH_OFFSET);
                int valueAddress = entryNameAddress + Structure.NAME_SIZE + entryNameSize;
                return Util.read(bytes, valueAddress + Structure.LONG_VALUE_OFFSET);
            }
            case TYPE_ARRAY -> {
                int valueAddress = ctx[currentParent + OFFSET_CURRENT] + Structure.ELEMENT_METADATA_SIZE;
                return Util.read(bytes, valueAddress + Structure.LONG_VALUE_OFFSET);
            }
            default -> {
                throw new RuntimeException();
            }
        }
    }

    @Override
    public double doubleValue() {
        return 0;
    }

    @Override
    public boolean boolValue() {
        switch (ctx[currentParent + OFFSET_CONTEXT_TYPE]) {
            case TYPE_OBJECT -> {
                int entryNameAddress = ctx[currentParent + OFFSET_CURRENT] + Structure.ENTRY_METADATA_SIZE;
                int entryNameSize = Util.read(bytes, entryNameAddress + Structure.NAME_LENGTH_OFFSET);
                int valueAddress = entryNameAddress + Structure.NAME_SIZE + entryNameSize;
                return bytes[valueAddress + Structure.LONG_VALUE_OFFSET] == 1;
            }
            case TYPE_ARRAY -> {
                int valueAddress = ctx[currentParent + OFFSET_CURRENT] + Structure.ELEMENT_METADATA_SIZE;
                return bytes[valueAddress + Structure.LONG_VALUE_OFFSET] == 1;
            }
            default -> {
                throw new RuntimeException();
            }
        }
    }

    @Override
    public String stringValue() {
        switch (ctx[currentParent + OFFSET_CONTEXT_TYPE]) {
            case TYPE_OBJECT -> {
                int entryNameAddress = ctx[currentParent + OFFSET_CURRENT] + Structure.ENTRY_METADATA_SIZE;
                int entryNameSize = Util.read(bytes, entryNameAddress + Structure.NAME_LENGTH_OFFSET);
                int valueAddress = entryNameAddress + Structure.NAME_SIZE + entryNameSize;
                int stringSize = Util.read(bytes, valueAddress + Structure.STRING_LENGTH_OFFSET);
                int stringAddress = valueAddress + Structure.STRING_VALUE_OFFSET;
                return new String(bytes, stringAddress, stringSize);
            }
            case TYPE_ARRAY -> {
                int valueAddress = ctx[currentParent + OFFSET_CURRENT] + Structure.ELEMENT_METADATA_SIZE;
                int stringSize = Util.read(bytes, valueAddress + Structure.STRING_LENGTH_OFFSET);
                int stringAddress = valueAddress + Structure.STRING_VALUE_OFFSET;
                return new String(bytes, stringAddress, stringSize);
            }
            case TYPE_ROOT -> {
                int valueAddress = root;
                int stringSize = Util.read(bytes, valueAddress + Structure.STRING_LENGTH_OFFSET);
                int stringAddress = valueAddress + Structure.STRING_VALUE_OFFSET;
                return new String(bytes, stringAddress, stringSize);
            }
            default -> {
                throw new RuntimeException();
            }
        }
    }

    @Override
    public boolean stringValueEquals(String value) {
        return stringValue().equals(value);
    }

    @Override
    public int objectLength() {
        switch (ctx[currentParent + OFFSET_CONTEXT_TYPE]) {
            case TYPE_OBJECT -> {
                int entryNameAddress = ctx[currentParent + OFFSET_CURRENT] + Structure.ENTRY_METADATA_SIZE;
                int entryNameSize = Util.read(bytes, entryNameAddress + Structure.NAME_LENGTH_OFFSET);
                int valueAddress = entryNameAddress + Structure.NAME_SIZE + entryNameSize;
                return Util.read(bytes, valueAddress + Structure.OBJECT_LENGTH_OFFSET);
            }
            case TYPE_ARRAY -> {
                int valueAddress = ctx[currentParent + OFFSET_CURRENT] + Structure.ELEMENT_METADATA_SIZE;
                return Util.read(bytes, valueAddress + Structure.OBJECT_LENGTH_OFFSET);
            }
            case TYPE_ROOT -> {
                int valueAddress = ctx[currentParent + OFFSET_CURRENT];
                return Util.read(bytes, valueAddress + Structure.OBJECT_LENGTH_OFFSET);
            }
            default -> {
                throw new RuntimeException();
            }
        }
    }

    @Override
    public int objectDepth() {
        switch (ctx[currentParent + OFFSET_CONTEXT_TYPE]) {
            case TYPE_OBJECT -> {
                int entryNameAddress = ctx[currentParent + OFFSET_CURRENT] + Structure.ENTRY_METADATA_SIZE;
                int entryNameSize = Util.read(bytes, entryNameAddress + Structure.NAME_LENGTH_OFFSET);
                int valueAddress = entryNameAddress + Structure.NAME_SIZE + entryNameSize;
                return Util.read(bytes, valueAddress + Structure.OBJECT_DEPTH_OFFSET);
            }
            case TYPE_ARRAY -> {
                int valueAddress = ctx[currentParent + OFFSET_CURRENT] + Structure.ELEMENT_METADATA_SIZE;
                return Util.read(bytes, valueAddress + Structure.OBJECT_DEPTH_OFFSET);
            }
            case TYPE_ROOT -> {
                int valueAddress = ctx[currentParent + OFFSET_CURRENT];
                return Util.read(bytes, valueAddress + Structure.OBJECT_DEPTH_OFFSET);
            }
            default -> {
                throw new RuntimeException();
            }
        }
    }

    @Override
    public int arrayLength() {
        switch (ctx[currentParent + OFFSET_CONTEXT_TYPE]) {
            case TYPE_OBJECT -> {
                int entryNameAddress = ctx[currentParent + OFFSET_CURRENT] + Structure.ENTRY_METADATA_SIZE;
                int entryNameSize = Util.read(bytes, entryNameAddress + Structure.NAME_LENGTH_OFFSET);
                int valueAddress = entryNameAddress + Structure.NAME_SIZE + entryNameSize;
                return Util.read(bytes, valueAddress + Structure.ARRAY_LENGTH_OFFSET);
            }
            case TYPE_ARRAY -> {
                int valueAddress = ctx[currentParent + OFFSET_CURRENT] + Structure.ELEMENT_METADATA_SIZE;
                return Util.read(bytes, valueAddress + Structure.ARRAY_LENGTH_OFFSET);
            }
            default -> {
                throw new RuntimeException();
            }
        }
    }

    @Override
    public ReadPointer slice() {
        int valueAddress;
        switch (ctx[currentParent + OFFSET_CONTEXT_TYPE]) {
            case TYPE_OBJECT -> {
                int entryNameAddress = ctx[currentParent + OFFSET_CURRENT] + Structure.ENTRY_METADATA_SIZE;
                int entryNameSize = Util.read(bytes, entryNameAddress + Structure.NAME_LENGTH_OFFSET);
                valueAddress = entryNameAddress + Structure.NAME_SIZE + entryNameSize;
            }
            case TYPE_ARRAY -> {
                valueAddress = ctx[currentParent + OFFSET_CURRENT] + Structure.ELEMENT_METADATA_SIZE;
            }
            case TYPE_ROOT -> {
                valueAddress = ctx[currentParent + OFFSET_CURRENT];
            }
            default -> {
                throw new IllegalStateException();
            }
        }
        return new BytesDynoReadPointer(bytes, valueAddress);
    }
}
