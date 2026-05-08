package ch.hevs.contacts;

import ch.hevs.phablet.os.ApplicationInterface;

/**
 * Application descriptor for the Contacts application inside the Phablet OS.
 *
 * <p>
 * This class provides basic metadata required by the Phablet launcher,
 * such as application name, author, version, and logo.
 * </p>
 *
 * <p>
 * Its sole purpose is to register the Contacts as a runnable application
 * within the Phablet environment.
 * </p>
 */
public class ContactAppInterface extends ApplicationInterface {

    public ContactAppInterface() {
        this.name = "Contacts";
        this.Author = "Florian Roduit";
        this.version = 1;
        this.logoFile = "contacts.png";
    }
}
