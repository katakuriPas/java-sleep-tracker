package ru.yandex.practicum.sleeptracker;

public class SleepAnalysisResult {
    private final String description;
    private final String value;

    public SleepAnalysisResult(String description, Object value) {
        this.description = description;
        this.value = String.valueOf(value);
    }

    public String getDescription() {
        return description;
    }

    public String getValue() {
        return value;
    }
}