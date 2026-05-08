package ch.hevs.contacts;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Represents a contact with personal information such as name, company,
 * contact details (phone, email, address), and additional notes.
 *
 * <p>
 * It also stores paths to the contact's profile image and a cached map image.
 * </p>
 */
public class Contact {
    private String id;
    private String firstName;
    private String lastName;
    private String nickName;
    private String company;
    private final List<LabeledValue> phones = new ArrayList<>();
    private final List<LabeledValue> emails = new ArrayList<>();
    private final List<LabeledValue> addresses = new ArrayList<>();
    private String notes;
    private String imagePath; // Path to contact's profile image (relative to contacts directory)
    private String mapCachePath; // Path to cached map image for offline access

    /**
     * Default constructor. Generates a unique ID.
     */
    public Contact() {
        this.id = UUID.randomUUID().toString();
    }

    /**
     * Creates a new Contact with the specified first and last name.
     * Generates a unique ID.
     *
     * @param firstName The first name of the contact.
     * @param lastName  The last name of the contact.
     */
    public Contact(String firstName, String lastName) {
        this();
        this.firstName = firstName;
        this.lastName = lastName;
    }

    /**
     * Gets the unique ID of the contact.
     *
     * @return The unique ID.
     */
    public String getId() {
        return id;
    }

    /**
     * Sets the unique ID of the contact.
     *
     * @param id The unique ID to set.
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Gets the first name of the contact.
     *
     * @return The first name.
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Sets the first name of the contact.
     *
     * @param firstName The first name to set.
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * Gets the last name of the contact.
     *
     * @return The last name.
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Sets the last name of the contact.
     *
     * @param lastName The last name to set.
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     * Gets the nickname of the contact.
     *
     * @return The nickname.
     */
    public String getNickName() {
        return nickName;
    }

    /**
     * Sets the nickname of the contact.
     *
     * @param nickName The nickname to set.
     */
    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    /**
     * Gets the company name associated with the contact.
     *
     * @return The company name.
     */
    public String getCompany() {
        return company;
    }

    /**
     * Sets the company name associated with the contact.
     *
     * @param company The company name to set.
     */
    public void setCompany(String company) {
        this.company = company;
    }

    /**
     * Gets a read-only list of phone numbers.
     *
     * @return An unmodifiable list of phone numbers.
     */
    public List<LabeledValue> getPhones() {
        return Collections.unmodifiableList(phones);
    }

    /**
     * Sets the list of phone numbers.
     *
     * @param phones The list of phone numbers to set.
     */
    public void setPhones(List<LabeledValue> phones) {
        this.phones.clear();
        if (phones != null) {
            this.phones.addAll(phones);
        }
    }

    /**
     * Gets a read-only list of email addresses.
     *
     * @return An unmodifiable list of email addresses.
     */
    public List<LabeledValue> getEmails() {
        return Collections.unmodifiableList(emails);
    }

    /**
     * Sets the list of email addresses.
     *
     * @param emails The list of email addresses to set.
     */
    public void setEmails(List<LabeledValue> emails) {
        this.emails.clear();
        if (emails != null) {
            this.emails.addAll(emails);
        }
    }

    /**
     * Gets a read-only list of addresses.
     *
     * @return An unmodifiable list of addresses.
     */
    public List<LabeledValue> getAddresses() {
        return Collections.unmodifiableList(addresses);
    }

    /**
     * Sets the list of addresses.
     *
     * @param addresses The list of addresses to set.
     */
    public void setAddresses(List<LabeledValue> addresses) {
        this.addresses.clear();
        if (addresses != null) {
            this.addresses.addAll(addresses);
        }
    }

    /**
     * Gets the notes associated with the contact.
     *
     * @return The notes.
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Sets the notes associated with the contact.
     *
     * @param notes The notes to set.
     */
    public void setNotes(String notes) {
        this.notes = notes;
    }

    /**
     * Gets the path to the contact's profile image.
     *
     * @return The image path (relative to contacts directory).
     */
    public String getImagePath() {
        return imagePath;
    }

    /**
     * Sets the path to the contact's profile image.
     *
     * @param imagePath The image path to set.
     */
    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    /**
     * Gets the path to the cached map image.
     *
     * @return The map cache path.
     */
    public String getMapCachePath() {
        return mapCachePath;
    }

    /**
     * Sets the path to the cached map image.
     *
     * @param mapCachePath The map cache path to set.
     */
    public void setMapCachePath(String mapCachePath) {
        this.mapCachePath = mapCachePath;
    }

    // Add a phone number with label
    /**
     * Adds a phone number with a specified label.
     *
     * @param label The label for the phone number (e.g., "Mobile", "Work").
     * @param value The phone number.
     */
    public void addPhone(String label, String value) {
        if (label != null && !label.trim().isEmpty() && value != null && !value.trim().isEmpty()) {
            phones.add(new LabeledValue(label, value));
        }
    }

    // Add an email with label
    /**
     * Adds an email address with a specified label.
     *
     * @param label The label for the email (e.g., "Personal", "Work").
     * @param value The email address.
     */
    public void addEmail(String label, String value) {
        if (label != null && !label.trim().isEmpty() && value != null && !value.trim().isEmpty()) {
            emails.add(new LabeledValue(label, value));
        }
    }

    // Add an address with label
    /**
     * Adds an address with a specified label.
     *
     * @param label The label for the address (e.g., "Home", "Office").
     * @param value The address.
     */
    public void addAddress(String label, String value) {
        if (label != null && !label.trim().isEmpty() && value != null && !value.trim().isEmpty()) {
            addresses.add(new LabeledValue(label, value));
        }
    }

