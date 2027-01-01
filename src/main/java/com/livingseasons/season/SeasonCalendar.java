package com.livingseasons.season;

import java.util.Objects;

/**
 * Deterministic season-cycle calculations.
 *
 * Day zero is the first day of spring. The calendar is deliberately free of
 * Minecraft server classes so its rules can be tested independently.
 */
public final class SeasonCalendar {
    public static final int DEFAULT_DAYS_PER_SEASON = 24;
    public static final int DAYS_PER_YEAR = DEFAULT_DAYS_PER_SEASON * 4;

    private final int daysPerSeason;
    private long absoluteDay;

    public SeasonCalendar() {
        this(DEFAULT_DAYS_PER_SEASON, 0L);
    }

    public SeasonCalendar(int daysPerSeason, long absoluteDay) {
        if (daysPerSeason < 1) {
            throw new IllegalArgumentException("daysPerSeason must be at least 1");
        }
        if (absoluteDay < 0) {
            throw new IllegalArgumentException("absoluteDay cannot be negative");
        }
        this.daysPerSeason = daysPerSeason;
        this.absoluteDay = absoluteDay;
    }

    public int daysPerSeason() {
        return daysPerSeason;
    }

    public long absoluteDay() {
        return absoluteDay;
    }

    public Season season() {
        return Season.fromOrdinal((int) ((absoluteDay / daysPerSeason) % 4));
    }

    /** One-based day within the current season. */
    public int dayOfSeason() {
        return (int) (absoluteDay % daysPerSeason) + 1;
    }

    public long year() {
        return absoluteDay / ((long) daysPerSeason * 4L) + 1L;
    }

    public void advanceDay() {
        if (absoluteDay == Long.MAX_VALUE) {
            throw new IllegalStateException("Season calendar reached its maximum day");
        }
        absoluteDay++;
    }

    public void setAbsoluteDay(long day) {
        if (day < 0) {
            throw new IllegalArgumentException("absoluteDay cannot be negative");
        }
        absoluteDay = day;
    }

    public void setDaysPerSeason(int days) {
        if (days < 1) {
            throw new IllegalArgumentException("daysPerSeason must be at least 1");
        }
        this.daysPerSeason = days;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof SeasonCalendar that)) return false;
        return daysPerSeason == that.daysPerSeason && absoluteDay == that.absoluteDay;
    }

    @Override
    public int hashCode() {
        return Objects.hash(daysPerSeason, absoluteDay);
    }
}
