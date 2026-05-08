package ch.hevs.gallery;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * HTTP client for the Pexels REST API.
 *
 * <p>Only the endpoints required by the Gallery application are implemented.</p>
 * AI has been used to code part of this code.
 */

public class PexelsClient {

    private static final String API_BASE = "https://api.pexels.com/v1/";
    private final HttpClient http;
    private final String apiKey;

    /**
     * Creates a Pexels client using the provided API key.
     *
     * @param apiKey Pexels API key (must not be blank)
     * @throws IllegalArgumentException if the key is missing
     */
    public PexelsClient(String apiKey) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalArgumentException("Pexels API key is missing. Provide env var PEXELS_API_KEY (recommended).");
        }
        this.apiKey = apiKey;
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * Searches Pexels for photos matching the given query.
     *
     * @param query the search query
     * @param perPage maximum number of results to return
     * @return the list of matching photos
     * @throws IOException if the request fails or the API returns an error status
     * @throws InterruptedException if the request is interrupted
     */
    public List<PexelsPhoto> searchPhotos(String query, int perPage) throws IOException, InterruptedException {
        String q = URLEncoder.encode(query, StandardCharsets.UTF_8);
        String url = API_BASE + "search?query=" + q + "&per_page=" + perPage;

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .header("Authorization", apiKey)
                .GET()
                .build();

        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
            throw new IOException("Pexels API error: HTTP " + resp.statusCode() + " - " + resp.body());
        }

        JSONObject root = new JSONObject(resp.body());
        JSONArray photos = root.optJSONArray("photos");

        List<PexelsPhoto> out = new ArrayList<>();
        if (photos == null) return out;

        for (int i = 0; i < photos.length(); i++) {
            JSONObject p = photos.getJSONObject(i);

            long id = p.getLong("id");
            String photographer = p.optString("photographer", "Unknown");
            String photoPageUrl = p.optString("url", "");
            String alt = p.optString("alt", "");

            JSONObject src = p.getJSONObject("src");
            String tiny = src.optString("tiny", "");
            String large = src.optString("large", src.optString("original", ""));

            out.add(new PexelsPhoto(id, alt, photographer, photoPageUrl, tiny, large));
        }

        return out;
    }

    /**
     * Lightweight Pexels photo representation used by the UI.
     *
     * @param id unique photo identifier
     * @param alt alternative text
     * @param photographer photographer name
     * @param photoPageUrl Pexels page URL
     * @param tinyUrl thumbnail URL
     * @param largeUrl large image URL
     */
    public record PexelsPhoto(
            long id,
            String alt,
            String photographer,
            String photoPageUrl,
            String tinyUrl,
            String largeUrl
    ) {}
}
