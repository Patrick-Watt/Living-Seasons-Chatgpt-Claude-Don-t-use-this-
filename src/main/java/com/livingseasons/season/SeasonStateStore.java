package com.livingseasons.season;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Properties;

/**
 * Versioned disk representation for a world's season calendar.
 *
 * The Minecraft integration layer should place this file in the world's
 * data directory and save it from the server thread. Writes use a temporary
 * file followed by an atomic replacement where the filesystem supports it.
 */
public final class SeasonStateStore {
    private static final String FORMAT_VERSION = "1";
    private static final String KEY_VERSION = "formatVersion";
    private static final String KEY_DAYS_PER_SEASON = "daysPerSeason";
    private static final String KEY_ABSOLUTE_DAY = "absoluteDay";
    private static final String KEY_LAST_WORLD_DAY = "lastObservedWorldDay";

    private SeasonStateStore() {}

    public record Snapshot(SeasonCalendar calendar, long lastObservedWorldDay) {
        public Snapshot {
            Objects.requireNonNull(calendar, "calendar");
            if (lastObservedWorldDay < 0) {
                throw new IllegalArgumentException("lastObservedWorldDay cannot be negative");
            }
        }

        public SeasonClock createClock() {
            return new SeasonClock(
                    new SeasonCalendar(calendar.daysPerSeason(), calendar.absoluteDay()),
                    lastObservedWorldDay
            );
        }
    }

    public static Snapshot load(Path file, int defaultDaysPerSeason) throws IOException {
        Objects.requireNonNull(file, "file");
        if (defaultDaysPerSeason < 1) {
            throw new IllegalArgumentException("defaultDaysPerSeason must be positive");
        }
        if (!Files.exists(file)) {
            return new Snapshot(new SeasonCalendar(defaultDaysPerSeason, 0), 0);
        }

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(file)) {
            properties.load(input);
        }

        String version = properties.getProperty(KEY_VERSION);
        if (!FORMAT_VERSION.equals(version)) {
            throw new IOException("Unsupported season state format: " + version);
        }

        try {
            int days = Integer.parseInt(properties.getProperty(KEY_DAYS_PER_SEASON));
            long absoluteDay = Long.parseLong(properties.getProperty(KEY_ABSOLUTE_DAY));
            long lastWorldDay = Long.parseLong(properties.getProperty(KEY_LAST_WORLD_DAY));
            return new Snapshot(new SeasonCalendar(days, absoluteDay), lastWorldDay);
        } catch (NumberFormatException | NullPointerException | IllegalArgumentException exception) {
            throw new IOException("Season state file contains invalid values", exception);
        }
    }

    public static void save(Path file, SeasonClock clock) throws IOException {
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(clock, "clock");
        Path absolute = file.toAbsolutePath();
        Path parent = absolute.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        Properties properties = new Properties();
        properties.setProperty(KEY_VERSION, FORMAT_VERSION);
        properties.setProperty(KEY_DAYS_PER_SEASON,
                Integer.toString(clock.calendar().daysPerSeason()));
        properties.setProperty(KEY_ABSOLUTE_DAY,
                Long.toString(clock.calendar().absoluteDay()));
        properties.setProperty(KEY_LAST_WORLD_DAY,
                Long.toString(clock.lastObservedWorldDay()));

        Path temporary = Files.createTempFile(parent, "living-seasons-", ".tmp");
        try {
            try (OutputStream output = Files.newOutputStream(temporary)) {
                properties.store(output, "Living Seasons world state");
            }
            try {
                Files.move(temporary, absolute,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                        java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, absolute,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
