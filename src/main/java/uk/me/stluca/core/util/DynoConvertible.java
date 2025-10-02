package uk.me.stluca.core.util;

import uk.me.stluca.core.Dyno;

public interface DynoConvertible {

    default void convertFrom(Dyno eo) {
        eo.copyTo(this);
    };

    default void convertTo(Dyno eo) {
        eo.copyFrom(this);
    }

}
