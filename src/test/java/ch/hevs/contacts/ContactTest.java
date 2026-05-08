package ch.hevs.contacts;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class ContactTest {

    private Contact contact;

    @BeforeEach
    public void setUp() {
        contact = new Contact("John", "Doe");
    }

    @Test
    public void testConstructor() {
        assertEquals("John", contact.getFirstName());
        assertEquals("Doe", contact.getLastName());
    }

    @Test
    public void testDefaultConstructor() {
        Contact emptyContact = new Contact();
        assertNull(emptyContact.getFirstName());
        assertNull(emptyContact.getLastName());
    }

    @Test
    public void testSettersAndGetters() {
        contact.setFirstName("Jane");
        contact.setLastName("Smith");
        contact.setNickName("Janey");
        contact.setCompany("TechCorp");
        contact.setNotes("Important client");

        assertEquals("Jane", contact.getFirstName());
        assertEquals("Smith", contact.getLastName());
        assertEquals("Janey", contact.getNickName());
        assertEquals("TechCorp", contact.getCompany());
        assertEquals("Important client", contact.getNotes());
    }

    @Test
    public void testAddPhone() {
        contact.addPhone("Personal", "123-456-7890");
        contact.addPhone("Work", "+1 555 123 4567");

        List<LabeledValue> phones = contact.getPhones();
        assertEquals(2, phones.size());
        assertEquals("Personal", phones.get(0).getLabel());
        assertEquals("123-456-7890", phones.get(0).getValue());
        assertEquals("Work", phones.get(1).getLabel());
    }

    @Test
    public void testAddPhoneWithEmptyValue() {
        contact.addPhone("Personal", "");
        contact.addPhone("Work", "   ");
        contact.addPhone("", "123-456-7890");

        List<LabeledValue> phones = contact.getPhones();
        assertEquals(0, phones.size()); // Empty or blank values should not be added
    }

    @Test
    public void testAddEmail() {
        contact.addEmail("Personal", "john@example.com");
        contact.addEmail("Work", "john.doe@company.com");

        List<LabeledValue> emails = contact.getEmails();
        assertEquals(2, emails.size());
        assertEquals("Personal", emails.get(0).getLabel());
        assertEquals("john@example.com", emails.get(0).getValue());
    }

    @Test
    public void testAddEmailWithEmptyValue() {
        contact.addEmail("Personal", "");
        contact.addEmail("Work", "   ");
        contact.addEmail("", "test@example.com");

        List<LabeledValue> emails = contact.getEmails();
        assertEquals(0, emails.size()); // Empty or blank values should not be added
    }

    @Test
    public void testAddAddress() {
        contact.addAddress("Home", "123 Main St");
        contact.addAddress("Work", "456 Corporate Blvd");

        List<LabeledValue> addresses = contact.getAddresses();
        assertEquals(2, addresses.size());
        assertEquals("Home", addresses.get(0).getLabel());
        assertEquals("123 Main St", addresses.get(0).getValue());
    }

    @Test
    public void testRemovePhone() {
        contact.addPhone("Personal", "123-456-7890");
        contact.addPhone("Work", "+1 555 123 4567");

        assertTrue(contact.removePhone(0));
        assertEquals(1, contact.getPhones().size());
        assertEquals("Work", contact.getPhones().get(0).getLabel());

        assertFalse(contact.removePhone(5)); // Invalid index
        assertFalse(contact.removePhone(-1)); // Negative index
    }

    @Test
    public void testRemoveEmail() {
        contact.addEmail("Personal", "john@example.com");
        contact.addEmail("Work", "john.doe@company.com");

        assertTrue(contact.removeEmail(1));
        assertEquals(1, contact.getEmails().size());
        assertEquals("Personal", contact.getEmails().get(0).getLabel());

        assertFalse(contact.removeEmail(5)); // Invalid index
    }

    @Test
    public void testRemoveAddress() {
        contact.addAddress("Home", "123 Main St");
        contact.addAddress("Work", "456 Corporate Blvd");

        assertTrue(contact.removeAddress(0));
        assertEquals(1, contact.getAddresses().size());
        assertEquals("Work", contact.getAddresses().get(0).getLabel());
    }

    @Test
    public void testDisplayName() {
        assertEquals("Doe, John", contact.displayName());

        contact.setNickName("Johnny");
        assertEquals("Doe, John (Johnny)", contact.displayName());

        Contact noLastName = new Contact();
        noLastName.setFirstName("John");
        assertEquals("John", noLastName.displayName());

        Contact noFirstName = new Contact();
        noFirstName.setLastName("Doe");
        assertEquals("Doe", noFirstName.displayName());

        Contact emptyContact = new Contact();
        assertEquals("<Unnamed Contact>", emptyContact.displayName());
    }

    @Test
    public void testToString() {
        assertEquals(contact.displayName(), contact.toString());
    }

    @Test
    public void testEquals() {
        Contact contact2 = new Contact("John", "Doe");
        // Different IDs, so they should NOT be equal even with same names
        assertFalse(contact.equals(contact2));

        // Same ID, different names, they should be equal
        contact2.setId(contact.getId());
        contact2.setFirstName("Jane");
        assertTrue(contact.equals(contact2));

        assertFalse(contact.equals(null));
        assertTrue(contact.equals(contact)); // Same object
    }

    @Test
    public void testHashCode() {
        Contact contact2 = new Contact("John", "Doe");
        contact2.setId(contact.getId());
        assertEquals(contact.hashCode(), contact2.hashCode());

        Contact contact3 = new Contact("John", "Doe"); // Different ID
        assertNotEquals(contact.hashCode(), contact3.hashCode());
    }

    @Test
    public void testSetPhones() {
        List<LabeledValue> phones = List.of(
                new LabeledValue("Personal", "123-456-7890"),
                new LabeledValue("Work", "+1 555 123 4567"));
        contact.setPhones(phones);

        assertEquals(2, contact.getPhones().size());
        assertEquals("Personal", contact.getPhones().get(0).getLabel());
    }

    @Test
    public void testSetEmails() {
        List<LabeledValue> emails = List.of(
                new LabeledValue("Personal", "john@example.com"),
                new LabeledValue("Work", "john.doe@company.com"));
        contact.setEmails(emails);

        assertEquals(2, contact.getEmails().size());
        assertEquals("Personal", contact.getEmails().get(0).getLabel());
    }

    @Test
    public void testSetAddresses() {
        List<LabeledValue> addresses = List.of(
                new LabeledValue("Home", "123 Main St"),
                new LabeledValue("Work", "456 Corporate Blvd"));
        contact.setAddresses(addresses);

        assertEquals(2, contact.getAddresses().size());
        assertEquals("Home", contact.getAddresses().get(0).getLabel());
    }

    @Test
    public void testLastNameComparator() {
        Contact contact1 = new Contact("Alice", "Anderson");
        Contact contact2 = new Contact("Bob", "Brown");
        Contact contact3 = new Contact("Charlie", "Anderson");

        List<Contact> contacts = List.of(contact2, contact3, contact1);
        List<Contact> sorted = Contact.sortedByLastName(contacts);

        assertEquals("Anderson", sorted.get(0).getLastName());
        assertEquals("Alice", sorted.get(0).getFirstName());
        assertEquals("Anderson", sorted.get(1).getLastName());
        assertEquals("Charlie", sorted.get(1).getFirstName());
        assertEquals("Brown", sorted.get(2).getLastName());
    }

    @Test
    public void testSortedByLastNameCaseInsensitive() {
        Contact contact1 = new Contact("Alice", "anderson");
        Contact contact2 = new Contact("Bob", "Brown");

        List<Contact> contacts = List.of(contact2, contact1);
        List<Contact> sorted = Contact.sortedByLastName(contacts);

        assertEquals("anderson", sorted.get(0).getLastName());
        assertEquals("Brown", sorted.get(1).getLastName());
    }

    @Test
    public void testUnmodifiableListsReturned() {
        contact.addPhone("Personal", "123-456-7890");
        List<LabeledValue> phones = contact.getPhones();

        assertThrows(UnsupportedOperationException.class, () -> {
            phones.add(new LabeledValue("Work", "555-555-5555"));
        });
    }
}
