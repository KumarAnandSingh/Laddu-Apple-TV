package org.laddu.appletv;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class PhotoSizeTest {
    @Test public void preservesSmallAndBoundsLarge() {
        assertEquals(1, PhotoSize.sample(1080,1920));
        assertEquals(2, PhotoSize.sample(3840,2160));
        assertEquals(4, PhotoSize.sample(3000,6000));
        assertEquals(0, PhotoSize.sample(-1,42));
        assertEquals(0, PhotoSize.sample(80000,80000));
    }
}
