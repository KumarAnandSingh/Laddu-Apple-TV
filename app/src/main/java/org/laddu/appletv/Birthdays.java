package org.laddu.appletv;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Locale;
import java.util.TreeSet;

final class Birthdays {
    private static final DateTimeFormatter FORMAT=DateTimeFormatter.ofPattern("MM-dd",Locale.ROOT);
    final String date,names;

    private Birthdays(String date,String names) {
        this.date=date;
        this.names=names;
    }

    static Birthdays next(ZonedDateTime now,Collection<String> entries) {
        for(int day=0;day<=3;day++) {
            String date=now.toLocalDate().plusDays(day).format(FORMAT);
            TreeSet<String> names=new TreeSet<>();
            for(String entry:entries) {
                if(entry.startsWith(date+" ") && entry.length()>6) names.add(entry.substring(6));
            }
            if(!names.isEmpty()) return new Birthdays(date,String.join(" & ",names));
        }
        return new Birthdays("","");
    }
}
