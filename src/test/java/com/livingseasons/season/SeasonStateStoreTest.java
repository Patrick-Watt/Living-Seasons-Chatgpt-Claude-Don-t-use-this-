package com.livingseasons.season;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class SeasonStateStoreTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void missingFileCreatesDefaultSnapshot() throws IOException {
        var snapshot = SeasonStateStore.load(temporaryDirectory.resolve("season.properties"), 24);
        assertEquals(24, snapshot.calendar().daysPerSeason());
        assertEquals(0, snapshot.calendar().absoluteDay());
        assertEquals(0, snapshot.lastObservedWorldDay());
    }

    @Test
    void savesAndRestoresCalendarAndWorldDay() throws IOException {
        var clock = new SeasonClock(new SeasonCalendar(12, 29), 840);
        Path file = temporaryDirectory.resolve("nested/season.properties");
        SeasonStateStore.save(file, clock);

        var loaded = SeasonStateStore.load(file, 24);
        assertEquals(12, loaded.calendar().daysPerSeason());
        assertEquals(29, loaded.calendar().absoluteDay());
        assertEquals(840, loaded.lastObservedWorldDay());

        var restoredClock = loaded.createClock();
        assertEquals(1, restoredClock.observeWorldDay(841));
        assertEquals(30, restoredClock.calendar().absoluteDay());
    }

    @Test
    void rejectsUnsupportedFileVersion() throws IOException {
        Path file = temporaryDirectory.resolve("season.properties");
        Files.writeString(file, "formatVersion=99\n");
        assertThrows(IOException.class, () -> SeasonStateStore.load(file, 24));
    }

    @Test
    void rejectsMalformedStateValues() throws IOException {
        Path file = temporaryDirectory.resolve("season.properties");
        Files.writeString(file, """
                formatVersion=1
                daysPerSeason=0
                absoluteDay=abc
                lastObservedWorldDay=10
                """);
        assertThrows(IOException.class, () -> SeasonStateStore.load(file, 24));
    }
}
