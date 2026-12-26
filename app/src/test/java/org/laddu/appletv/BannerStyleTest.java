package org.laddu.appletv;

import static org.junit.Assert.*;
import org.junit.Test;

public class BannerStyleTest {
    @Test public void mediaAppsGetDistinctBackdrops() {
        assertNotEquals(BannerStyle.resolve("com.stremio.one",0),BannerStyle.resolve("com.nuvio.tv",0));
        assertEquals(0,BannerStyle.resolve("org.example",-1));
        assertEquals(8,BannerStyle.resolve("org.example",8));
    }
    @Test public void automaticSelectionIsStableAndBounded() {
        for(String name:new String[]{"","app","android.settings","app.test","app.unknown"}) {
            int index=BannerStyle.resolve(name,0);
            assertTrue(index>=1 && index<=8);
            assertEquals(index,BannerStyle.resolve(name,100));
        }
    }
}
