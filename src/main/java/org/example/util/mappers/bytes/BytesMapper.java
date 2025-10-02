package org.example.util.mappers.bytes;

import org.example.core.Dyno;
import org.example.core.ReadPointer;
import org.example.core.WritePointer;
import org.example.core.util.Mapper;

import java.nio.charset.StandardCharsets;

/*
Copy json path roughly?

.fieldName
#index

.names #0 .firstName
{names.[0].firstName}
 */
public class BytesMapper implements Mapper {

    static class Structure {

        static final byte TYPE_FIELD = 1;
        static final byte TYPE_INDEX = 2;

        static final byte FIELD_TYPE_ANY        = 1;
        static final byte FIELD_TYPE_SPECIFIC   = 2;
        static final byte FIELD_TYPE_EXPRESSION = 3;
        static final byte FIELD_TYPE_OFFSET = 0;

    }

    byte[] bytes;

    public static BytesMapper from(String map) {
        // byte[] bytes = new byte[16553];
        BytesMapper mapper = new BytesMapper();
        mapper.bytes = map.getBytes(StandardCharsets.UTF_8);
        return mapper;
    }

    @Override
    public void map(ReadPointer in, WritePointer out) {
        int index = 0;
        int type = -1;
        root: while (index < bytes.length) {
            switch (bytes[index]) {
                case ' ' -> {
                    index++;
                }
                case '.' -> {
                    if (in.valueType() == Dyno.Type.OBJECT) {
                        in.getChildren();
                    }
                    if (in.context() != Dyno.Host.OBJECT) {
                        break root;
                    }

                    index++;
                    int start = index;
                    while (index < bytes.length && bytes[index] != ' ') {
                        index++;
                    }
                    String value = new String(bytes, start, index - start);
                    while (true) {
                        boolean found = in.entryNameEquals(value);
                        if (found) {
                            if (index == bytes.length) {
                                out.write(in);
                                break root;
                            } else if (in.valueType() == Dyno.Type.OBJECT) {
                                in.getChildren();
                            } else {
                                throw new RuntimeException();
                            }
                            break;
                        } else {
                            if (in.hasSibling()) {
                                in.next();
                            } else {
                                break;
                            }
                        }
                    }
                }
                case '#' -> {

                }
            }
        }
        out.commit();
    }
}
