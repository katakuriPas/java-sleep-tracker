package ru.yandex.practicum.sleeptracker;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SleepTrackerAppTest {
    @Test
    void testMinDurationSingleSession() {
        SleepingSession s = new SleepingSession(
                LocalDateTime.of(2025, 10, 1, 23, 0),
                LocalDateTime.of(2025, 10, 2, 7, 0),
                SleepQuality.GOOD
        );
        MinSleepDurationFunction func = new MinSleepDurationFunction();
        SleepAnalysisResult result = func.apply(List.of(s));
        assertEquals("480", result.getValue());
    }

    @Test
    void testMinDurationMultipleSessions() {
        List<SleepingSession> sessions = Arrays.asList(
                new SleepingSession(LocalDateTime.of(2025, 10, 1, 22, 0), LocalDateTime.of(2025, 10, 2, 6, 0), SleepQuality.GOOD),
                new SleepingSession(LocalDateTime.of(2025, 10, 2, 14, 0), LocalDateTime.of(2025, 10, 2, 14, 30), SleepQuality.NORMAL)
        );
        MinSleepDurationFunction func = new MinSleepDurationFunction();
        SleepAnalysisResult result = func.apply(sessions);
        assertEquals("30", result.getValue());
    }

    // === Тесты для MaxSleepDurationFunction ===
    @Test
    void testMaxDurationOneLongSession() {
        SleepingSession s = new SleepingSession(
                LocalDateTime.of(2025, 10, 1, 20, 0),
                LocalDateTime.of(2025, 10, 2, 10, 0),
                SleepQuality.GOOD
        );
        MaxSleepDurationFunction func = new MaxSleepDurationFunction();
        SleepAnalysisResult result = func.apply(List.of(s));
        assertEquals("840", result.getValue());
    }

    @Test
    void testMaxDurationMultipleSessions() {
        List<SleepingSession> sessions = Arrays.asList(
                new SleepingSession(LocalDateTime.of(2025, 10, 1, 23, 0), LocalDateTime.of(2025, 10, 2, 5, 0), SleepQuality.NORMAL),
                new SleepingSession(LocalDateTime.of(2025, 10, 2, 22, 0), LocalDateTime.of(2025, 10, 3, 9, 0), SleepQuality.GOOD)
        );
        MaxSleepDurationFunction func = new MaxSleepDurationFunction();
        SleepAnalysisResult result = func.apply(sessions);
        assertEquals("660", result.getValue());
    }

    // === Тесты для AvgSleepDurationFunction ===
    @Test
    void testAvgEqualDurations() {
        List<SleepingSession> sessions = Arrays.asList(
                new SleepingSession(LocalDateTime.of(2025, 10, 1, 23, 0), LocalDateTime.of(2025, 10, 2, 7, 0), SleepQuality.GOOD),
                new SleepingSession(LocalDateTime.of(2025, 10, 2, 23, 0), LocalDateTime.of(2025, 10, 3, 7, 0), SleepQuality.GOOD)
        );
        AvgSleepDurationFunction func = new AvgSleepDurationFunction();
        SleepAnalysisResult result = func.apply(sessions);
        assertEquals("480.0", result.getValue());
    }

    @Test
    void testAvgDifferentDurations() {
        List<SleepingSession> sessions = Arrays.asList(
                new SleepingSession(LocalDateTime.of(2025, 10, 1, 23, 0), LocalDateTime.of(2025, 10, 2, 5, 0), SleepQuality.NORMAL),
                new SleepingSession(LocalDateTime.of(2025, 10, 2, 2, 0), LocalDateTime.of(2025, 10, 2, 3, 0), SleepQuality.BAD)
        );
        AvgSleepDurationFunction func = new AvgSleepDurationFunction();
        SleepAnalysisResult result = func.apply(sessions);
        assertEquals("210.0", result.getValue());
    }

    // === Тесты для BadSleepCountFunction ===
    @Test
    void testNoBadSleep() {
        List<SleepingSession> sessions = Arrays.asList(
                new SleepingSession(LocalDateTime.of(2025, 10, 1, 23, 0), LocalDateTime.of(2025, 10, 2, 7, 0), SleepQuality.GOOD),
                new SleepingSession(LocalDateTime.of(2025, 10, 2, 14, 0), LocalDateTime.of(2025, 10, 2, 15, 0), SleepQuality.NORMAL)
        );
        BadSleepCountFunction func = new BadSleepCountFunction();
        SleepAnalysisResult result = func.apply(sessions);
        assertEquals("0", result.getValue());
    }

    @Test
    void testSomeBadSleep() {
        List<SleepingSession> sessions = Arrays.asList(
                new SleepingSession(LocalDateTime.of(2025, 10, 1, 23, 0), LocalDateTime.of(2025, 10, 2, 7, 0), SleepQuality.BAD),
                new SleepingSession(LocalDateTime.of(2025, 10, 2, 23, 0), LocalDateTime.of(2025, 10, 3, 7, 0), SleepQuality.BAD)
        );
        BadSleepCountFunction func = new BadSleepCountFunction();
        SleepAnalysisResult result = func.apply(sessions);
        assertEquals("2", result.getValue());
    }

    // === Тесты для SleeplessNightsCountFunction ===

    @Test
    void testSleeplessNight() {
        List<SleepingSession> sessions = List.of(
                new SleepingSession(LocalDateTime.of(2025, 10, 2, 13, 0), LocalDateTime.of(2025, 10, 2, 15, 0), SleepQuality.NORMAL)
        );
        SleeplessNightsCountFunction func = new SleeplessNightsCountFunction();
        SleepAnalysisResult result = func.apply(sessions);
        assertEquals("1", result.getValue());
    }

    @Test
    void testSleepFrom2amTo7amCoversNight() {
        List<SleepingSession> sessions = List.of(
                new SleepingSession(LocalDateTime.of(2025, 10, 2, 2, 0), LocalDateTime.of(2025, 10, 2, 7, 0), SleepQuality.NORMAL)
        );
        SleeplessNightsCountFunction func = new SleeplessNightsCountFunction();
        SleepAnalysisResult result = func.apply(sessions);
        assertEquals("0", result.getValue());
    }

    @Test
    void testMultipleNightsOneSleepless() {
        List<SleepingSession> sessions = Arrays.asList(
                new SleepingSession(LocalDateTime.of(2025, 10, 1, 23, 0), LocalDateTime.of(2025, 10, 2, 6, 0), SleepQuality.GOOD),
                new SleepingSession(LocalDateTime.of(2025, 10, 2, 14, 0), LocalDateTime.of(2025, 10, 2, 15, 0), SleepQuality.NORMAL),
                new SleepingSession(LocalDateTime.of(2025, 10, 3, 1, 0), LocalDateTime.of(2025, 10, 3, 5, 0), SleepQuality.GOOD)
        );
        SleeplessNightsCountFunction func = new SleeplessNightsCountFunction();
        SleepAnalysisResult result = func.apply(sessions);
        assertEquals("1", result.getValue());
    }

    // === Тесты для ChronotypeClassifierFunction ===
    @Test
    void testOwlDominates() {
        List<SleepingSession> sessions = Arrays.asList(
                new SleepingSession(LocalDateTime.of(2025, 10, 1, 23, 30), LocalDateTime.of(2025, 10, 2, 9, 30), SleepQuality.GOOD),
                new SleepingSession(LocalDateTime.of(2025, 10, 2, 23, 15), LocalDateTime.of(2025, 10, 3, 10, 0), SleepQuality.NORMAL)
        );
        ChronotypeClassifierFunction func = new ChronotypeClassifierFunction();
        SleepAnalysisResult result = func.apply(sessions);
        assertEquals("Сова", result.getValue());
    }

    @Test
    void testLarkAndDoveEqual_GoalDove() {
        List<SleepingSession> sessions = Arrays.asList(
                new SleepingSession(LocalDateTime.of(2025, 10, 1, 21, 0), LocalDateTime.of(2025, 10, 2, 6, 0), SleepQuality.GOOD),
                new SleepingSession(LocalDateTime.of(2025, 10, 2, 23, 0), LocalDateTime.of(2025, 10, 3, 8, 0), SleepQuality.NORMAL)
        );
        ChronotypeClassifierFunction func = new ChronotypeClassifierFunction();
        SleepAnalysisResult result = func.apply(sessions);
        assertEquals("Голубь", result.getValue());
    }
}