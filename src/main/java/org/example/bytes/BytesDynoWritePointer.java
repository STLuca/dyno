package org.example.bytes;

import org.example.core.Dyno;
import org.example.core.WritePointer;

import java.nio.charset.StandardCharsets;

public class BytesDynoWritePointer implements WritePointer {

    int pos;
    BytesDyno dyno;
    Context ctx;

    public BytesDynoWritePointer(BytesDyno bytesDyno) {
        dyno = bytesDyno;
        ctx = new Context();
        ctx.init();
        switch (bytesDyno.type(pos)) {
            case Dyno.Type.NONE -> {
                // do nothing
            }
            case Dyno.Type.OBJECT -> {
                // add object to context and set bytesIndex to next entry
                ctx.pushObject();
                int length = bytesDyno.readObjectLength(pos);
                pos = bytesDyno.readObjectFirstEntry(pos);
                for (int i = 0; i < length; i++) {
                    pos = bytesDyno.readNextEntryAddress(pos);
                }
            }
            case Dyno.Type.ARRAY -> {
                // add array to context and set bytesIndex to next element
                ctx.pushArray();
                int length = bytesDyno.readArrayLength(pos);
                pos = bytesDyno.readArrayFirstElement(pos);
                for (int i = 0; i < length; i++) {
                    pos = bytesDyno.readNextElementAddress(pos);
                }
            }
            default -> {
                // A value is written, another value can't be appended
                throw new IllegalStateException();
            }
        }
    }

    @Override
    public WritePointer entry(String name, String value) {
        int entryAddress = pos;
        pos = dyno.writeEntry(pos, name);
        pos = dyno.writeValueString(pos, value);
        dyno.writeEntryNext(entryAddress, pos);
        int objectAddress = ctx.objectAddress();
        dyno.incrementObjectCount(objectAddress);
        return this;
    }

    @Override
    public WritePointer entry(String name, long value) {
        int entryAddress = pos;
        pos = dyno.writeEntry(pos, name);
        pos = dyno.writeValueLong(pos, value);
        dyno.writeEntryNext(entryAddress, pos);
        int objectAddress = ctx.objectAddress();
        dyno.incrementObjectCount(objectAddress);
        return this;
    }

    @Override
    public WritePointer entry(String name, double value) {
        int entryAddress = pos;
        pos = dyno.writeEntry(pos, name);
        pos = dyno.writeValueDouble(pos, value);
        dyno.writeEntryNext(entryAddress, pos);
        int objectAddress = ctx.objectAddress();
        dyno.incrementObjectCount(objectAddress);
        return this;
    }

    @Override
    public WritePointer entry(String name, boolean value) {
        int entryAddress = pos;
        pos = dyno.writeEntry(pos, name);
        pos = dyno.writeValueBoolean(pos, value);
        dyno.writeEntryNext(entryAddress, pos);
        int objectAddress = ctx.objectAddress();
        dyno.incrementObjectCount(objectAddress);
        return this;
    }

    @Override
    public WritePointer entry(String name) {
        int entryAddress = pos;
        pos = dyno.writeEntry(pos, name);
        pos = dyno.writeValueNull(pos);
        dyno.writeEntryNext(entryAddress, pos);
        int objectAddress = ctx.objectAddress();
        dyno.incrementObjectCount(objectAddress);
        return this;
    }

    @Override
    public WritePointer entry(byte[] nameChars, int offset, int length, byte[] valueChars, int vOffset, int vLength) {
        int entryAddress = pos;
        pos = dyno.writeEntry(pos, nameChars, offset, length);
        pos = dyno.writeValueString(pos, valueChars, vOffset, vLength);
        dyno.writeEntryNext(entryAddress, pos);
        int objectAddress = ctx.objectAddress();
        dyno.incrementObjectCount(objectAddress);
        return this;
    }

    @Override
    public WritePointer entry(byte[] chars, int offset, int length, long value) {
        int entryAddress = pos;
        pos = dyno.writeEntry(pos, chars, offset, length);
        pos = dyno.writeValueLong(pos, value);
        dyno.writeEntryNext(entryAddress, pos);
        int objectAddress = ctx.objectAddress();
        dyno.incrementObjectCount(objectAddress);
        return this;
    }

