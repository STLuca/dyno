package org.example.util.mappers.bytes;

import org.example.core.Dyno;
import org.example.core.ReadPointer;
import org.example.core.util.Schema;

public class BytesSchema implements Schema {

    byte[] bytes;

    static BytesSchema from(String schema) {
        byte[] bytes = new byte[16653];


        BytesSchema bytesSchema = new BytesSchema();
        bytesSchema.bytes = bytes;
        return bytesSchema;
    }

    @Override
    public void validate(Dyno dyno) {
        ReadPointer reader = dyno.readPointer();

    }
}
