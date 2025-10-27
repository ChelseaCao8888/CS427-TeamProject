package edu.uiuc.cs427app.llm.util;

import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class JsonUtils {

    // Create a reusable Gson instance.
    private static final Gson gson = new Gson();

    // The default colors that will be used to render the app if the LLM doesn't generate
    // a valid JSON.
    private static final Map<String, String> DEFAULT_COLORS;

    static {
        DEFAULT_COLORS = Map.ofEntries(Map.entry("theme_bg_color", "#000000"),
                Map.entry("theme_text_color", "#FFFFFF"));
    }

    /**
     * Extracts the first potential JSON object from a string that may contain other text.
     *
     * @param inputString The string containing unstructured text and a potential JSON object.
     * @return An Optional containing a Map<String, Object> if a valid JSON object is found and parsed,
     *         otherwise returns an empty Optional.
     */
    public static Optional<Map<String, Object>> extractJsonObject(String inputString) {
        if (inputString == null || inputString.trim().isEmpty()) {
            return Optional.empty();
        }

        // Find the first opening brace '{' and the last closing brace '}'.
        int firstBrace = inputString.indexOf('{');
        int lastBrace = inputString.lastIndexOf('}');

        // If no valid braces are found, no JSON object can be present.
        if (firstBrace == -1 || lastBrace == -1 || lastBrace < firstBrace) {
            return Optional.empty();
        }

        // Extract the substring that might be a JSON object.
        String jsonCandidate = inputString.substring(firstBrace, lastBrace + 1);

        try {
            // Attempt to parse the string into a generic Map.
            Type type = new TypeToken<Map<String, Object>>(){}.getType();
            Map<String, Object> jsonMap = gson.fromJson(jsonCandidate, type);

            // If parsing succeeds, wrap the result in an Optional and return it.
            return Optional.of(jsonMap);
        } catch (JsonSyntaxException e) {
            // The extracted string was not valid JSON.
            // Log the exception for debugging if you want.
            // System.err.println("Failed to parse JSON candidate: " + e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Validates if the input map constitutes a complete and valid color theme.
     * If and only if all keys from the default theme are present in the input map
     * and all corresponding values are valid hex color strings, a new map with the
     * custom colors is returned. Otherwise, the default theme is returned.
     *
     * @param jsonMap A non-null Map<String, Object> from the parsed JSON.
     * @return The custom theme if it's fully valid, otherwise the default theme.
     */
    public static Map<String, String> keepValidColorsOrFallbackOnDefault(Map<String, Object> jsonMap) {
        boolean isCustomThemeValid = true;
        Map<String, String> customTheme = new HashMap<>();

        // We will iterate through the keys of default map to see if all keys have a corresponding
        // entry in the jsonMap.
        for (String key : DEFAULT_COLORS.keySet()) {
            // Check if the key exists in the input map
            if (!jsonMap.containsKey(key)) {
                Log.w("ColorValidator", "Validation failed: Missing key '" + key + "'. Falling back to default theme.");
                isCustomThemeValid = false;
                break;
            }

            // Check if the value is a valid hex string
            Object valueFromInput = jsonMap.get(key);
            if (!(valueFromInput instanceof String) || !ValidationUtils.isValidHexColor((String) valueFromInput)) {
                Log.w("ColorValidator", "Validation failed: Invalid value for key '" + key + "': " + valueFromInput + ". Falling back to default theme.");
                isCustomThemeValid = false;
                break;
            }

            // This is a valid entry in the input jsonMap; persist it to the customTheme map.
            customTheme.put(key, (String) valueFromInput);
        }

        if (isCustomThemeValid) {
            Log.i("ColorValidator", "Custom theme is complete and valid. Applying custom colors.");
            return Collections.unmodifiableMap(customTheme);
        } else {
            return DEFAULT_COLORS;
        }
    }
}