    @Override
    public WritePointer entry(byte[] nameChars, int offset, int length, double value) {
        int entryAddress = pos;
        pos = dyno.writeEntry(pos, nameChars, offset, length);
        pos = dyno.writeValueDouble(pos, value);
        dyno.writeEntryNext(entryAddress, pos);
        int objectAddress = ctx.objectAddress();
        dyno.incrementObjectCount(objectAddress);
        return this;
    }

    @Override
    public WritePointer entry(byte[] nameChars, int offset, int length, boolean value) {
        int entryAddress = pos;
        pos = dyno.writeEntry(pos, nameChars, offset, length);
        pos = dyno.writeValueBoolean(pos, value);
        dyno.writeEntryNext(entryAddress, pos);
        int objectAddress = ctx.objectAddress();
        dyno.incrementObjectCount(objectAddress);
        return this;
    }

    @Override
    public WritePointer entry(byte[] nameChars, int offset, int length) {
        int entryAddress = pos;
        pos = dyno.writeEntry(pos, nameChars, offset, length);
        pos = dyno.writeValueNull(pos);
        dyno.writeEntryNext(entryAddress, pos);
        int objectAddress = ctx.objectAddress();
        dyno.incrementObjectCount(objectAddress);
        return this;
    }

    @Override
    public WritePointer value(long value) {
        switch (ctx.type()) {
            case Context.Type.ARRAY -> {
                int elementAddress = pos;
                pos = dyno.writeElement(pos);
                pos = dyno.writeValueLong(pos, value);
                dyno.writeElementNext(elementAddress, pos);
                int arrayAddress = ctx.arrayAddress();
                dyno.incrementArrayCount(arrayAddress);
            }
            case Context.Type.ROOT -> {
                pos = dyno.writeValueLong(pos, value);
            }
        }
        return this;
    }

    @Override
    public WritePointer value(double value) {
        switch (ctx.type()) {
            case Context.Type.ARRAY -> {
                int elementAddress = pos;
                pos = dyno.writeElement(pos);
                pos = dyno.writeValueDouble(pos, value);
                dyno.writeElementNext(elementAddress, pos);
                int arrayAddress = ctx.arrayAddress();
                dyno.incrementArrayCount(arrayAddress);
            }
            case Context.Type.ROOT -> {
                pos = dyno.writeValueDouble(pos, value);
            }
        }
        return this;
    }

    @Override
    public WritePointer value(boolean value) {
        switch (ctx.type()) {
            case Context.Type.ARRAY -> {
                int elementAddress = pos;
                pos = dyno.writeElement(pos);
                pos = dyno.writeValueBoolean(pos, value);
                dyno.writeElementNext(elementAddress, pos);
                int arrayAddress = ctx.arrayAddress();
                dyno.incrementArrayCount(arrayAddress);
            }
            case Context.Type.ROOT -> {
                pos = dyno.writeValueBoolean(pos, value);
            }
        }
        return this;
    }

    @Override
    public WritePointer value(String value) {
        switch (ctx.type()) {
            case Context.Type.ARRAY -> {
                int elementAddress = pos;
                pos = dyno.writeElement(pos);
                pos = dyno.writeValueString(pos, value);
                dyno.writeElementNext(elementAddress, pos);
                int arrayAddress = ctx.arrayAddress();
                dyno.incrementArrayCount(arrayAddress);
            }
            case Context.Type.ROOT -> {
                pos = dyno.writeValueString(pos, value);
            }
        }
        return this;
    }

    @Override
    public WritePointer value(byte[] chars, int offset, int length) {
        switch (ctx.type()) {
            case Context.Type.ARRAY -> {
                int elementAddress = pos;
                pos = dyno.writeElement(pos);
                pos = dyno.writeValueString(pos, chars, offset, length);
                dyno.writeElementNext(elementAddress, pos);
                int arrayAddress = ctx.arrayAddress();
                dyno.incrementArrayCount(arrayAddress);
            }
            case Context.Type.ROOT -> {
                pos = dyno.writeValueString(pos, chars, offset, length);
            }
        }
        return this;
    }

    @Override
    public WritePointer value() {
        switch (ctx.type()) {
            case Context.Type.ARRAY -> {
                int elementAddress = pos;
                pos = dyno.writeElement(pos);
                pos = dyno.writeValueNull(pos);
                dyno.writeElementNext(elementAddress, pos);
                int arrayAddress = ctx.arrayAddress();
                dyno.incrementArrayCount(arrayAddress);
            }
            case Context.Type.ROOT -> {
                pos = dyno.writeValueNull(pos);
            }
        }
        return this;
    }

