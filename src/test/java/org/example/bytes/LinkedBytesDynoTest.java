package org.example.bytes;

import org.example.core.Dyno;
import org.example.core.DynoTest;

class LinkedBytesDynoTest extends DynoTest {

    @Override
    protected Dyno empty() {
        return LinkedBytesDyno.empty();
    }
}