package uk.me.stluca.core;

public interface WritePointer { // extends ReadPointer {

    WritePointer entry(byte[] nameChars, int offset, int length, byte[] valueChars, int vOffset, int vLength);
    WritePointer entry(String name, String value);
    WritePointer entry(String name, long value);
    WritePointer entry(String name, double value);
    WritePointer entry(String name, boolean value);
    WritePointer entry(String name);
    WritePointer entry(byte[] chars, int offset, int length, long value);
    WritePointer entry(byte[] nameChars, int offset, int length, double value);
    WritePointer entry(byte[] nameChars, int offset, int length, boolean value);
    WritePointer entry(byte[] nameChars, int offset, int length);

    WritePointer value(long value);
    WritePointer value(double value);
    WritePointer value(boolean value);
    WritePointer value(String value);
    WritePointer value(byte[] chars, int offset, int length);
    WritePointer value();

    WritePointer entryObject(String name);
    WritePointer entryObject(byte[] chars, int offset, int length);
    WritePointer valueObject();
    WritePointer closeObject();
    WritePointer entryArray(String name);
    WritePointer entryArray(byte[] chars, int offset, int length);
    WritePointer valueArray();
    WritePointer closeArray();

    boolean commit();

    default WritePointer write(ReadPointer in) {
        switch (in.valueType()) {
            case LONG -> {
                value(in.longValue());
            }
            case BOOLEAN -> {
                value(in.boolValue());
            }
            case STRING -> {
                value(in.stringValue());
            }
        }
        return this;
    }

}
