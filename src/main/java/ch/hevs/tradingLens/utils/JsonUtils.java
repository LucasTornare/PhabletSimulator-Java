package ch.hevs.tradingLens.utils;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.Map;

/**
 * Tiny JSON helper using Gson. Converts between String and Map.
 * AI has been used to code part of this code.
 */
public class JsonUtils {
    private static final Gson gson = new Gson();

    /**
     * Serializes an object to a JSON string.
     *
     * @param obj The object to serialize
     * @return The JSON string representation
     */
    public static String toJson(Object obj) {
        return gson.toJson(obj);
    }

    /**
     * Deserializes a JSON string to a Map.
     *
     * @param json The JSON string
     * @return A Map containing the parsed JSON data
     */
    public static Map<String,Object> fromJsonToMap(String json) {
        Type t = new TypeToken<Map<String,Object>>(){}.getType();
        return gson.fromJson(json, t);
    }
}