    // Remove a phone number by index
    /**
     * Removes a phone number by index.
     *
     * @param index The index of the phone number to remove.
     * @return {@code true} if the removal was successful, {@code false} otherwise.
     */
    public boolean removePhone(int index) {
        if (index >= 0 && index < phones.size()) {
            phones.remove(index);
            return true;
        }
        return false;
    }

    // Remove an email by index
    /**
     * Removes an email address by index.
     *
     * @param index The index of the email to remove.
     * @return {@code true} if the removal was successful, {@code false} otherwise.
     */
    public boolean removeEmail(int index) {
        if (index >= 0 && index < emails.size()) {
            emails.remove(index);
            return true;
        }
        return false;
    }

    // Remove an address by index
    /**
     * Removes an address by index.
     *
     * @param index The index of the address to remove.
     * @return {@code true} if the removal was successful, {@code false} otherwise.
     */
    public boolean removeAddress(int index) {
        if (index >= 0 && index < addresses.size()) {
            addresses.remove(index);
            return true;
        }
        return false;
    }

    /**
     * Returns a display name for the contact, typically "LastName, FirstName" or
     * just one of them.
     * Includes the nickname in parentheses if present.
     *
     * @return The formatted display name.
     */
    public String displayName() {
        StringBuilder sb = new StringBuilder();
        if (lastName != null && !lastName.isBlank())
            sb.append(lastName);
        if (firstName != null && !firstName.isBlank()) {
            if (sb.length() > 0)
                sb.append(", ");
            sb.append(firstName);
        }
        if (nickName != null && !nickName.isBlank()) {
            sb.append(" (").append(nickName).append(")");
        }
        if (sb.length() == 0) {
            return "<Unnamed Contact>";
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return displayName();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Contact contact = (Contact) o;
        return Objects.equals(id, contact.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /**
     * Returns a comparator that sorts contacts by last name, then first name,
     * case-insensitively.
     *
     * @return A comparator for sorting contacts.
     */
    public static Comparator<Contact> lastNameComparator() {
        return Comparator
                .comparing((Contact c) -> c.getLastName() == null ? "" : c.getLastName(), String.CASE_INSENSITIVE_ORDER)
                .thenComparing(c -> c.getFirstName() == null ? "" : c.getFirstName(), String.CASE_INSENSITIVE_ORDER);
    }

    /**
     * Returns a new list of contacts sorted by last name.
     *
     * @param list The list of contacts to sort.
     * @return A new sorted list.
     */
    public static List<Contact> sortedByLastName(List<Contact> list) {
        ArrayList<Contact> copy = new ArrayList<>(list);
        copy.sort(lastNameComparator());
        return Collections.unmodifiableList(copy);
    }

    /**
     * Builder pattern for creating Contact instances with a fluent API.
     *
     * Why use a Builder?
     * 1. Simplifies object creation when there are many optional fields.
     * 2. Improves readability (it reads like a sentence).
     * 3. Makes it impossible to mix up the order of parameters (like in a long
     * constructor).
     */
    public static class Builder {
        private final Contact contact = new Contact();

        /**
         * Sets the ID for this contact.
         *
         * @param id The unique ID.
         * @return This builder instance (allows method chaining/fluent API).
         */
        public Builder withId(String id) {
            contact.setId(id);
            // By returning 'this' (the current Builder instance), we can
            // call another method immediately on the result: .withFirstName(...).
            return this;
        }

        /**
         * Sets the first name.
         *
         * @param firstName The first name.
         * @return This builder instance.
         */
        public Builder withFirstName(String firstName) {
            contact.setFirstName(firstName);
            return this;
        }

        /**
         * Sets the last name.
         *
         * @param lastName The last name.
         * @return This builder instance.
         */
        public Builder withLastName(String lastName) {
            contact.setLastName(lastName);
            return this;
        }

        /**
         * Sets the nickname.
         *
         * @param nickName The nickname.
         * @return This builder instance.
         */
        public Builder withNickName(String nickName) {
            contact.setNickName(nickName);
            return this;
        }

        /**
         * Sets the company name.
         *
         * @param company The company name.
         * @return This builder instance.
         */
        public Builder withCompany(String company) {
            contact.setCompany(company);
            return this;
        }

        /**
         * Sets the list of phone numbers.
         *
         * @param phones The phone numbers.
         * @return This builder instance.
         */
        public Builder withPhones(List<LabeledValue> phones) {
            contact.setPhones(phones);
            return this;
        }

        /**
         * Sets the list of email addresses.
         *
         * @param emails The email addresses.
         * @return This builder instance.
         */
        public Builder withEmails(List<LabeledValue> emails) {
            contact.setEmails(emails);
            return this;
        }

        /**
         * Sets the list of addresses.
         *
         * @param addresses The addresses.
         * @return This builder instance.
         */
        public Builder withAddresses(List<LabeledValue> addresses) {
            contact.setAddresses(addresses);
            return this;
        }

        /**
         * Sets the notes.
         *
         * @param notes The notes.
         * @return This builder instance.
         */
        public Builder withNotes(String notes) {
            contact.setNotes(notes);
            return this;
        }

        /**
         * Sets the image path.
         *
         * @param imagePath The image path.
         * @return This builder instance.
         */
        public Builder withImagePath(String imagePath) {
            contact.setImagePath(imagePath);
            return this;
        }

        /**
         * Sets the map cache path.
         *
         * @param mapCachePath The map cache path.
         * @return This builder instance.
         */
        public Builder withMapCachePath(String mapCachePath) {
            contact.setMapCachePath(mapCachePath);
            return this;
        }

        /**
         * Builds and returns the finished Contact instance.
         * This "closes" the builder and gives you the final object.
         *
         * @return The constructed Contact.
         */
        public Contact build() {
            return contact;
        }
    }
}
