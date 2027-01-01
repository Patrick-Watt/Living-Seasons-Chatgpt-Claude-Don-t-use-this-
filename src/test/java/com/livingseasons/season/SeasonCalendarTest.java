package com.livingseasons.season;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SeasonCalendarTest {
    @Test
    void startsOnFirstDayOfSpring() {
        SeasonCalendar calendar = new SeasonCalendar();
        assertEquals(Season.SPRING, calendar.season());
        assertEquals(1, calendar.dayOfSeason());
        assertEquals(1L, calendar.year());
    }

    @Test
    void advancesThroughFourTwentyFourDaySeasons() {
        SeasonCalendar calendar = new SeasonCalendar();
        calendar.setAbsoluteDay(23);
        assertEquals(Season.SPRING, calendar.season());
        assertEquals(24, calendar.dayOfSeason());

        calendar.advanceDay();
        assertEquals(Season.SUMMER, calendar.season());
        assertEquals(1, calendar.dayOfSeason());

        calendar.setAbsoluteDay(95);
        assertEquals(Season.WINTER, calendar.season());
        assertEquals(24, calendar.dayOfSeason());

        calendar.advanceDay();
        assertEquals(Season.SPRING, calendar.season());
        assertEquals(2L, calendar.year());
    }

    @Test
    void supportsConfiguredSeasonLengths() {
        SeasonCalendar calendar = new SeasonCalendar(10, 10);
        assertEquals(Season.SUMMER, calendar.season());
        assertEquals(1, calendar.dayOfSeason());
        assertEquals(Season.AUTUMN, new SeasonCalendar(10, 20).season());
    }

    @Test
    void rejectsInvalidValues() {
        assertThrows(IllegalArgumentException.class, () -> new SeasonCalendar(0, 0));
        assertThrows(IllegalArgumentException.class, () -> new SeasonCalendar(24, -1));
        assertThrows(IllegalArgumentException.class, () -> new SeasonCalendar().setAbsoluteDay(-1));
        assertThrows(IllegalArgumentException.class, () -> new SeasonCalendar().setDaysPerSeason(0));
    }
}
