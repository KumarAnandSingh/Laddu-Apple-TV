package org.laddu.appletv;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

final class ArtCatalog {
    static final long WEEK = 7L * 24 * 60 * 60 * 1000;
    private ArtCatalog() {}

    private static String festival(LocalDateTime now) {
        if(now.getMonthValue()==12 && now.getDayOfMonth()==25) return "christmas";
        // Maharashtra dates for 2027 only. Lunar dates must not recur by Gregorian month.
        switch(now.toLocalDate().toString()) {
            case "2027-03-23": return "holi";
            case "2027-09-04": return "ganesh";
            case "2027-10-29": return "diwali";
            default: return "";
        }
    }

    static List<String> paths(String mode,LocalDateTime now,List<String> photos) {
        List<String> result=new ArrayList<>();
        if("Photos".equals(mode)) {
            for(String name:photos) result.add("photos/"+name);
            if(!result.isEmpty()) return result;
            mode="Art";
        }
        int hour=now.getHour();
        boolean auto="Auto".equals(mode);
        if("Devotional".equals(mode) || (auto && ((hour>=5 && hour<9) || (hour>=18 && hour<21)))) {
            for(int i=0;i<11;i++) result.add("collections/Devotional/devotion-"+i+".jpg");
            return result;
        }
        String today=festival(now);
        for(String event:new String[]{"diwali","holi","ganesh","christmas"}) {
            if("Festivals".equals(mode) || (auto && event.equals(today))) {
                int count=event.equals("diwali") || event.equals("holi") ? 4 : 2;
                for(int i=0;i<count;i++) result.add("collections/Festivals/fest-"+event+"-"+i+".jpg");
            }
        }
        if(!result.isEmpty()) return result;
        if(auto || "Destinations".equals(mode)) {
            for(int i=0;i<8;i++) result.add("collections/Destinations/place-"+i+".jpg");
            if(!auto) return result;
        }
        for(int i=1;i<=8;i++) result.add("gallery/0"+i+".jpg");
        for(int i:new int[]{10,12,13,15,16,17,19,20,21,23,24,25,26,27,29,30})
            result.add("collections/Art/place-"+i+".jpg");
        return result;
    }

    static void rank(List<String> paths,Map<String,Long> history,long now) {
        Collections.shuffle(paths);
        paths.sort(Comparator.comparingLong(path -> {
            long last=history.getOrDefault(path,Long.MIN_VALUE);
            return last<=now-WEEK || last>now ? Long.MIN_VALUE : last;
        }));
    }
}
