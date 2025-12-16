package ru.yandex.practicum.sleeptracker;

import ru.yandex.practicum.sleeptracker.SleepAnalysisResult;
import ru.yandex.practicum.sleeptracker.SleepingSession;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ChronotypeClassifierFunction implements Function<List<SleepingSession>, SleepAnalysisResult> {

    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {
        if (sessions == null || sessions.isEmpty()) {
            return new SleepAnalysisResult("Хронотип", "Недостаточно данных");
        }

        int owl = 0;
        int lark = 0;
        int dove = 0;

        for (SleepingSession session : sessions) {
            if (!isNightSession(session)) {
                continue;
            }

            LocalTime bedtime = session.getSleepStart().toLocalTime();
            LocalTime wakeup = session.getSleepEnd().toLocalTime();

            boolean isOwl = bedtime.isAfter(LocalTime.of(23, 0)) && wakeup.isAfter(LocalTime.of(9, 0));
            boolean isLark = !bedtime.isAfter(LocalTime.of(22, 0)) && !wakeup.isAfter(LocalTime.of(7, 0));

            if (isOwl) {
                owl++;
            } else if (isLark) {
                lark++;
            } else {
                dove++;
            }
        }

        if (owl + lark + dove == 0) {
            return new SleepAnalysisResult("Хронотип", "Недостаточно данных");
        }

        String chronotype;
        if (owl > lark && owl > dove) {
            chronotype = "Сова";
        } else if (lark > owl && lark > dove) {
            chronotype = "Жаворонок";
        } else {
            chronotype = "Голубь";
        }

        return new SleepAnalysisResult("Хронотип", chronotype);
    }

    private boolean isNightSession(SleepingSession session) {
        LocalDateTime start = session.getSleepStart();
        LocalDateTime end = session.getSleepEnd();

        // Ночь, соответствующая дню пробуждения
        LocalDate nightDate = end.toLocalDate();
        LocalDateTime nightStart = nightDate.atStartOfDay();      // 00:00
        LocalDateTime nightEnd = nightDate.atTime(6, 0);          // 06:00

        if (start.isBefore(nightEnd) && end.isAfter(nightStart)) {
            return true;
        }

        // Ночь накануне
        nightDate = nightDate.minusDays(1);
        nightStart = nightDate.atStartOfDay();
        nightEnd = nightDate.atTime(6, 0);

        return start.isBefore(nightEnd) && end.isAfter(nightStart);
    }
}