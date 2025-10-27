package edu.uiuc.cs427app.data;

import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;

import edu.uiuc.cs427app.data.AppContract;

public class DatabaseManager {


    // =======================================================
    // CITY MANAGEMENT OPERATIONS
    // =======================================================

    /**
     * Adds a city to a user's list (R2, UC3)
     */
    public static long addCity(Context context, long userId, String cityName) {
        ContentValues values = new ContentValues();
        values.put(AppContract.CityEntry.COLUMN_USER_ID, userId);
        values.put(AppContract.CityEntry.COLUMN_CITY_NAME, cityName);

        Uri uri = context.getContentResolver().insert(AppContract.CityEntry.CONTENT_URI, values);
        long cityId = ContentUris.parseId(uri);
        Log.d("DB_CITY_ADD", "Added city ID: " + cityId + " for user ID: " + userId);
        return cityId;
    }

    /**
     * Removes a city from a user's list (R3, UC4)
     */
    public static int removeCity(Context context, long userId, String cityName) {
        int rows = context.getContentResolver().delete(
                AppContract.CityEntry.CONTENT_URI,
                AppContract.CityEntry.COLUMN_USER_ID + "=? AND " +
                        AppContract.CityEntry.COLUMN_CITY_NAME + "=?",
                new String[]{String.valueOf(userId), cityName}
        );
        Log.d("DB_CITY_REMOVE", "Removed city '" + cityName + "' for user ID: " + userId + " | Rows affected: " + rows);
        return rows;
    }

    /**
     * Retrieves all cities for a given user (R2, R5, R6)
     */
    public static Cursor getCitiesForUser(Context context, long userId) {
        return context.getContentResolver().query(
                AppContract.CityEntry.CONTENT_URI,
                null,
                AppContract.CityEntry.COLUMN_USER_ID + "=?",
                new String[]{String.valueOf(userId)},
                null
        );
    }

    // =======================================================
    // SYSTEM CONSISTENCY AND CLEANUP
    // =======================================================

    /**
     * Deletes all cities for a given user (optional utility)
     */
    public static int clearCitiesForUser(Context context, long userId) {
        int rows = context.getContentResolver().delete(
                AppContract.CityEntry.CONTENT_URI,
                AppContract.CityEntry.COLUMN_USER_ID + "=?",
                new String[]{String.valueOf(userId)}
        );
        Log.d("DB_CITY_CLEAR", "Cleared " + rows + " cities for user ID: " + userId);
        return rows;
    }

    /**
     * Deletes a user and all associated data (optional for account deletion)
     */
    public static int deleteUser(Context context, long userId) {
        int rows = context.getContentResolver().delete(
                AppContract.UserEntry.CONTENT_URI,
                AppContract.UserEntry._ID + "=?",
                new String[]{String.valueOf(userId)}
        );
        Log.d("DB_USER_DELETE", "Deleted user ID: " + userId + " | Rows affected: " + rows);
        return rows;
    }
    
    /**
     * Saves or updates user in database
     */
    public static long saveUser(Context context, long userId, String username, String themeDesc) {
        ContentValues values = new ContentValues();
        values.put(AppContract.UserEntry._ID, userId);
        values.put(AppContract.UserEntry.COLUMN_USERNAME, username);
        values.put(AppContract.UserEntry.COLUMN_THEME_DESC, themeDesc);
        values.put(AppContract.UserEntry.COLUMN_THEME_BG, "#FFFFFF");
        values.put(AppContract.UserEntry.COLUMN_THEME_TEXT, "#000000");
        
        // Try to update first, then insert if doesn't exist
        int rows = context.getContentResolver().update(
                AppContract.UserEntry.CONTENT_URI,
                values,
                AppContract.UserEntry._ID + "=?",
                new String[]{String.valueOf(userId)}
        );
        
        if (rows > 0) {
            // User exists, update successful
            Log.d("DB_USER_SAVE", "Updated user: " + username + " | user_id: " + userId);
            return userId;
        }
        
        // User doesn't exist, insert new one
        Uri result = context.getContentResolver().insert(AppContract.UserEntry.CONTENT_URI, values);
        if (result != null) {
            Log.d("DB_USER_SAVE", "Saved user: " + username + " | user_id: " + userId);
            return userId;
        }
        
        Log.e("DB_USER_SAVE", "Failed to save user: " + username);
        return -1;
    }
    
