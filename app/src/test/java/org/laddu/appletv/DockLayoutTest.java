package org.laddu.appletv;

import org.junit.Test;
import static org.junit.Assert.*;

public class DockLayoutTest {
    @Test public void geometryFitsWithFocusAndOverscan() {
        int[][] screens = {{720,480},{720,576},{1024,768},{1280,720},{1366,768},
                {1920,1080},{2560,1080},{3840,2160},{7680,4320},{720,1280}};
        for (int[] screen : screens) {
            int w = screen[0], h = screen[1];
            DockLayout d = new DockLayout(w,h);
            assertTrue(d.columns >= 2 && d.columns <= 9);
            assertTrue(d.left >= w * .05);
            assertTrue(d.top + d.height <= h * .95);
            assertTrue(d.tileHeight * 1.18 < d.height);
            assertTrue(d.tileWidth * 1.18 < d.slot);
            assertTrue(d.columns * d.slot <= w - 2*d.left);
            assertTrue(d.tileWidth > 0 && d.tileHeight > 0);
            assertEquals(0,d.offset(0,37));
            assertEquals((37-d.columns)*d.slot,d.offset(36,37));
            assertEquals(0,d.offset(0,0));
        }
    }

    @Test public void everySelectedTileIsVisible() {
        DockLayout d = new DockLayout(1920,1080);
        assertEquals(6,d.columns);
        for (int count=1;count<=100;count++) {
            for (int i=0;i<count;i++) {
                int x = i*d.slot - d.offset(i,count);
                assertTrue(x>=0 && x+d.slot<=d.columns*d.slot);
            }
        }
    }
}
