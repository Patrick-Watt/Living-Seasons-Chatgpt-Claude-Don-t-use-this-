package com.livingseasons.season;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SeasonClockTest {
    @Test
    void advancesOnceWhenWorldDayChanges() {
        SeasonClock clock = new SeasonClock(new SeasonCalendar(), 100);
        assertEquals(0, clock.observeWorldDay(100));
        assertEquals(1, clock.observeWorldDay(101));
        assertEquals(1, clock.calendar().dayOfSeason());
        assertEquals(0, clock.observeWorldDay(101));
        assertEquals(Season.SPRING, clock.calendar().season());
        assertEquals(2, clock.calendar().dayOfSeason());
    }

    @Test
    void catchesUpAfterMultipleElapsedDays() {
        SeasonClock clock = new SeasonClock(new SeasonCalendar(), 10);
        assertEquals(25, clock.observeWorldDay(35));
        assertEquals(Season.SUMMER, clock.calendar().season());
        assertEquals(2, clock.calendar().dayOfSeason());
    }

    @Test
    void worldClockRollbackDoesNotRewindSeason() {
        SeasonClock clock = new SeasonClock(new SeasonCalendar(5, 7), 100);
        assertEquals(0, clock.observeWorldDay(90));
        assertEquals(7, clock.calendar().absoluteDay());
        assertEquals(101, clock.observeWorldDay(101));
        assertEquals(8, clock.calendar().absoluteDay());
    }

    @Test
    void canRebaseAfterAdministrativeTimeChange() {
        SeasonClock clock = new SeasonClock(new SeasonCalendar(5, 3), 100);
        clock.rebaseWorldDay(500);
        assertEquals(0, clock.observeWorldDay(500));
        assertEquals(1, clock.observeWorldDay(501));
        assertEquals(4, clock.calendar().absoluteDay());
    }

    @Test
    void rejectsNegativeWorldDays() {
        SeasonClock clock = new SeasonClock(new SeasonCalendar(), 0);
        assertThrows(IllegalArgumentException.class, () -> clock.observeWorldDay(-1));
        assertThrows(IllegalArgumentException.class, () -> clock.rebaseWorldDay(-1));
    }
}
