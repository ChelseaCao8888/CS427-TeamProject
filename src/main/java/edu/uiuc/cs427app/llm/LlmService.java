package edu.uiuc.cs427app.llm;

import android.util.Log;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import edu.uiuc.cs427app.BuildConfig;
import java.util.concurrent.CompletableFuture;

public class LlmService {
    private static Client client = null;
    private static String GEMINI_MODEL = "gemini-2.5-flash";

    public static CompletableFuture<GenerateContentResponse> fetchGeneratedTheme(String theme) {
        if (client == null) {
            client = Client.builder().apiKey(BuildConfig.GOOGLE_API_KEY).build();
        }
        // The string to be passed to Gemini as prompt.
        String GENERATE_THEME_PROMPT_FORMAT = "Generate a JSON with two keys: theme_bg_color and " +
                "theme_text_color. Both keys should map to a string that is a valid CSS color " +
                "of format #XXXXXX, where X is a hexadecimal digit. The colors should be of " +
                "theme '%s'. Ensure that the text color is of sufficient contrast from the " +
                "background color, as we still value visibility.";
        String generateThemePrompt = String.format(GENERATE_THEME_PROMPT_FORMAT, theme);
        Log.d("LLM_FETCH_GENERATE_THEME", "Submitted prompt: " + generateThemePrompt);
        return client.async.models.generateContent(
            GEMINI_MODEL, generateThemePrompt, null
        );
    }
}
