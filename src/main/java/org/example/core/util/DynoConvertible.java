package org.example.core.util;

import org.example.core.Dyno;

public interface DynoConvertible {

    default void convertFrom(Dyno eo) {
        eo.copyTo(this);
    };

    default void convertTo(Dyno eo) {
        eo.copyFrom(this);
    }

}
