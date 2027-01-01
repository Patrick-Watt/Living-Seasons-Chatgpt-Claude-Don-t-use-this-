package com.livingseasons.season;

import com.livingseasons.LivingSeasons;
import com.livingseasons.config.SeasonSettings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.file.Path;

/** Owns the live season clock for the active Minecraft server. */
public final class SeasonRuntime {
    private static SeasonClock clock;
    private static Path stateFile;

    private SeasonRuntime() {}

    public static void start(MinecraftServer server) {
        long worldDay = currentWorldDay(server);
        stateFile = server.getWorldPath(LevelResource.ROOT)
                .resolve("data")
                .resolve("living-seasons.properties");
        try {
            SeasonStateStore.Snapshot snapshot = SeasonStateStore.load(
                    stateFile, SeasonSettings.defaults().daysPerSeason());
            clock = snapshot.createClock();
            // World time may have advanced while the server was offline or been edited.
            clock.rebaseWorldDay(worldDay);
            save();
            LivingSeasons.LOGGER.info("Loaded season {} day {} (year {})",
                    clock.calendar().season(), clock.calendar().dayOfSeason(),
                    clock.calendar().year());
        } catch (IOException | IllegalArgumentException exception) {
            LivingSeasons.LOGGER.error("Could not load season state; starting a fresh calendar", exception);
            clock = new SeasonClock(new SeasonCalendar(), worldDay);
            save();
        }
    }

    public static void tick(MinecraftServer server) {
        if (clock == null) return;
        long advanced = clock.observeWorldDay(currentWorldDay(server));
        if (advanced > 0) {
            LivingSeasons.LOGGER.info("Season calendar advanced by {} day(s): {} day {}",
                    advanced, clock.calendar().season(), clock.calendar().dayOfSeason());
            save();
        }
    }

    public static void stop() {
        save();
        clock = null;
        stateFile = null;
    }

    public static SeasonCalendar calendar() {
        if (clock == null) throw new IllegalStateException("Season runtime is not initialized");
        return clock.calendar();
    }

    public static void setSeason(Season season) {
        SeasonCalendar calendar = calendar();
        long daysPerYear = (long) calendar.daysPerSeason() * 4L;
        long yearStart = ((calendar.year() - 1L) * daysPerYear);
        calendar.setAbsoluteDay(yearStart + (long) season.ordinal() * calendar.daysPerSeason());
        save();
    }

    public static void setAbsoluteDay(long day) {
        calendar().setAbsoluteDay(day);
        save();
    }

    public static void setDaysPerSeason(int days) {
        calendar().setDaysPerSeason(days);
        save();
    }

    public static void save() {
        if (clock == null || stateFile == null) return;
        try {
            SeasonStateStore.save(stateFile, clock);
        } catch (IOException exception) {
            LivingSeasons.LOGGER.error("Could not save season state", exception);
        }
    }

    private static long currentWorldDay(MinecraftServer server) {
        return Math.max(0L, server.overworld().getLevelData().getDayTime() / 24_000L);
    }
}
