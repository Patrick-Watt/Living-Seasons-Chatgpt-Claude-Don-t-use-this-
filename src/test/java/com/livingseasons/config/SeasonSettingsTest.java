package com.livingseasons.config;

import org.junit.jupiter.api.Test;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class SeasonSettingsTest {
    @Test
    void defaultsToTwentyFourDaySeasonsAndEnabledSystems() {
        SeasonSettings settings = SeasonSettings.defaults();
        assertEquals(24, settings.daysPerSeason());
        assertTrue(settings.seasonalDaylight());
        assertTrue(settings.seasonalWeather());
        assertTrue(settings.temperatureSystem());
    }

    @Test
    void readsAndWritesProperties() {
        Properties source = new Properties();
        source.setProperty("daysPerSeason", "30");
        source.setProperty("seasonalDaylight", "false");
        source.setProperty("seasonalWeather", "true");
        source.setProperty("temperatureSystem", "false");

        SeasonSettings settings = SeasonSettings.fromProperties(source);
        assertEquals(30, settings.daysPerSeason());
        assertFalse(settings.seasonalDaylight());
        assertTrue(settings.seasonalWeather());
        assertFalse(settings.temperatureSystem());

        assertEquals(source, settings.toProperties());
    }

    @Test
    void malformedValuesFallBackSafely() {
        Properties source = new Properties();
        source.setProperty("daysPerSeason", "not-a-number");
        source.setProperty("seasonalDaylight", "sometimes");
        SeasonSettings settings = SeasonSettings.fromProperties(source);
        assertEquals(24, settings.daysPerSeason());
        assertTrue(settings.seasonalDaylight());
    }

    @Test
    void rejectsOutOfRangeSeasonLengths() {
        assertThrows(IllegalArgumentException.class,
                () -> new SeasonSettings(0, true, true, true));
        assertThrows(IllegalArgumentException.class,
                () -> new SeasonSettings(366, true, true, true));
    }
}
