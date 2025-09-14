package com.example.capymood.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class MoodDbHelper extends SQLiteOpenHelper {
    public static final String DB_NAME = "capymood.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE = "mood_entries";
    public static final String COL_DATE = "date";  // TEXT yyyy-MM-dd (PRIMARY KEY)
    public static final String COL_MOOD = "mood";  // INTEGER (MoodType code)

    public MoodDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE " + TABLE + " (" +
                        COL_DATE + " TEXT PRIMARY KEY, " +
                        COL_MOOD + " INTEGER NOT NULL)"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }
}
