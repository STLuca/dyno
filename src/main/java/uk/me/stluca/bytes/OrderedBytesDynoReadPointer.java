package uk.me.stluca.bytes;

import uk.me.stluca.core.Dyno;
import uk.me.stluca.core.ReadPointer;

class OrderedBytesDynoReadPointer implements ReadPointer {

    int root;
    OrderedBytesDyno dyno;
    Context ctx;

    public OrderedBytesDynoReadPointer(OrderedBytesDyno dyno, int index) {
        this.dyno = dyno;
        root = index;
        ctx = new Context();
        ctx.init();
    }

    @Override
    public boolean isRoot() {
        return ctx.type() == Context.Type.ROOT;
    }

    @Override
    public boolean hasSibling() {
        return ctx.hasSibling();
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
        return ctx.hasParent();
    }

    @Override
    public void getSibling() {
        if (!ctx.hasSibling()) {
            return;
        }
        switch (ctx.type()) {
            case Context.Type.OBJECT -> {
                ctx.entryNext();
            }
            case Context.Type.ARRAY -> {
                ctx.elementNext();
            }
            default -> {
                throw new IllegalStateException();
            }
        }
    }

    @Override
    public void getChildren() {
        int valueAddress = ctx.valueAddress();

        Dyno.Type valueType = dyno.type(valueAddress);
        switch (valueType) {
            case Dyno.Type.OBJECT -> {
                ctx.pushObject(valueAddress);
            }
            case Dyno.Type.ARRAY -> {
                ctx.pushArray(valueAddress);
            }
        }
    }

    @Override
    public void getParent() {
        ctx.pop();
    }

    @Override
    public Dyno.Host context() {
        switch (ctx.type()) {
            case Context.Type.OBJECT -> {
                return Dyno.Host.OBJECT;
            }
            case Context.Type.ARRAY -> {
                return Dyno.Host.ARRAY;
            }
            case Context.Type.ROOT -> {
                return Dyno.Host.ROOT;
            }
        }
        throw new IllegalStateException();
    }

    @Override
    public String entryName() {
        int entryAddress = ctx.entryAddress();
        return dyno.readEntryName(entryAddress);
    }

    @Override
    public boolean entryNameEquals(String name) {
        return entryName().equals(name);
    }

    @Override
    public Dyno.Type valueType() {
        int valueAddress = ctx.valueAddress();
        return dyno.type(valueAddress);
    }

    @Override
    public long longValue() {
        int valueAddress = ctx.valueAddress();
        return dyno.readLong(valueAddress);
    }

    @Override
    public double doubleValue() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean boolValue() {
        int valueAddress = ctx.valueAddress();
        return dyno.readBoolean(valueAddress);
    }

    @Override
    public String stringValue() {
        int valueAddress = ctx.valueAddress();
        return dyno.readString(valueAddress);
    }

    @Override
    public boolean stringValueEquals(String value) {
        return stringValue().equals(value);
    }

    @Override
    public int objectLength() {
        int valueAddress = ctx.valueAddress();
        return dyno.readObjectLength(valueAddress);
    }

    @Override
    public int objectDepth() {
        int valueAddress = ctx.valueAddress();
        return dyno.readObjectDepth(valueAddress);
    }

    @Override
    public int arrayLength() {
        int valueAddress = ctx.valueAddress();
        return dyno.readArrayLength(valueAddress);
    }

    @Override
    public ReadPointer slice() {
        int valueAddress = ctx.valueAddress();
        return new OrderedBytesDynoReadPointer(dyno, valueAddress);
    }

    class Context {

        enum Type {
            ROOT,
            OBJECT,
            ARRAY
        }

        int currentParent;
        int[] context;

        void init() {
            int depth = dyno.readObjectDepth(root);
            currentParent = 0;
            context = new int[(depth + 2) * CONTEXT_SIZE];

            context[currentParent + OFFSET_CURRENT] = root;
            context[currentParent + OFFSET_ENTRY] = 0;
            context[currentParent + OFFSET_PARENT] = root;
            context[currentParent + OFFSET_CONTEXT_TYPE] = Type.ROOT.ordinal();
            context[currentParent + OFFSET_ENTRY_COUNT] = 0;
        }

        Type type() {
            return Type.values()[context[currentParent + OFFSET_CONTEXT_TYPE]];
        }

        int index() {
            return context[currentParent + OFFSET_ENTRY];
        }

        int count() {
            return context[currentParent + OFFSET_ENTRY_COUNT];
        }

        boolean hasSibling() {
            return context[currentParent + OFFSET_ENTRY] + 1 < context[currentParent + OFFSET_ENTRY_COUNT];
        }

        boolean hasParent() {
            return currentParent > 0;
        }

        int valueAddress() {
            int valueAddress = -1;
            switch (type()) {
                case Type.OBJECT -> {
                    int entryAddress = context[currentParent + OFFSET_CURRENT];
                    valueAddress = dyno.readEntryValueAddress(entryAddress);
                }
                case Type.ARRAY -> {
                    int elementAddress = context[currentParent + OFFSET_CURRENT];
                    valueAddress = dyno.readElementValueAddress(elementAddress);
                }
                case Type.ROOT -> {
                    valueAddress = context[currentParent + OFFSET_CURRENT];
                }
            }
            return valueAddress;
        }

        void pop() {
            if (currentParent == 0) {
                throw new IllegalStateException();
            }
            currentParent -= CONTEXT_SIZE;
        }

        // OBJECT

        void pushObject(int objectAddress) {
            currentParent += CONTEXT_SIZE;
            context[currentParent + OFFSET_CURRENT] = dyno.readObjectFirstEntry(objectAddress);
            context[currentParent + OFFSET_ENTRY] = 0;
            context[currentParent + OFFSET_PARENT] = objectAddress;
            context[currentParent + OFFSET_CONTEXT_TYPE] = Type.OBJECT.ordinal();
            context[currentParent + OFFSET_ENTRY_COUNT] = dyno.readObjectLength(objectAddress);
        }

        int entryAddress() {
            return context[currentParent + OFFSET_CURRENT];
        }

        void entryNext() {
            int entryAddress = context[currentParent + OFFSET_CURRENT];
            context[currentParent + OFFSET_CURRENT] = dyno.readNextEntryAddress(entryAddress);
            context[currentParent + OFFSET_ENTRY]++;
        }

        // ARRAY

        void pushArray(int arrayAddress) {
            currentParent += CONTEXT_SIZE;
            context[currentParent + OFFSET_CURRENT] = dyno.readArrayFirstElement(arrayAddress);
            context[currentParent + OFFSET_ENTRY] = 0;
            context[currentParent + OFFSET_PARENT] = arrayAddress;
            context[currentParent + OFFSET_CONTEXT_TYPE] = Type.ARRAY.ordinal();
            context[currentParent + OFFSET_ENTRY_COUNT] = dyno.readArrayLength(arrayAddress);
        }

        void elementNext() {
            int elementAddress = context[currentParent + OFFSET_CURRENT];
            context[currentParent + OFFSET_CURRENT] = dyno.readNextElementAddress(elementAddress);
            context[currentParent + OFFSET_ENTRY]++;
        }

        static final int CONTEXT_SIZE = 5;
        static final int OFFSET_CONTEXT_TYPE = 0;
        static final int OFFSET_CURRENT = 1;
        static final int OFFSET_ENTRY = 2;
        static final int OFFSET_ENTRY_COUNT = 3;
        static final int OFFSET_PARENT = 4;

    }
}
