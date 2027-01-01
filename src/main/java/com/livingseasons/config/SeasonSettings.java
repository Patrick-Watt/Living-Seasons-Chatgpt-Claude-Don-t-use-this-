package com.livingseasons.config;

import java.util.Properties;

/**
 * Validated settings for the season cycle.
 *
 * This class deliberately has no Minecraft dependencies so defaults and
 * configuration parsing can be tested without starting a game.
 */
public record SeasonSettings(int daysPerSeason, boolean seasonalDaylight,
                             boolean seasonalWeather, boolean temperatureSystem) {
    public static final int DEFAULT_DAYS_PER_SEASON = 24;
    public static final int MIN_DAYS_PER_SEASON = 1;
    public static final int MAX_DAYS_PER_SEASON = 365;

    public SeasonSettings {
        if (daysPerSeason < MIN_DAYS_PER_SEASON || daysPerSeason > MAX_DAYS_PER_SEASON) {
            throw new IllegalArgumentException("daysPerSeason must be between "
                    + MIN_DAYS_PER_SEASON + " and " + MAX_DAYS_PER_SEASON);
        }
    }

    public static SeasonSettings defaults() {
        return new SeasonSettings(DEFAULT_DAYS_PER_SEASON, true, true, true);
    }

    /** Loads settings, using safe defaults for missing or malformed values. */
    public static SeasonSettings fromProperties(Properties properties) {
        SeasonSettings defaults = defaults();
        int days = parseDays(properties.getProperty("daysPerSeason"), defaults.daysPerSeason());
        return new SeasonSettings(
                days,
                parseBoolean(properties.getProperty("seasonalDaylight"), defaults.seasonalDaylight()),
                parseBoolean(properties.getProperty("seasonalWeather"), defaults.seasonalWeather()),
                parseBoolean(properties.getProperty("temperatureSystem"), defaults.temperatureSystem())
        );
    }

    public Properties toProperties() {
        Properties properties = new Properties();
        properties.setProperty("daysPerSeason", Integer.toString(daysPerSeason));
        properties.setProperty("seasonalDaylight", Boolean.toString(seasonalDaylight));
        properties.setProperty("seasonalWeather", Boolean.toString(seasonalWeather));
        properties.setProperty("temperatureSystem", Boolean.toString(temperatureSystem));
        return properties;
    }

    private static int parseDays(String value, int fallback) {
        if (value == null) return fallback;
        try {
            int parsed = Integer.parseInt(value.trim());
            return parsed >= MIN_DAYS_PER_SEASON && parsed <= MAX_DAYS_PER_SEASON
                    ? parsed : fallback;
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static boolean parseBoolean(String value, boolean fallback) {
        if (value == null) return fallback;
        if ("true".equalsIgnoreCase(value.trim())) return true;
        if ("false".equalsIgnoreCase(value.trim())) return false;
        return fallback;
    }
}
