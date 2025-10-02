package org.example.bytes;

import org.example.core.Dyno;
import org.example.core.DynoTest;

class OrderedBytesDynoTest extends DynoTest {

    @Override
    protected Dyno empty() {
        return OrderedBytesDyno.empty();
    }

}