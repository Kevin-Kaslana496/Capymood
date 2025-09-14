package com.example.capymood.models;
import java.time.LocalDate;

public class MoodEntry {
    private LocalDate date;
    private MoodType mood;

    public MoodEntry(LocalDate date, MoodType mood) {
        this.date = date;
        this.mood = mood;
    }

    public LocalDate getDate() {
        return date;
    }

    public MoodType getMood() {
        return mood;
    }
}