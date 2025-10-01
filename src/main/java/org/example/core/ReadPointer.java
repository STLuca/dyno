package org.example.core;

public interface ReadPointer {

    boolean isRoot();
    boolean hasSibling();
    boolean hasChildren();
    boolean hasParent();

    void getSibling();
    void getParent();
    void getChildren();

    // Why is this needed?
    Dyno.Context context();

    String entryName();
    boolean entryNameEquals(String name);

    Dyno.Type valueType();
    long longValue();
    double doubleValue();
    boolean boolValue();
    String stringValue();
    boolean stringValueEquals(String value);

    int objectLength();
    int objectDepth();

    int arrayLength();

    ReadPointer slice();

    default void next() {
        while (!hasSibling() && hasParent()) {
            getParent();
        }
        if (hasSibling()) {
            getSibling();
        }
    }

}
