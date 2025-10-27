package edu.uiuc.cs427app.data;

import android.content.ContentResolver;
import android.net.Uri;
import android.provider.BaseColumns;

public final class AppContract {
    private AppContract() {}

    // Keep this authority stable; it’s what clients use to reach the provider.
    public static final String CONTENT_AUTHORITY = "edu.uiuc.cs427app.provider";
    public static final Uri BASE_CONTENT_URI = Uri.parse("content://" + CONTENT_AUTHORITY);

    static final String PATH_USERS = "users";
    static final String PATH_CITIES = "cities";

    public static final class UserEntry implements BaseColumns {
        public static final Uri CONTENT_URI = BASE_CONTENT_URI.buildUpon().appendPath(PATH_USERS).build();

        public static final String CONTENT_LIST_TYPE =
                ContentResolver.CURSOR_DIR_BASE_TYPE + "/vnd.edu.uiuc.cs427app.user";
        public static final String CONTENT_ITEM_TYPE =
                ContentResolver.CURSOR_ITEM_BASE_TYPE + "/vnd.edu.uiuc.cs427app.user";

        public static final String TABLE_NAME = "user";
        public static final String COLUMN_USERNAME = "username";
        public static final String COLUMN_THEME_DESC = "theme_description";
        public static final String COLUMN_THEME_BG = "theme_bg_color";
        public static final String COLUMN_THEME_TEXT = "theme_text_color";
        public static final String COLUMN_THEME_ACCENT = "theme_accent_color";
        public static final String COLUMN_THEME_HEADER = "theme_header_color";
        public static final String COLUMN_THEME_BORDER = "theme_border_color";
        public static final String COLUMN_THEME_DECOR = "theme_decorative";
    }

    public static final class CityEntry implements BaseColumns {
        public static final Uri CONTENT_URI = BASE_CONTENT_URI.buildUpon().appendPath(PATH_CITIES).build();

        public static final String CONTENT_LIST_TYPE =
                ContentResolver.CURSOR_DIR_BASE_TYPE + "/vnd.edu.uiuc.cs427app.city";
        public static final String CONTENT_ITEM_TYPE =
                ContentResolver.CURSOR_ITEM_BASE_TYPE + "/vnd.edu.uiuc.cs427app.city";

        public static final String TABLE_NAME = "city";
        public static final String COLUMN_USER_ID = "user_id_fk";
        public static final String COLUMN_CITY_NAME = "city_name";
    }
}
