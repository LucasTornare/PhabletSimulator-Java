package ch.hevs.contacts;

/**
 * Represents a value with a label, such as a phone number ("Mobile", "Home")
 * or an email address ("Work", "Personal").
 */
public class LabeledValue {
    private String label; // e.g. Personal, Work
    private String value; // e.g. phone number, email, address

    /**
     * Default constructor.
     */
    public LabeledValue() {
    }

    /**
     * Creates a new LabeledValue with the specified label and value.
     *
     * @param label The label (e.g., "Mobile", "Work").
     * @param value The value (e.g., phone number, email).
     */
    public LabeledValue(String label, String value) {
        this.label = label;
        this.value = value;
    }

    /**
     * Gets the label.
     *
     * @return The label.
     */
    public String getLabel() {
        return label;
    }

    /**
     * Sets the label.
     *
     * @param label The label to set.
     */
    public void setLabel(String label) {
        this.label = label;
    }

    /**
     * Gets the value.
     *
     * @return The value.
     */
    public String getValue() {
        return value;
    }

    /**
     * Sets the value.
     *
     * @param value The value to set.
     */
    public void setValue(String value) {
        this.value = value;
    }
}
