package com.livingseasons.season;

import java.util.Objects;

/**
 * Server-side season clock model.
 *
 * The integration layer supplies the overworld's absolute day and persists
 * the snapshot. This class owns the rules for translating elapsed world days
 * into season-calendar progress, including skipped days and clock rollback.
 */
public final class SeasonClock {
    private final SeasonCalendar calendar;
    private long lastObservedWorldDay;

    public SeasonClock(SeasonCalendar calendar, long lastObservedWorldDay) {
        this.calendar = Objects.requireNonNull(calendar, "calendar");
        if (lastObservedWorldDay < 0) {
            throw new IllegalArgumentException("lastObservedWorldDay cannot be negative");
        }
        this.lastObservedWorldDay = lastObservedWorldDay;
    }

    public SeasonCalendar calendar() {
        return calendar;
    }

    public long lastObservedWorldDay() {
        return lastObservedWorldDay;
    }

    /**
     * Advances once for each newly elapsed world day. Repeated calls during
     * the same day are no-ops; moving the world clock backwards never rewinds
     * the season calendar.
     *
     * @return number of season days advanced
     */
    public long observeWorldDay(long worldDay) {
        if (worldDay < 0) {
            throw new IllegalArgumentException("worldDay cannot be negative");
        }
        if (worldDay <= lastObservedWorldDay) {
            return 0L;
        }

        long elapsed = worldDay - lastObservedWorldDay;
        long available = Long.MAX_VALUE - calendar.absoluteDay();
        if (elapsed > available) {
            throw new IllegalStateException("Season calendar reached its maximum day");
        }

        calendar.setAbsoluteDay(calendar.absoluteDay() + elapsed);
        lastObservedWorldDay = worldDay;
        return elapsed;
    }

    /** Rebase the world-day observation without changing the current season. */
    public void rebaseWorldDay(long worldDay) {
        if (worldDay < 0) {
            throw new IllegalArgumentException("worldDay cannot be negative");
        }
        lastObservedWorldDay = worldDay;
    }
}
