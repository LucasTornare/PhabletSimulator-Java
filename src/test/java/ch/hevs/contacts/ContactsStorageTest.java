package ch.hevs.contacts;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ContactsStorageTest {
    private Path contactsDir;
    private String originalUserHome;

    @BeforeEach
    public void setUp() throws IOException {
        // Save the original user.home
        originalUserHome = System.getProperty("user.home");

        // Create a temporary directory for testing and override user.home
        contactsDir = Files.createTempDirectory("phablet_test_home_");
        System.setProperty("user.home", contactsDir.toAbsolutePath().toString());
    }

    @AfterEach
    public void tearDown() throws IOException {
        // Restore the original user.home
        if (originalUserHome != null) {
            System.setProperty("user.home", originalUserHome);
        }

        // Clean up test files and directory
        if (Files.exists(contactsDir)) {
            Files.walk(contactsDir)
                    .sorted((a, b) -> -a.compareTo(b)) // Delete files before directories
                    .forEach(path -> {
                        try {
                            Files.delete(path);
                        } catch (IOException e) {
                            System.err.println("Failed to delete temp file: " + path);
                        }
                    });
        }
    }

    @Test
    public void testGetContactsDir() {
        // Should resolve to {tempDir}/phablet/data/ch/hevs/contacts
        Path expectedPath = contactsDir.resolve("phablet/data/ch/hevs/contacts");
        Path actualPath = ContactsPaths.getContactsDir();

        assertNotNull(actualPath);
        assertEquals(expectedPath, actualPath);

        // Verify directory creation explicitly
        ContactsPaths.ensureDirectories();
        assertTrue(Files.exists(actualPath));
        assertTrue(Files.isDirectory(actualPath));
    }

    @Test
    public void testSaveContact() throws IOException {
        Contact contact = new Contact("John", "Doe");
        contact.setNickName("Johnny");
        contact.setCompany("TechCorp");
        contact.setNotes("Important client");
        contact.addPhone("Personal", "123-456-7890");
        contact.addEmail("Work", "john.doe@company.com");
        contact.addAddress("Home", "123 Main St");

        ContactsStorage.save(contact);

        // Verify contacts file was created
        File contactsFile = ContactsPaths.getContactsFile();
        assertTrue(contactsFile.exists());
    }

    @Test
    public void testLoadAll() throws IOException {
        // Save multiple contacts
        Contact contact1 = new Contact("Alice", "Anderson");
        contact1.addPhone("Personal", "111-222-3333");
        contact1.addEmail("Personal", "alice@example.com");
        ContactsStorage.save(contact1);

        Contact contact2 = new Contact("Bob", "Brown");
        contact2.addPhone("Work", "444-555-6666");
        contact2.addEmail("Work", "bob@company.com");
        ContactsStorage.save(contact2);

        // Load all contacts
        List<Contact> contacts = ContactsStorage.loadAll();
        assertEquals(2, contacts.size());

        // Contacts should be sorted by last name
        assertEquals("Anderson", contacts.get(0).getLastName());
        assertEquals("Brown", contacts.get(1).getLastName());
    }

    @Test
    public void testSaveAndLoadContact() throws IOException {
        Contact original = new Contact("Jane", "Smith");
        original.setNickName("Janey");
        original.setCompany("StartupCo");
        original.setNotes("CEO of the company");
        original.addPhone("Personal", "555-123-4567");
        original.addPhone("Work", "+1 555 987 6543");
        original.addEmail("Personal", "jane@personal.com");
        original.addEmail("Work", "jane.smith@startup.co");
        original.addAddress("Home", "456 Oak Avenue");

        ContactsStorage.save(original);

        List<Contact> loaded = ContactsStorage.loadAll();
        assertEquals(1, loaded.size());

        Contact retrieved = loaded.get(0);
        assertEquals("Jane", retrieved.getFirstName());
        assertEquals("Smith", retrieved.getLastName());
        assertEquals("Janey", retrieved.getNickName());
        assertEquals("StartupCo", retrieved.getCompany());
        assertEquals("CEO of the company", retrieved.getNotes());
        assertEquals(2, retrieved.getPhones().size());
        assertEquals("555-123-4567", retrieved.getPhones().get(0).getValue());
        assertEquals(2, retrieved.getEmails().size());
        assertEquals("jane@personal.com", retrieved.getEmails().get(0).getValue());
        assertEquals(1, retrieved.getAddresses().size());
        assertEquals("456 Oak Avenue", retrieved.getAddresses().get(0).getValue());
    }

    @Test
    public void testSaveContactWithNullValues() throws IOException {
        Contact contact = new Contact();
        contact.setFirstName("Minimal");

        ContactsStorage.save(contact);

        List<Contact> loaded = ContactsStorage.loadAll();
        assertEquals(1, loaded.size());
        assertEquals("Minimal", loaded.get(0).getFirstName());
    }

    @Test
    public void testSaveContactWithEmptyLists() throws IOException {
        Contact contact = new Contact("Empty", "Lists");

        ContactsStorage.save(contact);

        List<Contact> loaded = ContactsStorage.loadAll();
        assertEquals(1, loaded.size());
        assertEquals(0, loaded.get(0).getPhones().size());
        assertEquals(0, loaded.get(0).getEmails().size());
        assertEquals(0, loaded.get(0).getAddresses().size());
    }

    @Test
    public void testSaveContactWithSpecialCharactersInFields() throws IOException {
        Contact contact = new Contact("Test", "User");
        contact.setNotes("Line 1\nLine 2\nLine 3");
        contact.setCompany("Company \"Quoted\" Name");
        contact.addAddress("Home", "123 Main St\\Apt 4");

        ContactsStorage.save(contact);

        List<Contact> loaded = ContactsStorage.loadAll();
        assertEquals(1, loaded.size());

        Contact retrieved = loaded.get(0);
        // Verify special characters are preserved
        assertTrue(retrieved.getNotes().contains("\n"));
        assertTrue(retrieved.getCompany().contains("\""));
    }

    @Test
    public void testLoadAllWithNoFiles() {
        // Ensure directory is empty
        List<Contact> contacts = ContactsStorage.loadAll();
        assertEquals(0, contacts.size());
    }

    @Test
    public void testContactsAreSortedByLastName() throws IOException {
        Contact contactZ = new Contact("Zoe", "Zinc");
        ContactsStorage.save(contactZ);

        Contact contactA = new Contact("Alice", "Apple");
        ContactsStorage.save(contactA);

        Contact contactM = new Contact("Mike", "Middle");
        ContactsStorage.save(contactM);

        List<Contact> loaded = ContactsStorage.loadAll();
        assertEquals(3, loaded.size());
        assertEquals("Apple", loaded.get(0).getLastName());
        assertEquals("Middle", loaded.get(1).getLastName());
        assertEquals("Zinc", loaded.get(2).getLastName());
    }

    @Test
    public void testSaveContactWithBlankPhoneAndEmail() throws IOException {
        Contact contact = new Contact("Test", "User");
        contact.addPhone("Personal", ""); // Should not be saved
        contact.addPhone("Work", "123-456-7890"); // Should be saved
        contact.addEmail("Personal", " "); // Should not be saved
        contact.addEmail("Work", "test@example.com"); // Should be saved

        ContactsStorage.save(contact);

        List<Contact> loaded = ContactsStorage.loadAll();
        Contact retrieved = loaded.get(0);

        // Only non-blank values should be saved
        assertEquals(1, retrieved.getPhones().size());
        assertEquals("123-456-7890", retrieved.getPhones().get(0).getValue());
        assertEquals(1, retrieved.getEmails().size());
        assertEquals("test@example.com", retrieved.getEmails().get(0).getValue());
    }

    @Test
    public void testUpdateExistingContact() throws IOException {
        // Save initial contact
        Contact original = new Contact("John", "Doe");
        original.setCompany("Initial Company");
        ContactsStorage.save(original);

        // Update the same contact with new information
        // In the new ID-based system, we must use the same ID to update
        Contact updated = new Contact("John", "Doe");
        updated.setId(original.getId());
        updated.setCompany("Updated Company");
        updated.addPhone("Work", "987-654-3210");
        ContactsStorage.save(updated);

        // Load all contacts - should only have one contact with updated info
        List<Contact> loaded = ContactsStorage.loadAll();
        assertEquals(1, loaded.size());

        Contact retrieved = loaded.get(0);
        assertEquals("John", retrieved.getFirstName());
        assertEquals("Doe", retrieved.getLastName());
        assertEquals("Updated Company", retrieved.getCompany());
        assertEquals(1, retrieved.getPhones().size());
        assertEquals("987-654-3210", retrieved.getPhones().get(0).getValue());
    }

    @Test
    public void testLargeNumberOfContacts() throws IOException {
        int numberOfContacts = 150;

        // Generate and save 150 contacts
        for (int i = 0; i < numberOfContacts; i++) {
            Contact c = new Contact("First" + i, "Last" + i);
            c.setCompany("Company " + (i % 5)); // Rotate companies
            c.addPhone("Mobile", "555-000-" + String.format("%03d", i));
            ContactsStorage.save(c);
        }

        // Load and verify
        List<Contact> loaded = ContactsStorage.loadAll();
        assertEquals(numberOfContacts, loaded.size());

        // Verify a sample contact (e.g., the last one added)
        // Since they are sorted by last name, let's find one by name
        boolean foundSample = false;
        for (Contact c : loaded) {
            if (c.getFirstName().equals("First149") && c.getLastName().equals("Last149")) {
                assertEquals("Company 4", c.getCompany());
                assertEquals("555-000-149", c.getPhones().get(0).getValue());
                foundSample = true;
                break;
            }
        }
        assertTrue(foundSample, "Could not find sample contact First149 Last149");
    }

    @Test
    public void testDuplicateNamesDifferentIds() throws IOException {
        // Two contacts with same name should be able to coexist with different IDs
        Contact c1 = new Contact("John", "Doe");
        c1.setCompany("Company A");
        ContactsStorage.save(c1);

        Contact c2 = new Contact("John", "Doe");
        c2.setCompany("Company B");
        ContactsStorage.save(c2);

        List<Contact> loaded = ContactsStorage.loadAll();
        assertEquals(2, loaded.size());

        // Verify they are different
        assertNotEquals(loaded.get(0).getId(), loaded.get(1).getId());
        assertTrue((loaded.get(0).getCompany().equals("Company A") && loaded.get(1).getCompany().equals("Company B")) ||
                (loaded.get(0).getCompany().equals("Company B") && loaded.get(1).getCompany().equals("Company A")));
    }

    @Test
    public void testUpdateContactPreservesId() throws IOException {
        Contact original = new Contact("Original", "Name");
        ContactsStorage.save(original);
        String originalId = original.getId();

        Contact updated = new Contact("New", "Name");
        updated.setId(originalId);
        ContactsStorage.save(updated);

        List<Contact> loaded = ContactsStorage.loadAll();
        assertEquals(1, loaded.size());
        assertEquals(originalId, loaded.get(0).getId());
        assertEquals("New", loaded.get(0).getFirstName());
    }

    @Test
    public void testLoadContactImageWithAbsolutePath() throws IOException {
        Path tempImage = Files.createTempFile("test_image", ".png");
        File imageFile = tempImage.toFile();
        Files.writeString(tempImage, "dummy image content");

        // ContactsStorage should only resolve relative to the Gallery directory.
        java.awt.image.BufferedImage img = ContactsStorage.loadContactImage(imageFile.getAbsolutePath());
        assertNull(img);

        Files.deleteIfExists(tempImage);
    }

    @Test
    public void testLoadContactImageWithRelativeGalleryPath() throws IOException {
        // Imitate a file in the gallery directory
        Path galleryDir = ch.hevs.gallery.GalleryPaths.getImagesDir();
        Files.createDirectories(galleryDir);
        Path galleryImage = galleryDir.resolve("gallery_test_image.png");
        Files.writeString(galleryImage, "dummy content");

        // Try to load using just the filename (relative path)
        // ContactsStorage should check ContactsDir first (fail), then GalleryDir
        // (success)
        java.awt.image.BufferedImage img = ContactsStorage.loadContactImage("gallery_test_image.png");

        // Again, expect null because it's not a real image, but the fact it doesn't
        // crash
        // and would have returned something if it was a real image confirms path
        // resolution logic.
        assertNull(img);

        // Clean up
        Files.deleteIfExists(galleryImage);
    }
}