    @Override
    public WritePointer entryObject(byte[] chars, int offset, int length) {
        ctx.pushEntry();
        pos = dyno.writeEntry(pos, chars, offset, length);
        ctx.pushObject();
        pos = dyno.writeValueObject(pos);
        return this;
    }

    @Override
    public WritePointer entryObject(String name) {
        ctx.pushEntry();
        pos = dyno.writeEntry(pos, name);
        ctx.pushObject();
        pos = dyno.writeValueObject(pos);
        return this;
    }

    @Override
    public WritePointer valueObject() {
        switch (ctx.type()) {
            case Context.Type.ARRAY -> {
                ctx.pushElement();
                pos = dyno.writeElement(pos);
                ctx.pushObject();
                pos = dyno.writeValueObject(pos);
            }
            case Context.Type.ROOT -> {
                ctx.pushObject();
                pos = dyno.writeValueObject(pos);
            }
        }
        return this;
    }

    @Override
    public WritePointer closeObject() {
        int objectAddress = ctx.objectAddress();
        byte depth = ctx.objectDepth();
        dyno.writeObjectDepth(objectAddress, depth);
        ctx.popObject();
        switch (ctx.type()) {
            case Context.Type.ELEMENT -> {
                int elementAddress = ctx.elementAddress();
                dyno.writeElementNext(elementAddress, pos);
                ctx.popElement();
                int arrayAddress = ctx.arrayAddress();
                dyno.incrementArrayCount(arrayAddress);
                ctx.writeArrayDepth(depth);
            }
            case Context.Type.ENTRY -> {
                int entryAddress = ctx.entryAddress();
                dyno.writeEntryNext(entryAddress, pos);
                ctx.popEntry();
                objectAddress = ctx.objectAddress();
                dyno.incrementObjectCount(objectAddress);
                ctx.writeObjectDepth(depth);
            }
        }
        return this;
    }

    @Override
    public WritePointer entryArray(byte[] chars, int offset, int length) {
        ctx.pushEntry();
        pos = dyno.writeEntry(pos, chars, offset, length);
        ctx.pushArray();
        pos = dyno.writeArrayValue(pos);
        return this;
    }

    @Override
    public WritePointer entryArray(String name) {
        ctx.pushEntry();
        pos = dyno.writeEntry(pos, name);
        ctx.pushArray();
        pos = dyno.writeArrayValue(pos);
        return this;
    }

    @Override
    public WritePointer valueArray() {
        switch (ctx.type()) {
            case Context.Type.ARRAY -> {
                ctx.pushElement();
                pos = dyno.writeElement(pos);
                ctx.pushArray();
                pos = dyno.writeArrayValue(pos);
            }
            case Context.Type.ROOT -> {
                ctx.pushArray();
                pos = dyno.writeArrayValue(pos);
            }
        }
        return this;
    }

    @Override
    public WritePointer closeArray() {
        int arrayAddress = ctx.arrayAddress();
        byte depth = ctx.arrayDepth();
        dyno.writeArrayDepth(arrayAddress, depth);
        ctx.popArray();
        switch (ctx.type()) {
            case Context.Type.ELEMENT -> {
                int elementAddress = ctx.elementAddress();
                dyno.writeElementNext(elementAddress, pos);
                ctx.popElement();
                arrayAddress = ctx.arrayAddress();
                dyno.incrementArrayCount(arrayAddress);
                ctx.writeArrayDepth(depth);
            }
            case Context.Type.ENTRY -> {
                int entryAddress = ctx.entryAddress();
                dyno.writeEntryNext(entryAddress, pos);
                ctx.popEntry();
                int objectAddress = ctx.objectAddress();
                dyno.incrementObjectCount(objectAddress);
                ctx.writeObjectDepth(depth);
            }
        }
        return this;
    }

    @Override
    public boolean commit() {
        return true;
    }

    class Context {

        enum Type {
            ROOT,
            OBJECT,
            ARRAY,
            ENTRY,
            ELEMENT
        }

        int currContext;
        int[] context;
        
        void init() {
            pos = 0;
            currContext = 0;
            context = new int[CONTEXT_INITIAL_SIZE];
            context[currContext + CONTEXT_TYPE_OFFSET] = Type.ROOT.ordinal();
            currContext += CONTEXT_SIZE;
        }
        
