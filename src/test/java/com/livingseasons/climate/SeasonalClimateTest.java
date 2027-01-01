package com.livingseasons.climate;

import com.livingseasons.season.Season;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SeasonalClimateTest {
    @Test
    void summerIsWarmerThanWinterUnderIdenticalConditions() {
        var summer = SeasonalClimate.calculate(new SeasonalClimate.Conditions(
                Season.SUMMER, 0.8, 64, false, SeasonalClimate.Weather.CLEAR, 0, false));
        var winter = SeasonalClimate.calculate(new SeasonalClimate.Conditions(
                Season.WINTER, 0.8, 64, false, SeasonalClimate.Weather.CLEAR, 0, false));
        assertTrue(summer.airTemperature() > winter.airTemperature());
    }

    @Test
    void altitudeAndNightReduceTemperature() {
        var lowDay = SeasonalClimate.calculate(new SeasonalClimate.Conditions(
                Season.SPRING, 0.5, 64, false, SeasonalClimate.Weather.CLEAR, 0, false));
        var highNight = SeasonalClimate.calculate(new SeasonalClimate.Conditions(
                Season.SPRING, 0.5, 300, true, SeasonalClimate.Weather.CLEAR, 0, false));
        assertTrue(highNight.airTemperature() < lowDay.airTemperature());
    }

    @Test
    void blizzardAndWindIncreaseFreezingRisk() {
        var calm = SeasonalClimate.calculate(new SeasonalClimate.Conditions(
                Season.WINTER, 0.2, 64, false, SeasonalClimate.Weather.SNOW, 0, false));
        var storm = SeasonalClimate.calculate(new SeasonalClimate.Conditions(
                Season.WINTER, 0.2, 64, false, SeasonalClimate.Weather.BLIZZARD, 1, false));
        assertTrue(storm.windChill() < calm.windChill());
        assertTrue(storm.freezing());
    }

    @Test
    void nearbyHeatSourceRaisesAirTemperature() {
        var cold = SeasonalClimate.calculate(new SeasonalClimate.Conditions(
                Season.WINTER, 0.1, 64, true, SeasonalClimate.Weather.SNOW, 0, false));
        var warm = SeasonalClimate.calculate(new SeasonalClimate.Conditions(
                Season.WINTER, 0.1, 64, true, SeasonalClimate.Weather.SNOW, 0, true));
        assertEquals(5.0, warm.airTemperature() - cold.airTemperature(), 0.0001);
    }

    @Test
    void rejectsInvalidWindStrength() {
        assertThrows(IllegalArgumentException.class, () -> new SeasonalClimate.Conditions(
                Season.SPRING, 0.5, 64, false, SeasonalClimate.Weather.CLEAR, 1.1, false));
    }
}
