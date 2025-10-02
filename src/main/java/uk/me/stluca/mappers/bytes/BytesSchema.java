package uk.me.stluca.mappers.bytes;

import uk.me.stluca.core.Dyno;
import uk.me.stluca.core.ReadPointer;
import uk.me.stluca.core.util.Schema;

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
