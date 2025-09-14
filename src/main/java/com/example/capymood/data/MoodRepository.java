package com.example.capymood.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.capymood.models.MoodEntry;
import com.example.capymood.models.MoodType;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class MoodRepository {
    private final MoodDbHelper helper;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ISO_LOCAL_DATE;

    public MoodRepository(Context ctx) {
        this.helper = new MoodDbHelper(ctx.getApplicationContext());
    }

    public void saveMood(MoodEntry entry) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(MoodDbHelper.COL_DATE, entry.getDate().format(FMT));
        cv.put(MoodDbHelper.COL_MOOD, entry.getMood().getCode());
        // Insert or replace today’s entry
        db.insertWithOnConflict(MoodDbHelper.TABLE, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public MoodEntry getMood(LocalDate date) {
        SQLiteDatabase db = helper.getReadableDatabase();
        String[] cols = { MoodDbHelper.COL_DATE, MoodDbHelper.COL_MOOD };
        String[] args = { date.format(FMT) };
        try (Cursor c = db.query(MoodDbHelper.TABLE, cols, MoodDbHelper.COL_DATE + "=?",
                args, null, null, null)) {
            if (c.moveToFirst()) {
                int code = c.getInt(1);
                return new MoodEntry(date, MoodType.fromCode(code));
            }
        }
        return null;
    }

    public List<MoodEntry> getAll() {
        SQLiteDatabase db = helper.getReadableDatabase();
        List<MoodEntry> out = new ArrayList<>();
        try (Cursor c = db.query(MoodDbHelper.TABLE,
                new String[]{MoodDbHelper.COL_DATE, MoodDbHelper.COL_MOOD},
                null, null, null, null, MoodDbHelper.COL_DATE + " DESC")) {
            while (c.moveToNext()) {
                LocalDate d = LocalDate.parse(c.getString(0), FMT);
                MoodType mood = MoodType.fromCode(c.getInt(1));
                out.add(new MoodEntry(d, mood));
            }
        }
        return out;
    }

    public List<MoodEntry> getBetween(LocalDate start, LocalDate end) {
        SQLiteDatabase db = helper.getReadableDatabase();
        List<MoodEntry> out = new ArrayList<>();
        String sql = "SELECT " + MoodDbHelper.COL_DATE + ", " + MoodDbHelper.COL_MOOD +
                " FROM " + MoodDbHelper.TABLE +
                " WHERE " + MoodDbHelper.COL_DATE + " BETWEEN ? AND ?" +
                " ORDER BY " + MoodDbHelper.COL_DATE + " ASC";
        try (Cursor c = db.rawQuery(sql, new String[]{ start.format(FMT), end.format(FMT) })) {
            while (c.moveToNext()) {
                LocalDate d = LocalDate.parse(c.getString(0), FMT);
                MoodType mood = MoodType.fromCode(c.getInt(1));
                out.add(new MoodEntry(d, mood));
            }
        }
        return out;
    }

    /** Counts of each mood between dates (inclusive). */
    public Map<MoodType, Integer> countBetween(LocalDate start, LocalDate end) {
        Map<MoodType, Integer> counts = new EnumMap<>(MoodType.class);
        for (MoodType m : MoodType.values()) counts.put(m, 0);

        String sql = "SELECT " + MoodDbHelper.COL_MOOD + ", COUNT(*)" +
                " FROM " + MoodDbHelper.TABLE +
                " WHERE " + MoodDbHelper.COL_DATE + " BETWEEN ? AND ?" +
                " GROUP BY " + MoodDbHelper.COL_MOOD;

        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery(sql, new String[]{ start.format(FMT), end.format(FMT) })) {
            while (c.moveToNext()) {
                int code = c.getInt(0);
                int cnt = c.getInt(1);
                MoodType mood = MoodType.fromCode(code);
                counts.put(mood, cnt);
            }
        }
        return counts;
    }
}