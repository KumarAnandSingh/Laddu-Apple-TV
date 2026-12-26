package org.laddu.appletv;

import java.time.LocalDate;
import java.time.MonthDay;
import java.time.ZonedDateTime;
import java.time.format.DateTimeParseException;
import java.util.Locale;

final class EventClock {
    final int seconds, year, days;
    final boolean fireworks;

    EventClock(ZonedDateTime now, String birthday) {
        LocalDate date = now.toLocalDate();
        boolean eve = date.getMonthValue()==12 && date.getDayOfMonth()==31;
        seconds = eve ? (int)(date.plusDays(1).atStartOfDay(now.getZone()).toEpochSecond()
                - now.toEpochSecond()) : 0;
        year = date.getYear() + (eve ? 1 : 0);
        fireworks = date.getDayOfYear()==1 && now.toLocalTime().toSecondOfDay()<30;
        days = daysUntilBirthday(date,birthday);
    }

    private static int daysUntilBirthday(LocalDate date,String birthday) {
        if (birthday==null || birthday.isEmpty()) return -1;
        try {
            MonthDay target = MonthDay.parse("--"+birthday);
            for (int offset=0;offset<=3;offset++) {
                if (target.equals(MonthDay.from(date.plusDays(offset)))) return offset;
            }
        } catch (DateTimeParseException ignored) {
            return -1;
        }
        return -1;
    }

    boolean full() {
        return (seconds>0 && seconds<=300) || fireworks;
    }

    String timeText() {
        if (seconds>300) {
            return String.format(Locale.ROOT,"%02d:%02d:%02d",seconds/3600,seconds/60%60,seconds%60);
        }
        return String.format(Locale.ROOT,"%02d:%02d",seconds/60,seconds%60);
    }
}
