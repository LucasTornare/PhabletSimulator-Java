package ch.hevs.focusForest.service;

import ch.hevs.focusForest.model.Forest;
import ch.hevs.phablet.util.PhabletPaths;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles persistence of {@link Forest} objects using JSON files.
 *
 * <p>
 * This class is responsible for loading and saving all forests
 * to a local JSON file stored in the user's Phablet data directory.
 * </p>
 *
 * <p>
 * Persistence is implemented using Gson. Custom serializers and
 * deserializers are provided for {@link LocalDate}, which is not
 * supported natively by Gson.
 * </p>
 */
public final class ForestStorage {

    /** Name of the JSON file used to store all forests. */
    private static final String FILE_NAME = "forests.json";

    /** Formatter used to serialize and deserialize {@link LocalDate}. */
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ISO_LOCAL_DATE;

    /**
     * Gson instance configured with:
     * <ul>
     *   <li>custom LocalDate serialization</li>
     *   <li>custom LocalDate deserialization</li>
     *   <li>pretty printing for readability</li>
     * </ul>
     */
    private static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(LocalDate.class, new LocalDateSerializer())
            .registerTypeAdapter(LocalDate.class, new LocalDateDeserializer())
            .setPrettyPrinting()
            .create();

    /** Private constructor to prevent instantiation. */
    private ForestStorage() {}

    /**
     * Returns the application-specific data directory for FocusForest.
     *
     * <p>
     * The directory is created if it does not already exist.
     * </p>
     *
     * @return the FocusForest data directory path
     */
    private static Path getAppDir() {
        Path dir = PhabletPaths.getHevsDataDir().resolve("focusForest");

        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            System.err.println("Failed to create data directory: " + dir);
        }

        return dir;
    }

    /**
     * Returns the JSON storage file used to persist forests.
     *
     * @return the forests.json file
     */
    private static File getStorageFile() {
        return getAppDir().resolve(FILE_NAME).toFile();
    }

    // -----------------------------------------------------------
    // LOAD FORESTS FROM JSON
    // -----------------------------------------------------------

    /**
     * Loads all forests from the JSON storage file.
     *
     * <p>
     * If the file does not exist or cannot be read, an empty list
     * is returned to ensure the application can continue running.
     * </p>
     *
     * @return list of loaded forests (never {@code null})
     */
    public static List<Forest> loadForests() {
        File file = getStorageFile();

        if (!file.exists()) {
            return new ArrayList<>();
        }

        Reader reader = null;
        try {
            reader = new FileReader(file);

            // TypeToken tells Gson the exact generic type to deserialize
            Type type = new TypeToken<ArrayList<Forest>>() {}.getType();
            List<Forest> forests = GSON.fromJson(reader, type);

            if (forests == null) {
                return new ArrayList<>();
            }

            return forests;

        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        } finally {
            if (reader != null) {
                try { reader.close(); } catch (IOException ignored) {}
            }
        }
    }

    // -----------------------------------------------------------
    // SAVE FORESTS TO JSON
    // -----------------------------------------------------------

    /**
     * Saves all forests to the JSON storage file.
     *
     * <p>
     * Existing data is overwritten with the current list of forests.
     * </p>
     *
     * @param forests list of forests to persist
     */
    public static void saveForests(List<Forest> forests) {
        File file = getStorageFile();

        Writer writer = null;
        try {
            writer = new FileWriter(file);
            GSON.toJson(forests, writer);

        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (writer != null) {
                try { writer.close(); } catch (IOException ignored) {}
            }
        }
    }

    // -----------------------------------------------------------
    // LocalDate → JSON
    // -----------------------------------------------------------

    /**
     * Custom serializer for {@link LocalDate}.
     *
     * <p>
     * Converts a LocalDate into an ISO-8601 formatted string
     * before writing it to JSON.
     * </p>
     */
    private static class LocalDateSerializer implements JsonSerializer<LocalDate> {
        @Override
        public JsonElement serialize(LocalDate src, Type typeOfSrc,
                                     JsonSerializationContext context) {
            return new JsonPrimitive(src.format(DATE_FORMATTER));
        }
    }

    // -----------------------------------------------------------
    // JSON → LocalDate
    // -----------------------------------------------------------

    /**
     * Custom deserializer for {@link LocalDate}.
     *
     * <p>
     * Converts an ISO-8601 formatted date string from JSON
     * back into a {@link LocalDate} object.
     * </p>
     */
    private static class LocalDateDeserializer implements JsonDeserializer<LocalDate> {
        @Override
        public LocalDate deserialize(JsonElement json, Type typeOfT,
                                     com.google.gson.JsonDeserializationContext context)
                throws JsonParseException {
            return LocalDate.parse(json.getAsString(), DATE_FORMATTER);
        }
    }
}
