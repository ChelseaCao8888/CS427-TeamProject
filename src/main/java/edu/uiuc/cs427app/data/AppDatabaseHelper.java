package edu.uiuc.cs427app.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class AppDatabaseHelper extends SQLiteOpenHelper {
    private static final String TAG = "AppDatabaseHelper";
    private static final String DATABASE_NAME = "app.db";
    private static final int DATABASE_VERSION = 7;

    public AppDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override public void onCreate(SQLiteDatabase db) {
        final String SQL_CREATE_USER =
                "CREATE TABLE " + AppContract.UserEntry.TABLE_NAME + " (" +
                        AppContract.UserEntry._ID + " INTEGER PRIMARY KEY, " +
                        AppContract.UserEntry.COLUMN_USERNAME + " TEXT NOT NULL UNIQUE, " +
                        AppContract.UserEntry.COLUMN_THEME_DESC + " TEXT, " +
                        AppContract.UserEntry.COLUMN_THEME_BG + " TEXT NOT NULL, " +
                        AppContract.UserEntry.COLUMN_THEME_TEXT + " TEXT NOT NULL, " +
                        AppContract.UserEntry.COLUMN_THEME_ACCENT + " TEXT, " +
                        AppContract.UserEntry.COLUMN_THEME_HEADER + " TEXT, " +
                        AppContract.UserEntry.COLUMN_THEME_BORDER + " TEXT, " +
                        AppContract.UserEntry.COLUMN_THEME_DECOR + " TEXT" +
                        ");";

        final String SQL_CREATE_CITY =
                "CREATE TABLE " + AppContract.CityEntry.TABLE_NAME + " (" +
                        AppContract.CityEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        AppContract.CityEntry.COLUMN_USER_ID + " INTEGER NOT NULL, " +
                        AppContract.CityEntry.COLUMN_CITY_NAME + " TEXT NOT NULL, " +
                        "FOREIGN KEY(" + AppContract.CityEntry.COLUMN_USER_ID + ") REFERENCES " +
                        AppContract.UserEntry.TABLE_NAME + "(" + AppContract.UserEntry._ID + ") ON DELETE CASCADE" +
                        ");";

        db.execSQL(SQL_CREATE_USER);
        db.execSQL(SQL_CREATE_CITY);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Only modify schema when needed, don’t drop tables automatically
        if (oldVersion < 7) {
            db.execSQL("ALTER TABLE city ADD COLUMN population INTEGER DEFAULT 0");
        }
    }

}
