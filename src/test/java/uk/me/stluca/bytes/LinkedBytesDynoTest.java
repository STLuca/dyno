package uk.me.stluca.bytes;

import uk.me.stluca.core.Dyno;
import uk.me.stluca.core.DynoTest;

class LinkedBytesDynoTest extends DynoTest {

    @Override
    protected Dyno empty() {
        return LinkedBytesDyno.empty();
    }
}