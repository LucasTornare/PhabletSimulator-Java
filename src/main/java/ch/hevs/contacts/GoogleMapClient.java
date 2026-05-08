package ch.hevs.contacts;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import okhttp3.*;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import javax.swing.ImageIcon;

/**
 * Client for interacting with Google Maps APIs (Geocoding and Static Maps).
 * Requires an API key in the initialization.
 */
public class GoogleMapClient {

    private static final String GOOGLE_GEOCODE_URL = "https://maps.googleapis.com/maps/api/geocode/json";
    private static final String GOOGLE_STATIC_MAPS_URL = "https://maps.googleapis.com/maps/api/staticmap";
    private static final String USER_AGENT = "phablet_simulator_group_2/1.0 (contact-app-demo)";
    private static final Gson gson = new Gson();

    // Reusable HTTP client for better performance (connection pooling)
    private static final OkHttpClient HTTP_CLIENT = new OkHttpClient.Builder()
            .connectTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .build();

    private final String apiKey;

    /**
     * Creates a new GoogleMapClient with the specified API key.
     *
     * @param apiKey The Google Maps API key.
     */
    public GoogleMapClient(String apiKey) {
        this.apiKey = apiKey;
    }

    /**
     * Checks if the API key is configured.
     *
     * @return {@code true} if the API key is not null or empty, {@code false}
     *         otherwise.
     */
    public boolean hasApiKey() {
        return apiKey != null && !apiKey.trim().isEmpty();
    }

    /**
     * Geocodes an address string using Google Maps Geocoding API.
     *
     * @param address The address string to geocode.
     * @return A {@link JsonObject} containing "lat" and "lon" properties, or
     *         {@code null} if geocoding fails.
     */
    public JsonObject geocodeAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            return null;
        }

        if (apiKey == null || apiKey.trim().isEmpty()) {
            System.err.println("Google Maps API key not configured.");
            return null;
        }

        try {
            // Encode the address for URL
            String encodedAddress = URLEncoder.encode(address.trim(), StandardCharsets.UTF_8);

            // Build request URL for Google Maps Geocoding API
            String url = GOOGLE_GEOCODE_URL +
                    "?address=" + encodedAddress +
                    "&key=" + apiKey;

            Request request = new Request.Builder()
                    .url(url)
                    .addHeader("User-Agent", USER_AGENT)
                    .build();

            Response response = HTTP_CLIENT.newCall(request).execute();
            if (!response.isSuccessful()) {
                System.err.println("Geocoding API request failed with code: " + response.code());
                return null;
            }

            String responseBody = response.body().string();
            if (responseBody == null || responseBody.isEmpty()) {
                return null;
            }

            // Parse JSON response from Google Maps API
            JsonObject result = gson.fromJson(responseBody, JsonObject.class);
            if (result != null && result.has("status")) {
                String status = result.get("status").getAsString();
                if ("OK".equals(status) && result.has("results")) {
                    com.google.gson.JsonArray results = result.getAsJsonArray("results");
                    if (results != null && results.size() > 0) {
                        // Extract geometry.location from the first result
                        JsonObject firstResult = results.get(0).getAsJsonObject();
                        if (firstResult.has("geometry")) {
                            JsonObject geometry = firstResult.getAsJsonObject("geometry");
                            if (geometry.has("location")) {
                                JsonObject location = geometry.getAsJsonObject("location");

                                // Create a simplified response with lat/lon to match expected format
                                // Note: Google uses "lng" but we return "lon" for compatibility
                                JsonObject simplified = new JsonObject();
                                simplified.addProperty("lat", location.get("lat").getAsDouble());
                                simplified.addProperty("lon", location.get("lng").getAsDouble());
                                return simplified;
                            }
                        }
                    }
                } else if ("OVER_QUERY_LIMIT".equals(status)) {
                    System.err.println("Google Maps API: Over query limit");
                } else if ("REQUEST_DENIED".equals(status)) {
                    System.err.println("Google Maps API: Request denied. Check your API key and permissions.");
                } else if ("ZERO_RESULTS".equals(status)) {
                    System.err.println("Google Maps API: No results found for address: " + address);
                } else {
                    System.err.println("Google Maps API: Geocoding failed with status: " + status);
                }
            }
        } catch (IOException e) {
            System.err.println("Geocoding error: " + e.getMessage());
        }

        return null;
    }

    /**
     * Asynchronously fetches a map image from Google Static Maps API.
     * <p>
     * Google Maps API includes markers automatically - no custom PIN drawing
     * needed.
     * </p>
     *
     * @param lat The latitude of the location.
     * @param lon The longitude of the location.
     * @return A {@link CompletableFuture} containing the map {@link ImageIcon}, or
     *         {@code null} if the request fails.
     */
    public CompletableFuture<ImageIcon> getMapImage(double lat, double lon) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                if (apiKey == null || apiKey.trim().isEmpty()) {
                    System.err.println("Google Maps API key not configured.");
                    return null;
                }

                // First check cache
                Map<String, Object> cached = MapImageCache.getCacheEntry(lat, lon);
                if (cached != null && cached.containsKey("image")) {
                    byte[] imageBytes = (byte[]) cached.get("image");
                    if (imageBytes != null && imageBytes.length > 0) {
                        return new ImageIcon(imageBytes);
                    }
                }

                // Build Google Static Maps API URL with built-in marker
                String url = GOOGLE_STATIC_MAPS_URL +
                        "?center=" + lat + "," + lon +
                        "&zoom=" + ContactsConstants.MAP_ZOOM_LEVEL +
                        "&size=" + ContactsConstants.MAP_IMAGE_SIZE_PX + "x" + ContactsConstants.MAP_IMAGE_SIZE_PX +
                        "&scale=2" + // High DPI for better quality
                        "&maptype=roadmap" +
                        "&format=png" +
                        "&markers=size:mid|color:red|label:|" + lat + "," + lon +
                        "&key=" + apiKey;

                Request request = new Request.Builder()
                        .url(url)
                        .addHeader("User-Agent", USER_AGENT)
                        .build();

                Response response = HTTP_CLIENT.newCall(request).execute();
                if (!response.isSuccessful()) {
                    System.err.println("Google Static Maps API request failed with code: " + response.code());
                    return null;
                }

                ResponseBody body = response.body();
                if (body == null)
                    return null;

                byte[] imageBytes = body.bytes();

                // Cache the image
                MapImageCache.putCacheEntry(lat, lon, imageBytes);

                return new ImageIcon(imageBytes);
            } catch (IOException e) {
                System.err.println("Failed to fetch map image: " + e.getMessage());
                return null;
            }
        });
    }

    /**
     * Asynchronously loads a map image directly from a cache path.
     *
     * @param relativePath The relative path to the cache file.
     * @return A {@link CompletableFuture} containing the map {@link ImageIcon}, or
     *         {@code null} if not found or invalid.
     */
    public CompletableFuture<ImageIcon> getMapImageFromPath(String relativePath) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Map<String, Object> cached = MapImageCache.getCacheEntryByPath(relativePath);
                if (cached != null && cached.containsKey("image")) {
                    byte[] imageBytes = (byte[]) cached.get("image");
                    if (imageBytes != null && imageBytes.length > 0) {
                        return new ImageIcon(imageBytes);
                    }
                }
                return null;
            } catch (Exception e) {
                System.err.println("Failed to load map image from path '" + relativePath + "': " + e.getMessage());
                return null;
            }
        });
    }
}
