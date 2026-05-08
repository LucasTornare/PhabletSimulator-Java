package ch.hevs.focusForest.service;

import ch.hevs.phablet.util.AppConfig;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import okhttp3.*;

import java.io.IOException;
import java.time.Duration;

/**
 * EncouragementService is responsible for generating a short motivational
 * message for the user.
 *
 * <p>
 * The service attempts to call the Groq Cloud AI API to generate a dynamic
 * encouragement sentence based on the user's focus statistics.
 * </p>
 *
 * <p>
 * If the API key is missing, the API call fails, or the API returns an error,
 * the service automatically falls back to a local default message.
 * </p>
 */
public class EncouragementService {

    /** Groq API endpoint compatible with OpenAI chat completions */
    private static final String API_URL = "https://api.groq.com/openai/v1/chat/completions";

    /** Model used to generate the encouragement message */
    private static final String MODEL = "llama-3.1-8b-instant";

    /** HTTP client used to perform the API request, Object "OKHttpClient" that will make the request*/
    private final OkHttpClient client = new OkHttpClient.Builder()
            .callTimeout(Duration.ofSeconds(10)) //timeoout to avoid blocking forever the UI
            .connectTimeout(Duration.ofSeconds(10))
            .readTimeout(Duration.ofSeconds(10))
            .build();

    public String generate(FocusStats stats) {
        //if no api key is found or an error while calling the API, there is still a message display in UI
        String fallback = "Keep going! Your forest is growing strong!";

        //Api Key is picked up from the configuration file in ".../focusForest"
        String apiKey = AppConfig.getApiKey(
                "focusForest",                   // Name of the config folder
                "GROQ_API_KEY",                  // Name of the property in the folder
                "Paste your Groq API key below (get one at https://console.groq.com/home)"  // Comment that guide user
        );
        if (apiKey == null || apiKey.isBlank()) {
            return fallback;
        }

        // Build a short prompt to keep token usage small.
        String prompt =
                "Generate one short motivational sentence (max 15 words) for a focus app user. " +
                        "Trees grown: " + stats.getTotalTrees() +
                        ", focus minutes: " + stats.getTotalFocusMinutes() + ".";

        /* what you send to API :
        {
          "model": "llama-3.1-8b-instant",
          "messages": [
            { "role": "user", "content": "Prompt" }
          ]
        }
         Minimal JSON body. We escape quotes in prompt to avoid breaking JSON. API Groq expect JSON
         String prompt = "He said \"focus now\" during the session.";

        System.out.println(prompt);
        // Display : He said "focus now" during the session.

        String escaped = prompt.replace("\"", "\\\"");
        System.out.println(escaped);
        // Display : He said \"focus now\" during the session.*/
        String jsonBody = """
        {
          "model": "%s",
          "messages": [
            { "role": "user", "content": "%s" }
          ]
        }
        """.formatted(MODEL, prompt.replace("\"", "\\\"")); //to avoid characters like """

        // Builds authenticated JSON request to Groq API
        Request request = new Request.Builder()
                .url(API_URL)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(jsonBody, MediaType.parse("application/json")))
                .build();


        try (Response response = client.newCall(request).execute()) {

            // IMPORTANT: response.body().string() can be read only once.
            //OkHttp response bodies can only be read once, so we store the content immediately.
            ResponseBody responseBody = response.body();
            String body = "";

            if (responseBody != null) {
                body = responseBody.string();
            }

            if (!response.isSuccessful()) {
                System.out.println("Groq HTTP status: " + response.code());
                System.out.println("Groq response: " + body);
                return fallback;
            }

            JsonObject root = JsonParser.parseString(body).getAsJsonObject();

            // Extract: choices[0].message.content
            return root.getAsJsonArray("choices")
                    .get(0).getAsJsonObject()
                    .getAsJsonObject("message")
                    .get("content").getAsString();

        }
        /*Any unexpected error falls back to a local message to keep the app stable.
        Protect from error like: JSON wrong format, missing fields, wrong parsing
         */
        catch (IOException | RuntimeException e) {
            return fallback;
        }
    }
}
