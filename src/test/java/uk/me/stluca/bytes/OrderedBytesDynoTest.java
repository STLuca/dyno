package uk.me.stluca.bytes;

import uk.me.stluca.core.Dyno;
import uk.me.stluca.core.DynoTest;

class OrderedBytesDynoTest extends DynoTest {

    @Override
    protected Dyno empty() {
        return OrderedBytesDyno.empty();
    }

}