        Type type() {
            return Type.values()[context[currContext + CONTEXT_TYPE_OFFSET]];
        }

        // OBJECT

        void pushObject() {
            currContext += CONTEXT_SIZE;
            context[currContext + CONTEXT_TYPE_OFFSET] = Type.OBJECT.ordinal();
            context[currContext + OBJECT_ADDRESS_OFFSET] = pos;
        }

        void popObject() {
            currContext -= CONTEXT_SIZE;
        }

        int objectAddress() {
            if (context[currContext + CONTEXT_TYPE_OFFSET] != Type.OBJECT.ordinal()) {
                throw new AssertionError();
            }
            return ctx.context[ctx.currContext + OBJECT_ADDRESS_OFFSET];
        }

        byte objectDepth() {
            if (context[currContext + CONTEXT_TYPE_OFFSET] != Type.OBJECT.ordinal()) {
                throw new AssertionError();
            }
            return (byte) ctx.context[ctx.currContext + OBJECT_DEPTH_OFFSET];
        }

        void writeObjectDepth(byte depth) {
            if (depth >= objectDepth()) {
                ctx.context[ctx.currContext + OBJECT_DEPTH_OFFSET] = depth + 1;
            }
        }

        // ARRAY

        void pushArray() {
            currContext += CONTEXT_SIZE;
            context[ctx.currContext + CONTEXT_TYPE_OFFSET] = Type.ARRAY.ordinal();
            context[ctx.currContext + ARRAY_ADDRESS_OFFSET] = pos;
        }

        void popArray() {
            currContext -= CONTEXT_SIZE;
        }

        int arrayAddress() {
            if (context[currContext + CONTEXT_TYPE_OFFSET] != Type.ARRAY.ordinal()) {
                throw new AssertionError();
            }
            return ctx.context[ctx.currContext + ARRAY_ADDRESS_OFFSET];
        }

        byte arrayDepth() {
            if (context[currContext + CONTEXT_TYPE_OFFSET] != Type.ARRAY.ordinal()) {
                throw new AssertionError();
            }
            return (byte) ctx.context[ctx.currContext + ARRAY_DEPTH_OFFSET];
        }

        void writeArrayDepth(byte depth) {
            if (depth >= arrayDepth()) {
                ctx.context[ctx.currContext + OBJECT_DEPTH_OFFSET] = depth + 1;
            }
        }

        // ENTRY

        void pushEntry() {
            currContext += CONTEXT_SIZE;
            context[ctx.currContext + CONTEXT_TYPE_OFFSET] = Type.ENTRY.ordinal();
            context[ctx.currContext + ENTRY_ADDRESS_OFFSET] = pos;
        }

        int entryAddress() {
            if (context[currContext + CONTEXT_TYPE_OFFSET] != Type.ENTRY.ordinal()) {
                throw new AssertionError();
            }
            return ctx.context[ctx.currContext + ENTRY_ADDRESS_OFFSET];
        }

        void popEntry() {
            currContext -= CONTEXT_SIZE;
        }

        // ELEMENT

        void pushElement() {
            currContext += CONTEXT_SIZE;
            context[ctx.currContext + CONTEXT_TYPE_OFFSET] = Type.ELEMENT.ordinal();
            context[ctx.currContext + ELEMENT_ADDRESS_OFFSET] = pos;
        }

        int elementAddress() {
            if (context[currContext + CONTEXT_TYPE_OFFSET] != Type.ELEMENT.ordinal()) {
                throw new AssertionError();
            }
            return ctx.context[ctx.currContext + ELEMENT_ADDRESS_OFFSET];
        }

        void popElement() {
            currContext -= CONTEXT_SIZE;
        }

        static final int CONTEXT_INITIAL_SIZE = 256;

        static final int CONTEXT_SIZE = 4;
        static final int CONTEXT_TYPE_OFFSET = 0;

        static final int OBJECT_ADDRESS_OFFSET = 1;
        static final int OBJECT_DEPTH_OFFSET = 2;

        static final int ARRAY_ADDRESS_OFFSET = 1;
        static final int ARRAY_DEPTH_OFFSET = 2;

        static final int ENTRY_ADDRESS_OFFSET = 1;

        static final int ELEMENT_ADDRESS_OFFSET = 1;

    }
}
