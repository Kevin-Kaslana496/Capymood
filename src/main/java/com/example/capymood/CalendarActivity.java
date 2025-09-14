package com.example.capymood;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.capymood.data.MoodRepository;
import com.example.capymood.models.MoodEntry;

import java.util.ArrayList;
import java.util.List;

public class CalendarActivity extends AppCompatActivity {
    private MoodRepository repo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        repo = new MoodRepository(this);
        ListView list = findViewById(R.id.listViewMoods);

        List<MoodEntry> all = repo.getAll();
        List<String> rows = new ArrayList<>(all.size());
        for (MoodEntry e : all) {
            rows.add(e.getDate().toString() + " — " + e.getMood().getEmoji() + " " + e.getMood().getDisplay());
        }

        list.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rows));
    }
}