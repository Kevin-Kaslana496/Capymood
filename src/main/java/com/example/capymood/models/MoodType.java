package com.example.capymood.models;

public enum MoodType {
    VERY_HAPPY(5, "Very Happy", "😄"),
    HAPPY(4, "Happy", "🙂"),
    NEUTRAL(3, "Neutral", "😐"),
    SAD(2, "Sad", "😢"),
    ANXIOUS(1, "Anxious", "😰");

    private final int code;
    private final String display;
    private final String emoji;

    MoodType(int code, String display, String emoji) {
        this.code = code;
        this.display = display;
        this.emoji = emoji;
    }

    public int getCode() { return code; }
    public String getDisplay() { return display; }
    public String getEmoji() { return emoji; }

    public static MoodType fromCode(int code) {
        for (MoodType m : values()) if (m.code == code) return m;
        return NEUTRAL;
    }
}