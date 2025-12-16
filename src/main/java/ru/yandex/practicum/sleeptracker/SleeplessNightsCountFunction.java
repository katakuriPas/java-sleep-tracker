package ru.yandex.practicum.sleeptracker;

import ru.yandex.practicum.sleeptracker.SleepAnalysisResult;
import ru.yandex.practicum.sleeptracker.SleepingSession;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.LongStream;

public class SleeplessNightsCountFunction implements Function<List<SleepingSession>, SleepAnalysisResult> {

    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {
        if (sessions.isEmpty()) {
            return new SleepAnalysisResult("Количество бессонных ночей", 0);
        }

        LocalDate minDate = sessions.stream()
                .map(s -> s.getSleepStart().toLocalDate())
                .min(LocalDate::compareTo)
                .orElse(LocalDate.now());

        LocalDate maxDate = sessions.stream()
                .map(s -> s.getSleepEnd().toLocalDate())
                .max(LocalDate::compareTo)
                .orElse(LocalDate.now());

        int sleeplessNights = 0;
        LocalDate current = minDate;
        while (!current.isAfter(maxDate)) {
            if (!isNightCovered(sessions, current)) {
                sleeplessNights++;
            }
            current = current.plusDays(1);
        }

        return new SleepAnalysisResult("Количество бессонных ночей", sleeplessNights);
    }

    private boolean isNightCovered(List<SleepingSession> sessions, LocalDate nightDate) {
        LocalDateTime nightStart = nightDate.atStartOfDay();      // 00:00
        LocalDateTime nightEnd = nightDate.atTime(6, 0);          // 06:00

        return sessions.stream().anyMatch(session ->
                session.getSleepStart().isBefore(nightEnd) &&
                        session.getSleepEnd().isAfter(nightStart)
        );
    }
}