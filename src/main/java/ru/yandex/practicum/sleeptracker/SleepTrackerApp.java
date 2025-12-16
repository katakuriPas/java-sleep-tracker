package ru.yandex.practicum.sleeptracker;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

public class SleepTrackerApp {

    private static final String DEFAULT_FILE_PATH = "C:\\Users\\Pablo\\dev\\java-sleep-tracker\\src\\main\\resources\\sleep_log.txt";

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yy HH:mm");

    private static final List<Function<List<SleepingSession>, SleepAnalysisResult>> ANALYSIS_FUNCTIONS = Arrays.asList(
            sessions ->
                    new SleepAnalysisResult("Общее количество сессий сна", sessions.size()),
            new MinSleepDurationFunction(),
            new MaxSleepDurationFunction(),
            new AvgSleepDurationFunction(),
            new BadSleepCountFunction(),
            new SleeplessNightsCountFunction(),
            new ChronotypeClassifierFunction()
    );

    public static void main(String[] args) {

        String filePath = DEFAULT_FILE_PATH;

        List<SleepingSession> sessions;
        try {
            sessions = loadSleepSessions(filePath);
        } catch (Exception e) {
            System.err.println("Ошибка при чтении файла '" + filePath + "': " + e.getMessage());
            return;
        }

        if (sessions.isEmpty()) {
            System.out.println("Файл пуст или не содержит данных.");
            return;
        }

        ANALYSIS_FUNCTIONS.stream()
                .map(func -> func.apply(sessions))
                .forEach(result -> System.out.println(result.getDescription() + ": " + result.getValue()));
    }

    private static List<SleepingSession> loadSleepSessions(String filePath) throws IOException {
        return Files.lines(Paths.get(filePath))
                .filter(line -> !line.trim().isEmpty())
                .map(SleepTrackerApp::parseLine)
                .collect(Collectors.toList());
    }

    private static SleepingSession parseLine(String line) {
        String[] parts = line.split(";");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Некорректный формат строки: " + line);
        }

        LocalDateTime start = LocalDateTime.parse(parts[0], FORMATTER);
        LocalDateTime end = LocalDateTime.parse(parts[1], FORMATTER);
        SleepQuality quality = SleepQuality.valueOf(parts[2].trim());

        return new SleepingSession(start, end, quality);
    }
}
