package ch.hevs.tradingLens.utils;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Small HTTP helper using java.net.http.HttpClient.
 * Throws exceptions up (caller handles retry/backoff).
 * AI has been used to code part of this code.
 */
public class HttpUtils {
    private static final HttpClient client = HttpClient.newHttpClient();

    /**
     * Performs a synchronous HTTP GET request.
     *
     * @param url The URL to fetch
     * @return The response body as a String
     * @throws Exception if the request fails or returns a non-200 status code
     */
    public static String get(String url) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .GET()
                .build();
        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
        int code = resp.statusCode();
        if (code != 200) throw new RuntimeException("HTTP " + code + " for " + url + " : " + resp.body());
        return resp.body();
    }
}
