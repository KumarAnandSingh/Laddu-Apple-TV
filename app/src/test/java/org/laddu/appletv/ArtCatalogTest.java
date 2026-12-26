package org.laddu.appletv;

import java.io.File;
import java.time.LocalDateTime;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArtCatalogTest {
    private List<String> choices(String mode,String date) {
        return ArtCatalog.paths(mode,LocalDateTime.parse(date),Arrays.asList("a.jpg","b.jpg"));
    }

    @Test public void scheduleAndOverride() {
        String day="2027-03-23T";
        assertTrue(choices("Auto",day+"05:00").get(0).contains("devotion"));
        assertTrue(choices("Auto",day+"09:00").get(0).contains("holi"));
        assertEquals(11,choices("Auto",day+"18:00").size());
        assertEquals(4,choices("Auto",day+"21:00").size());
        assertEquals(8,choices("Destinations",day+"18:00").size());
        assertTrue(choices("Auto","2027-09-04T12:00").get(0).contains("ganesh"));
        assertTrue(choices("Auto","2027-10-29T12:00").get(0).contains("diwali"));
        assertTrue(choices("Auto","2031-12-25T12:00").get(0).contains("christmas"));
        assertEquals(32,choices("Auto","2028-03-23T12:00").size());
    }

    @Test public void privatePhotosAreExplicitOnly() {
        for(String mode:Arrays.asList("Auto","Art","Destinations","Festivals","Devotional","unknown"))
            for(String path:choices(mode,"2027-01-01T12:00")) assertFalse(path.startsWith("photos/"));
        assertEquals(Arrays.asList("photos/a.jpg","photos/b.jpg"),choices("Photos","2027-01-01T12:00"));
    }

    @Test public void everyAssetIsReachable() {
        Set<String> paths=new HashSet<>();
        for(String mode:Arrays.asList("Art","Destinations","Festivals","Devotional"))
            paths.addAll(choices(mode,"2027-01-01T12:00"));
        assertEquals(55,paths.size());
        for(String path:paths) assertTrue(path,new File("src/main/assets",path).isFile());
    }

    @Test public void historyOrdersUnusedThenLeastRecent() {
        long week=604800000L;
        Map<String,Long> history=new HashMap<>();
        history.put("a",week); history.put("b",1L); history.put("c",2L);
        List<String> pool=new ArrayList<>(Arrays.asList("a","b","c","d"));
        ArtCatalog.rank(pool,history,week+1);
        assertEquals("c",pool.get(2));
        assertEquals("a",pool.get(3));
        pool.remove("d");
        ArtCatalog.rank(pool,history,week);
        assertEquals(Arrays.asList("b","c","a"),pool);
    }
}