    /**
     * Get user_id from username
     */
    public static long getUserIdByUsername(Context context, String username) {
        android.database.Cursor cursor = context.getContentResolver().query(
                AppContract.UserEntry.CONTENT_URI,
                new String[]{AppContract.UserEntry._ID},
                AppContract.UserEntry.COLUMN_USERNAME + "=?",
                new String[]{username},
                null
        );
        
        if (cursor != null && cursor.moveToFirst()) {
            long userId = cursor.getLong(cursor.getColumnIndex(AppContract.UserEntry._ID));
            cursor.close();
            return userId;
        }
        
        if (cursor != null) {
            cursor.close();
        }
        return -1;
    }
    
    /**
     * Get username from user_id
     */
    public static String getUsernameByUserId(Context context, long userId) {
        android.database.Cursor cursor = context.getContentResolver().query(
                AppContract.UserEntry.CONTENT_URI,
                new String[]{AppContract.UserEntry.COLUMN_USERNAME},
                AppContract.UserEntry._ID + "=?",
                new String[]{String.valueOf(userId)},
                null
        );
        
        if (cursor != null && cursor.moveToFirst()) {
            String username = cursor.getString(cursor.getColumnIndex(AppContract.UserEntry.COLUMN_USERNAME));
            cursor.close();
            return username;
        }
        
        if (cursor != null) {
            cursor.close();
        }
        return null;
    }
    
    /**
     * Get theme description from user_id
     */
    public static String getThemeDescByUserId(Context context, long userId) {
        android.database.Cursor cursor = context.getContentResolver().query(
                AppContract.UserEntry.CONTENT_URI,
                new String[]{AppContract.UserEntry.COLUMN_THEME_DESC},
                AppContract.UserEntry._ID + "=?",
                new String[]{String.valueOf(userId)},
                null
        );
        
        if (cursor != null && cursor.moveToFirst()) {
            String themeDesc = cursor.getString(cursor.getColumnIndex(AppContract.UserEntry.COLUMN_THEME_DESC));
            cursor.close();
            return themeDesc;
        }
        
        if (cursor != null) {
            cursor.close();
        }
        return null;
    }
    
    /**
     * Get theme description from username
     */
    public static String getThemeDescByUsername(Context context, String username) {
        android.database.Cursor cursor = context.getContentResolver().query(
                AppContract.UserEntry.CONTENT_URI,
                new String[]{AppContract.UserEntry.COLUMN_THEME_DESC},
                AppContract.UserEntry.COLUMN_USERNAME + "=?",
                new String[]{username},
                null
        );
        
        if (cursor != null && cursor.moveToFirst()) {
            String themeDesc = cursor.getString(cursor.getColumnIndex(AppContract.UserEntry.COLUMN_THEME_DESC));
            cursor.close();
            return themeDesc;
        }
        
        if (cursor != null) {
            cursor.close();
        }
        return null;
    }
    
    /**
     * Print all users in database to logcat (for debugging)
     */
    public static void logAllUsers(Context context) {
        Log.d("DB_USERS", "Starting logAllUsers()...");
        android.database.Cursor cursor = context.getContentResolver().query(
                AppContract.UserEntry.CONTENT_URI,
                null,
                null,
                null,
                null
        );
        
        Log.d("DB_USERS", "=== All Users in SQL Database ===");
        
        if (cursor != null) {
            int count = cursor.getCount();
            Log.d("DB_USERS", "Total users: " + count);
            
            if (count > 0) {
                while (cursor.moveToNext()) {
                    long userId = cursor.getLong(cursor.getColumnIndex(AppContract.UserEntry._ID));
                    String username = cursor.getString(cursor.getColumnIndex(AppContract.UserEntry.COLUMN_USERNAME));
                    String themeDesc = cursor.getString(cursor.getColumnIndex(AppContract.UserEntry.COLUMN_THEME_DESC));
                    
                    Log.d("DB_USERS", "user_id: " + userId + " | username: " + username + " | theme: " + themeDesc);
                }
            } else {
                Log.d("DB_USERS", "Database is empty - no users found");
            }
            cursor.close();
        } else {
            Log.e("DB_USERS", "Cursor is NULL - database query failed");
        }
    }
}
