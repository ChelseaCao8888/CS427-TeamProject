package edu.uiuc.cs427app.llm.util;

import java.util.regex.Pattern;

/**
 * A utility class for validation.
 */
public class ValidationUtils {

    // This regex pattern checks for a '#' followed by either 6 hex characters (#RRGGBB)
    // The 'i' flag at the end `(?i)` makes the match case-insensitive (accepts 'a-f' and 'A-F').
    private static final Pattern HEX_COLOR_PATTERN = Pattern.compile("(?i)^#([0-9A-F]{6})$");

    /**
     * Checks if a given string is a valid hexadecimal color code.
     * @param colorString The string to validate.
     * @return true if the string is a valid hex color, false otherwise.
     */
    public static boolean isValidHexColor(String colorString) {
        if (colorString == null || colorString.trim().isEmpty()) {
            return false;
        }
        return HEX_COLOR_PATTERN.matcher(colorString).matches();
    }
}
