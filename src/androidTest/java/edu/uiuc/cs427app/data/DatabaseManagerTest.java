package edu.uiuc.cs427app.data;

import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class DatabaseManagerTest {

    private Context context;
    private long userId;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();

        // Create a unique username for each test run
        ContentValues values = new ContentValues();
        String uniqueUsername = "test_user_" + System.currentTimeMillis();
        values.put(AppContract.UserEntry.COLUMN_USERNAME, uniqueUsername);
        values.put(AppContract.UserEntry.COLUMN_THEME_BG, "#FFFFFF");
        values.put(AppContract.UserEntry.COLUMN_THEME_TEXT, "#000000");

        // Perform a single insert
        Uri uri = context.getContentResolver().insert(AppContract.UserEntry.CONTENT_URI, values);

        // Extract the userId safely
        userId = uri != null ? ContentUris.parseId(uri) : -1;

        assertTrue("User should be inserted successfully", userId > 0);
    }


    @After
    public void tearDown() {
        DatabaseManager.deleteUser(context, userId);
    }

    @Test
    public void testAddCity() {
        long cityId = DatabaseManager.addCity(context, userId, "Chicago");
        assertTrue("City should be inserted", cityId > 0);

        Cursor cursor = DatabaseManager.getCitiesForUser(context, userId);
        assertTrue("City should be retrievable", cursor.moveToFirst());
        assertEquals("Chicago",
                cursor.getString(cursor.getColumnIndexOrThrow(AppContract.CityEntry.COLUMN_CITY_NAME)));
        cursor.close();
    }

    @Test
    public void testRemoveCity() {
        DatabaseManager.addCity(context, userId, "Los Angeles");
        int rows = DatabaseManager.removeCity(context, userId, "Los Angeles");
        assertEquals("One row should be deleted", 1, rows);
    }

    @Test
    public void testClearCitiesForUser() {
        DatabaseManager.addCity(context, userId, "Boston");
        DatabaseManager.addCity(context, userId, "New York");

        int cleared = DatabaseManager.clearCitiesForUser(context, userId);
        assertTrue("At least two cities should be deleted", cleared >= 2);
    }
}
