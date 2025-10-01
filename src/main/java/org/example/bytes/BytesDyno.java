package org.example.bytes;

import org.example.core.Dyno;
import org.example.core.ReadPointer;
import org.example.core.WritePointer;

public class BytesDyno implements Dyno {

    byte[] bytes;

    public static BytesDyno empty() {
        return new BytesDyno();
    }

    public static BytesDyno nullValue() {
        BytesDyno dyno = new BytesDyno();
        dyno.bytes = new byte[] { Structure.TYPE_NULL };
        return dyno;
    }

    BytesDyno() {}

    @Override
    public ReadPointer readPointer() {
        return new BytesDynoReadPointer(bytes, 0);
    }

    @Override
    public WritePointer writePointer() {
        return new BytesDynoWritePointer(this);
    }
}
