package com.example.capymood;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.capymood.data.MoodRepository;
import com.example.capymood.models.MoodEntry;
import com.example.capymood.models.MoodType;

import java.time.LocalDate;

public class MainActivity extends AppCompatActivity {

    private MoodRepository repo;
    private TextView textTodayMood;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        repo = new MoodRepository(this);
        textTodayMood = findViewById(R.id.textTodayMood);

        // Buttons
        Button btnVeryHappy = findViewById(R.id.btnVeryHappy);
        Button btnHappy     = findViewById(R.id.btnHappy);
        Button btnNeutral   = findViewById(R.id.btnNeutral);
        Button btnSad       = findViewById(R.id.btnSad);
        Button btnAnxious   = findViewById(R.id.btnAnxious);

        View.OnClickListener saver = v -> {
            MoodType mood;
            int id = v.getId();
            if (id == R.id.btnVeryHappy) mood = MoodType.VERY_HAPPY;
            else if (id == R.id.btnHappy) mood = MoodType.HAPPY;
            else if (id == R.id.btnNeutral) mood = MoodType.NEUTRAL;
            else if (id == R.id.btnSad) mood = MoodType.SAD;
            else mood = MoodType.ANXIOUS;

            LocalDate today = LocalDate.now();
            repo.saveMood(new MoodEntry(today, mood));
            textTodayMood.setText("Saved today's mood: " + mood.getEmoji() + " " + mood.getDisplay());
        };

        btnVeryHappy.setOnClickListener(saver);
        btnHappy.setOnClickListener(saver);
        btnNeutral.setOnClickListener(saver);
        btnSad.setOnClickListener(saver);
        btnAnxious.setOnClickListener(saver);

        // Calendar & Summary navigation
        findViewById(R.id.btnCalendar).setOnClickListener(v ->
                startActivity(new Intent(this, CalendarActivity.class)));

        findViewById(R.id.btnSummary).setOnClickListener(v ->
                startActivity(new Intent(this, SummaryActivity.class)));

        // If already saved today, show it
        MoodEntry todayEntry = repo.getMood(LocalDate.now());
        if (todayEntry != null) {
            textTodayMood.setText("Today's mood: " + todayEntry.getMood().getEmoji() + " " + todayEntry.getMood().getDisplay());
        }
    }
}
