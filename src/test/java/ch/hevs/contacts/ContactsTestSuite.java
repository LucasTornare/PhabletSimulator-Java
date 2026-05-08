package ch.hevs.contacts;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

/**
 * Test Suite for the Contacts package.
 * This suite runs all test classes for comprehensive coverage of the contacts functionality.
 */
@Suite
@SelectClasses({
    ValidationUtilsTest.class,
    LabeledValueTest.class,
    ContactTest.class,
    ContactsStorageTest.class
})
public class ContactsTestSuite {
    // This class remains empty. It is used only as a holder for the above annotations.
}
