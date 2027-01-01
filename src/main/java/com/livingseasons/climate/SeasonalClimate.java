package com.livingseasons.climate;

import com.livingseasons.season.Season;

import java.util.Objects;

/**
 * Deterministic ambient-temperature model. Inputs are supplied by the
 * Minecraft integration layer, keeping the calculation independently testable.
 */
public final class SeasonalClimate {
    private SeasonalClimate() {}

    public record Conditions(
            Season season,
            double biomeTemperature,
            int altitude,
            boolean night,
            Weather weather,
            double windStrength,
            boolean nearHeatSource
    ) {
        public Conditions {
            Objects.requireNonNull(season, "season");
            Objects.requireNonNull(weather, "weather");
            if (altitude < -64 || altitude > 1024) {
                throw new IllegalArgumentException("altitude is outside supported world bounds");
            }
            if (!Double.isFinite(biomeTemperature)) {
                throw new IllegalArgumentException("biomeTemperature must be finite");
            }
            if (!Double.isFinite(windStrength) || windStrength < 0 || windStrength > 1) {
                throw new IllegalArgumentException("windStrength must be between 0 and 1");
            }
        }
    }

    public enum Weather { CLEAR, RAIN, SNOW, BLIZZARD }

    public record Result(double airTemperature, double windChill, boolean freezing) {}

    public static Result calculate(Conditions conditions) {
        Objects.requireNonNull(conditions, "conditions");
        double seasonal = switch (conditions.season()) {
            case SPRING -> 4.0;
            case SUMMER -> 10.0;
            case AUTUMN -> -1.0;
            case WINTER -> -10.0;
        };
        double altitude = Math.max(0, conditions.altitude()) * 0.0065;
        double time = conditions.night() ? -4.0 : 0.0;
        double weather = switch (conditions.weather()) {
            case CLEAR -> 0.0;
            case RAIN -> -2.0;
            case SNOW -> -5.0;
            case BLIZZARD -> -9.0;
        };
        double heat = conditions.nearHeatSource() ? 5.0 : 0.0;
        double air = conditions.biomeTemperature() * 10.0 + seasonal - altitude + time + weather + heat;
        double windChill = air - (conditions.windStrength() * (conditions.weather() == Weather.BLIZZARD ? 12.0 : 5.0));
        return new Result(air, windChill, windChill <= 0.0);
    }
}
