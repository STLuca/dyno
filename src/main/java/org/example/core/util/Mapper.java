package org.example.core.util;

import org.example.core.ReadPointer;
import org.example.core.WritePointer;

public interface Mapper {

    void map(ReadPointer in, WritePointer out);

}
