package org.laddu.appletv;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import java.time.ZonedDateTime;
import org.junit.Test;

public final class EventClockTest {
    private EventClock at(String date, String birthday) {
        return new EventClock(ZonedDateTime.parse(date + "+05:30"),birthday);
    }

    @Test public void countdownFollowsLocalTime() {
        assertEquals(0, at("2026-12-30T23:59:59","").seconds);
        assertEquals(86400, at("2026-12-31T00:00:00","").seconds);
        assertFalse(at("2026-12-31T23:54:59","").full());
        assertTrue(at("2026-12-31T23:55:00","").full());
        assertEquals("05:00",at("2026-12-31T23:55:00","").timeText());
        assertEquals("00:01",at("2026-12-31T23:59:59.999","").timeText());
        assertEquals(2027,at("2026-12-31T23:59:59","").year);
    }

    @Test public void newYearCanResumeAfterMidnight() {
        assertTrue(at("2027-01-01T00:00:00","").fireworks);
        assertTrue(at("2027-01-01T00:00:29","").full());
        assertFalse(at("2027-01-01T00:00:30","").full());
        assertEquals(2027,at("2027-01-01T00:00:01","").year);
    }

    @Test public void birthdaysAreAnnualEvenAtYearBoundary() {
        assertEquals(-1,at("2026-12-29T12:00:00","01-02").days);
        assertEquals(3,at("2026-12-30T12:00:00","01-02").days);
        assertEquals(0,at("2027-01-02T12:00:00","01-02").days);
        assertEquals(-1,at("2027-02-28T12:00:00","02-29").days);
        assertEquals(1,at("2028-02-28T12:00:00","02-29").days);
        assertEquals(-1,at("2028-02-28T12:00:00","bad value").days);
    }
}
