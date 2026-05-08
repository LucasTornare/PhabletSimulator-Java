package ch.hevs.contacts;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class LabeledValueTest {

    @Test
    public void testDefaultConstructor() {
        LabeledValue lv = new LabeledValue();
        assertNull(lv.getLabel());
        assertNull(lv.getValue());
    }

    @Test
    public void testConstructorWithParameters() {
        LabeledValue lv = new LabeledValue("Personal", "123-456-7890");
        assertEquals("Personal", lv.getLabel());
        assertEquals("123-456-7890", lv.getValue());
    }

    @Test
    public void testSetLabel() {
        LabeledValue lv = new LabeledValue();
        lv.setLabel("Work");
        assertEquals("Work", lv.getLabel());
    }

    @Test
    public void testSetValue() {
        LabeledValue lv = new LabeledValue();
        lv.setValue("john@example.com");
        assertEquals("john@example.com", lv.getValue());
    }

    @Test
    public void testSetLabelAndValue() {
        LabeledValue lv = new LabeledValue();
        lv.setLabel("Home");
        lv.setValue("123 Main St");
        assertEquals("Home", lv.getLabel());
        assertEquals("123 Main St", lv.getValue());
    }

    @Test
    public void testNullValues() {
        LabeledValue lv = new LabeledValue(null, null);
        assertNull(lv.getLabel());
        assertNull(lv.getValue());
    }

    @Test
    public void testEmptyStrings() {
        LabeledValue lv = new LabeledValue("", "");
        assertEquals("", lv.getLabel());
        assertEquals("", lv.getValue());
    }

    @Test
    public void testUpdateValues() {
        LabeledValue lv = new LabeledValue("Personal", "123-456-7890");
        lv.setLabel("Work");
        lv.setValue("+1 555 123 4567");
        assertEquals("Work", lv.getLabel());
        assertEquals("+1 555 123 4567", lv.getValue());
    }
}
