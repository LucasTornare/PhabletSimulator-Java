package ch.hevs.tradingLens.utils;

import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link JsonUtils}.
 *
 * <p>
 * Verifies that the Gson wrapper correctly serializes objects to JSON strings
 * and deserializes JSON strings back to Maps.
 * </p>
 */
public class JsonUtilsTest {

    @Test
    public void testJsonSerializationDeserialization() {
        // Arrange
        String originalJson = "{\"symbol\":\"AAPL\",\"price\":150.0}";

        // Act: Deserialize to Map
        Map<String, Object> map = JsonUtils.fromJsonToMap(originalJson);

        // Assert Map content
        assertNotNull(map);
        assertEquals("AAPL", map.get("symbol"));
        assertEquals(150.0, map.get("price"));

        // Act: Serialize back to String
        String generatedJson = JsonUtils.toJson(map);

        // Assert String content (check containment as order might vary)
        assertTrue(generatedJson.contains("\"symbol\":\"AAPL\""));
        assertTrue(generatedJson.contains("\"price\":150.0"));
    }
}