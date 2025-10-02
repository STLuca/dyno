package uk.me.stluca.core;

import java.lang.reflect.Field;

public interface Dyno {

    enum Host {
        ROOT,
        OBJECT,
        ARRAY
    }

    enum Type {
        NONE,
        LONG,
        DOUBLE,
        BOOLEAN,
        STRING,
        OBJECT,
        ARRAY,
        NULL
    }

    ReadPointer readPointer();

    WritePointer writePointer();

    default boolean contains(String name) {
        ReadPointer v = readPointer();
        if (v.valueType() != Type.OBJECT || !v.hasChildren()) {
            return false;
        }
        v.getChildren();
        while (!v.isRoot()) {
            if (v.context() == Host.OBJECT && v.entryNameEquals(name)) {
                return true;
            }
            v.next();
        }
        return false;
    }

    default boolean containsIncludingChildren(String name) {
        ReadPointer v = readPointer();
        if (v.valueType() != Type.OBJECT) {
            return false;
        }
        v.getChildren();
        while (!v.isRoot()) {
            if (v.context() == Host.OBJECT && v.entryNameEquals(name)) {
                return true;
            }
            switch (v.valueType()) {
                case OBJECT, ARRAY -> v.getChildren();
                default -> v.next();
            }
        }
        return false;
    }

    default String toJson() {
        StringBuilder sb = new StringBuilder();
        ReadPointer v = readPointer();
        int nestedLevel = 0;
        do {
            switch (v.context()) {
                case OBJECT -> {
                    // print entry
                    sb.repeat("  ", nestedLevel)
                            .append("\"")
                            .append(v.entryName())
                            .append("\"")
                            .append(": ");
                }
                case ARRAY -> {
                    sb.repeat("  ", nestedLevel);
                }
            }

            switch (v.valueType()) {
                case NULL -> {
                    sb.append("null");
                }
                case LONG -> {
                    sb.append(v.longValue());
                }
                case DOUBLE -> {

                }
                case BOOLEAN -> {
                    sb.append(v.boolValue());
                }
                case STRING -> {
                    sb.append("\"")
                            .append(v.stringValue())
                            .append("\"");
                }
                case OBJECT -> {
                    sb.append("{");

                }
                case ARRAY -> {
                    sb.append("[");
                }
                default -> {
                    throw new IllegalStateException();
                }
            }
            switch (v.valueType()) {
                case NULL, LONG, DOUBLE, BOOLEAN, STRING -> {
                    if (v.hasSibling()) {
                        sb.append(",");
                    }
                }
                case OBJECT -> {
                    if (!v.hasChildren()) {
                        sb.append("}");
                        if (v.hasSibling()) {
                            sb.append(",");
                        }
                    }
                }
                case ARRAY -> {
                    if (!v.hasChildren()) {
                        sb.append("]");
                        if (v.hasSibling()) {
                            sb.append(",");
                        }
                    }
                }
            }
            sb.append("\n");

            if (v.hasChildren()) {
                v.getChildren();
                nestedLevel++;
            } else {
                while (!v.hasSibling() && v.hasParent()) {
                    nestedLevel--;
                    switch (v.context()) {
                        case OBJECT -> {
                            sb.repeat("  ", nestedLevel)
                                    .append("}");
                        }
                        case ARRAY -> {
                            sb.repeat("  ", nestedLevel)
                                    .append("]");
                        }
                    }
                    v.getParent();
                    if (v.hasSibling()) {
                        sb.append(",");
                        sb.append("\n");
                    } else if (v.hasParent()) {
                        sb.append("\n");
                    }
                }

                if (v.hasSibling()) {
                    v.getSibling();
                }
            }

        } while (!v.isRoot());

        return sb.toString();
    }

    default void fromJson(String json) {
        WritePointer writePointer = writePointer();
        JsonParser.fromJson(json, writePointer);
    }

    default void copyTo(Object copyTo) {
        ReadPointer v = readPointer();
        if (v.valueType() != Type.OBJECT || !v.hasChildren()) {
            return;
        }
        int current = 0;
        Object[] building = new Object[v.objectDepth()];
        building[0] = copyTo;
        v.getChildren();
        while (!v.isRoot()) {
            switch (v.context()) {
                case OBJECT -> {
                    try {
                        Field f = building[current].getClass().getDeclaredField(v.entryName());
                        f.setAccessible(true);
                        switch (v.valueType()) {
                            case LONG -> {
                                f.setLong(building[current], v.longValue());
                            }
                            case BOOLEAN -> {
                                f.setBoolean(building[current], v.boolValue());
                            }
                            case STRING -> {
                                f.set(building[current], v.stringValue());
                            }
                            case NULL -> {
                                f.set(building[current], null);
                            }
                        }

                    } catch (NoSuchFieldException | IllegalAccessException e) {
                        throw new RuntimeException(e);
                    }

                }
                case ARRAY -> {

                }
            }

            if (v.hasSibling()) {
                v.getSibling();
            } else if (v.hasParent()) {
                v.getParent();
            }
        }
    }

    default void copyFrom(Object copyFrom) {

    }

    default String string() {
        return readPointer().stringValue();
    }

}
