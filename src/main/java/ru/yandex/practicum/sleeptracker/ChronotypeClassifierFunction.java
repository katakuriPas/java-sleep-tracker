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

    private static final LocalTime OWL_SLEEP_TIME = LocalTime.of(23,0);
    private static final LocalTime OWL_WAKE_TIME = LocalTime.of(9,0);
    private static final LocalTime LARK_SLEEP_TIME = LocalTime.of(22,0);
    private static final LocalTime LARK_WAKE_TIME = LocalTime.of(7,0);

    private static final String CHRONOTYPE_OWL = "Сова";
    private static final String CHRONOTYPE_LARK = "Жаворонок";
    private static final String CHRONOTYPE_DOVE = "Голубь";
    private static final String CHRONOTYPE_INSUFFICIENT = "Недостаточно данных";

    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {
        if (sessions == null || sessions.isEmpty()) {
            return new SleepAnalysisResult("Хронотип", CHRONOTYPE_INSUFFICIENT);
        }

        List<String> chronotypes = sessions.stream()
                .filter(this::isNightSession)
                .map(this::classifySession)
                .collect(Collectors.toList());

        if (chronotypes.isEmpty()) {
            return new SleepAnalysisResult("Хронотип", CHRONOTYPE_INSUFFICIENT);
        }

        long ownCount = chronotypes.stream().filter(CHRONOTYPE_OWL::equals).count();
        long larkCount = chronotypes.stream().filter(CHRONOTYPE_LARK::equals).count();
        long doveCount = chronotypes.stream().filter(CHRONOTYPE_DOVE::equals).count();

        String resultChronotype;

        if (ownCount > larkCount && ownCount > doveCount) {
            resultChronotype = CHRONOTYPE_OWL;
        } else if (larkCount > ownCount && larkCount > doveCount) {
            resultChronotype = CHRONOTYPE_LARK;
        } else  {
            resultChronotype = CHRONOTYPE_DOVE;
        }

        return new SleepAnalysisResult("Хронотип", resultChronotype);
    }

    private boolean isNightSession(SleepingSession session) {
        LocalDateTime start = session.getSleepStart();
        LocalDateTime end = session.getSleepEnd();

        // Ночь, связанная с днём засыпания
        LocalDate night1 = start.toLocalDate();
        LocalDateTime night1Start = night1.atStartOfDay();      // 00:00
        LocalDateTime night1End = night1.atTime(6, 0);          // 06:00

        if (start.isBefore(night1End) && end.isAfter(night1Start)) {
            return true;
        }

        // Ночь, связанная с днём пробуждения (если сон перешёл через полночь)
        LocalDate night2 = end.toLocalDate();
        LocalDateTime night2Start = night2.atStartOfDay();     // 00:00
        LocalDateTime night2End = night2.atTime(6, 0);         // 06:00

        return start.isBefore(night2End) && end.isAfter(night2Start);
    }

    private String classifySession(SleepingSession session) {
        LocalTime bedtime = session.getSleepStart().toLocalTime();
        LocalTime wakeup = session.getSleepEnd().toLocalTime();

        boolean isOwl = bedtime.isAfter(OWL_SLEEP_TIME) && wakeup.isAfter(OWL_WAKE_TIME);
        boolean isLark = !bedtime.isAfter(LARK_SLEEP_TIME) && !wakeup.isAfter(LARK_WAKE_TIME);

        if (isOwl) {
            return CHRONOTYPE_OWL;
        } else if (isLark) {
            return CHRONOTYPE_LARK;
        } else {
            return CHRONOTYPE_DOVE;
        }
    }

}