package ch.hevs.tradingLens.local_storage;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for {@link CacheManager}.
 *
 * <p>
 * Tests the saving and loading of JSON data to the local file system.
 * Uses a temporary directory to isolate the test environment.
 * </p>
 */
public class CacheManagerTest {

    @Test
    public void testSaveAndLoadCache() throws Exception {
        // Arrange: Set up a temporary user home to avoid writing to real config
        Path tempDir = Files.createTempDirectory("tradingLensTest");
        String originalUserHome = System.getProperty("user.home");
        System.setProperty("user.home", tempDir.toFile().getAbsolutePath());

        try {
            String symbol = "TEST_STOCK";

            // Create dummy data map
            Map<String, Object> dataToSave = new HashMap<>();
            dataToSave.put("symbol", "TEST_STOCK");
            dataToSave.put("price", 123.45);
            dataToSave.put("isValid", true);

            // Act: Save to cache
            CacheManager.save(symbol, dataToSave);

            // Assert: Check if valid and Load back
            assertTrue(CacheManager.isValidCache(symbol), "Cache should be valid immediately after save");

            Map<String, Object> loadedData = CacheManager.load(symbol);

            assertNotNull(loadedData, "Loaded data should not be null");
            assertEquals("TEST_STOCK", loadedData.get("symbol"));
            assertEquals(123.45, loadedData.get("price"));
            assertEquals(true, loadedData.get("isValid"));

        } finally {
            // Cleanup: Restore original user home
            System.setProperty("user.home", originalUserHome);
        }
    }
}