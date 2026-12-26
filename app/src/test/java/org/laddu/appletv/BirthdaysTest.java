package org.laddu.appletv;

import java.time.ZonedDateTime;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class BirthdaysTest {
    @Test public void celebratesEveryoneTodayBeforeUpcomingDates() {
        ZonedDateTime now=ZonedDateTime.parse("2026-12-31T12:30:00Z");
        Birthdays result=Birthdays.next(now,Arrays.asList("01-01 Bee","12-31 Robin","12-31 Kai","invalid"));
        assertEquals("12-31", result.date);
        assertEquals("Kai & Robin",result.names);
    }
    @Test public void skipsPastDatesAndFindsNearestAcrossYearBoundary() {
        ZonedDateTime now=ZonedDateTime.parse("2026-12-31T12:30:00Z");
        Birthdays result=Birthdays.next(now,Arrays.asList("01-03 Bee","01-01 New Friend","12-30 Kai"));
        assertEquals("01-01",result.date);
        assertEquals("New Friend",result.names);
        assertEquals("",Birthdays.next(now,Arrays.asList("02-29 Bee","01-04 Zee")).date);
    }
}
