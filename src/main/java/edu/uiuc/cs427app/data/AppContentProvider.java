package edu.uiuc.cs427app.data;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class AppContentProvider extends ContentProvider {

    private static final int USERS = 100;
    private static final int USER_ID = 101;
    private static final int CITIES = 200;
    private static final int CITY_ID = 201;

    private static final UriMatcher URI_MATCHER = buildUriMatcher();

    private AppDatabaseHelper dbHelper;

    private static UriMatcher buildUriMatcher() {
        UriMatcher matcher = new UriMatcher(UriMatcher.NO_MATCH);
        final String authority = AppContract.CONTENT_AUTHORITY;

        matcher.addURI(authority, "users", USERS);
        matcher.addURI(authority, "users/#", USER_ID);
        matcher.addURI(authority, "cities", CITIES);
        matcher.addURI(authority, "cities/#", CITY_ID);

        return matcher;
    }

    @Override
    public boolean onCreate() {
        dbHelper = new AppDatabaseHelper(getContext());
        SQLiteDatabase db = dbHelper.getWritableDatabase(); // ensure DB created

        return true;
    }


    @Nullable
    @Override public Cursor query(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection,
                                  @Nullable String[] selectionArgs, @Nullable String sortOrder) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor;

        switch (URI_MATCHER.match(uri)) {
            case USERS:
                cursor = db.query(AppContract.UserEntry.TABLE_NAME, projection, selection, selectionArgs, null, null, sortOrder);
                break;
            case USER_ID:
                selection = AppContract.UserEntry._ID + "=?";
                selectionArgs = new String[]{ String.valueOf(ContentUris.parseId(uri)) };
                cursor = db.query(AppContract.UserEntry.TABLE_NAME, projection, selection, selectionArgs, null, null, sortOrder);
                break;
            case CITIES:
                cursor = db.query(AppContract.CityEntry.TABLE_NAME, projection, selection, selectionArgs, null, null, sortOrder);
                break;
            case CITY_ID:
                selection = AppContract.CityEntry._ID + "=?";
                selectionArgs = new String[]{ String.valueOf(ContentUris.parseId(uri)) };
                cursor = db.query(AppContract.CityEntry.TABLE_NAME, projection, selection, selectionArgs, null, null, sortOrder);
                break;
            default:
                throw new IllegalArgumentException("Unknown URI " + uri);
        }

        Context ctx = getContext();
        if (ctx != null) cursor.setNotificationUri(ctx.getContentResolver(), uri);
        return cursor;
    }

    @Nullable
    @Override public String getType(@NonNull Uri uri) {
        switch (URI_MATCHER.match(uri)) {
            case USERS: return AppContract.UserEntry.CONTENT_LIST_TYPE;
            case USER_ID: return AppContract.UserEntry.CONTENT_ITEM_TYPE;
            case CITIES: return AppContract.CityEntry.CONTENT_LIST_TYPE;
            case CITY_ID: return AppContract.CityEntry.CONTENT_ITEM_TYPE;
            default: throw new IllegalArgumentException("Unknown URI " + uri);
        }
    }

    @Nullable
    @Override public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long id;
        Uri returnUri;

        switch (URI_MATCHER.match(uri)) {
            case USERS:
                id = db.insertOrThrow(AppContract.UserEntry.TABLE_NAME, null, values);
                returnUri = ContentUris.withAppendedId(AppContract.UserEntry.CONTENT_URI, id);
                break;
            case CITIES:
                id = db.insertOrThrow(AppContract.CityEntry.TABLE_NAME, null, values);
                returnUri = ContentUris.withAppendedId(AppContract.CityEntry.CONTENT_URI, id);
                break;
            default:
                throw new IllegalArgumentException("Insert not supported for " + uri);
        }
        notify(uri);
        return returnUri;
    }

    @Override public int delete(@NonNull Uri uri, @Nullable String selection, @Nullable String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows;

        switch (URI_MATCHER.match(uri)) {
            case USERS:
                rows = db.delete(AppContract.UserEntry.TABLE_NAME, selection, selectionArgs);
                break;
            case USER_ID:
                rows = db.delete(AppContract.UserEntry.TABLE_NAME, AppContract.UserEntry._ID + "=?",
                        new String[]{ String.valueOf(ContentUris.parseId(uri)) });
                break;
            case CITIES:
                rows = db.delete(AppContract.CityEntry.TABLE_NAME, selection, selectionArgs);
                break;
            case CITY_ID:
                rows = db.delete(AppContract.CityEntry.TABLE_NAME, AppContract.CityEntry._ID + "=?",
                        new String[]{ String.valueOf(ContentUris.parseId(uri)) });
                break;
            default:
                throw new IllegalArgumentException("Delete not supported for " + uri);
        }
        if (rows != 0) notify(uri);
        return rows;
    }

    @Override public int update(@NonNull Uri uri, @Nullable ContentValues values, @Nullable String selection,
                                @Nullable String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows;

        switch (URI_MATCHER.match(uri)) {
            case USERS:
                rows = db.update(AppContract.UserEntry.TABLE_NAME, values, selection, selectionArgs);
                break;
            case USER_ID:
                rows = db.update(AppContract.UserEntry.TABLE_NAME, values,
                        AppContract.UserEntry._ID + "=?", new String[]{ String.valueOf(ContentUris.parseId(uri)) });
                break;
            case CITIES:
                rows = db.update(AppContract.CityEntry.TABLE_NAME, values, selection, selectionArgs);
                break;
            case CITY_ID:
                rows = db.update(AppContract.CityEntry.TABLE_NAME, values,
                        AppContract.CityEntry._ID + "=?", new String[]{ String.valueOf(ContentUris.parseId(uri)) });
                break;
            default:
                throw new IllegalArgumentException("Update not supported for " + uri);
        }
        if (rows != 0) notify(uri);
        return rows;
    }

    private void notify(Uri uri) {
        Context ctx = getContext();
        if (ctx != null) ctx.getContentResolver().notifyChange(uri, null);
    }
}
