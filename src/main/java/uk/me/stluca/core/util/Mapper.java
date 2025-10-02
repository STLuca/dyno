package uk.me.stluca.core.util;

import uk.me.stluca.core.ReadPointer;
import uk.me.stluca.core.WritePointer;

public interface Mapper {

    void map(ReadPointer in, WritePointer out);

}
