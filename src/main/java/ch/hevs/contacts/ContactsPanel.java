package ch.hevs.contacts;

import ch.hevs.gallery.GalleryPaths;
import ch.hevs.phablet.util.AppConfig;
import com.google.gson.JsonObject;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Main UI panel for the Contacts application.
 * Identifies two main views: a list view of contacts and an editor view for
 * details.
 * Also handles map integration and contact image management.
 */
public class ContactsPanel extends JPanel {
    // Navigation (two screens)
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);

    // List screen components
    private final DefaultListModel<Contact> listModel = new DefaultListModel<>();
    private final JList<Contact> contactsList = new JList<>(listModel);
    private final JTextField searchField = new JTextField();
    private JPanel listView;
    private JPanel mapFullView;
    private JLabel mapFullLabel = new JLabel();
    private JPanel editorView;
    private Contact currentContact; // null/new for create, non-null for edit

    private final GoogleMapClient googleMapClient;

    // Handlers for image and map operations
    private ContactImageHandler imageHandler;
    private ContactMapHandler mapHandler;

    // Basic fields
    private final JTextField tfFirstName = new JTextField();
    private final JTextField tfLastName = new JTextField();
    private final JTextField tfNickName = new JTextField();
    private final JTextField tfCompany = new JTextField();

    // Dynamic groups
    private final JPanel phonesPanel = new JPanel();
    private final JPanel emailsPanel = new JPanel();
    private final JPanel addressesPanel = new JPanel();

    private final JTextArea taNotes = new JTextArea(5, 20);

    private List<Contact> allContacts = new ArrayList<>();

    /**
     * Creates the contacts panel, initializes views, and loads contact data.
     */
    public ContactsPanel() {
        setLayout(new BorderLayout());

        // Initialize GoogleMapClient with API key from AppConfig
        String apiKey = AppConfig.getApiKey("contacts", "GOOGLE_MAPS_API_KEY", "Paste your Google Maps API key here");
        this.googleMapClient = new GoogleMapClient(apiKey);

        // Initialize handlers
        this.imageHandler = new ContactImageHandler(this);
        this.mapHandler = new ContactMapHandler(googleMapClient, mapFullLabel, cardLayout, cards);

        // Build and add both screens
        buildListView();
        buildEditorView();
        buildMapFullView();

        cards.add(listView, "LIST");
        cards.add(editorView, "EDITOR");
        cards.add(mapFullView, "MAP_FULL");
        add(cards, BorderLayout.CENTER);

        // Load existing
        reloadContacts();
        showList();
    }

    /**
     * Builds the contact list view with search and add functionality.
     */
    private void buildListView() {
        listView = new JPanel(new BorderLayout(5, 5));
        listView.setBorder(new EmptyBorder(10, 10, 10, 10));

        // top: search + add
        JPanel top = new JPanel(new BorderLayout(5, 5));
        top.add(new JLabel("Search:"), BorderLayout.WEST);
        top.add(searchField, BorderLayout.CENTER);
        JButton btnAdd = new JButton("Add Contact");
        btnAdd.addActionListener(e -> {
            currentContact = null; // new contact
            clearForm();
            showEditor();
        });
        top.add(btnAdd, BorderLayout.EAST);
        listView.add(top, BorderLayout.NORTH);

        contactsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane listScroll = new JScrollPane(contactsList);
        listView.add(listScroll, BorderLayout.CENTER);

        // Wire events
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filterList();
            }
        });

        // Open editor on double click or Enter
        contactsList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    Contact c = contactsList.getSelectedValue();
                    if (c != null) {
                        currentContact = c;
                        populateForm(c);
                        showEditor();
                    }
                }
            }
        });
        contactsList.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    Contact c = contactsList.getSelectedValue();
                    if (c != null) {
                        currentContact = c;
                        populateForm(c);
                        showEditor();
                    }
                }
            }
        });
    }

    /**
     * Builds the contact editor view with form fields, image chooser, and
     * validaton.
     */
    private void buildEditorView() {
        editorView = new JPanel(new BorderLayout());
        editorView.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        // Contact image section at the top
        JPanel imageSection = imageHandler.createImagePanel();
        form.add(imageSection);

        form.add(labeled(tfFirstName, "First Name"));
        form.add(labeled(tfLastName, "Last Name"));
        form.add(labeled(tfNickName, "Nick Name"));
        form.add(labeled(tfCompany, "Company"));

        phonesPanel.setLayout(new BoxLayout(phonesPanel, BoxLayout.Y_AXIS));
        emailsPanel.setLayout(new BoxLayout(emailsPanel, BoxLayout.Y_AXIS));
        addressesPanel.setLayout(new BoxLayout(addressesPanel, BoxLayout.Y_AXIS));

        // initial rows
        addLabeledRow(phonesPanel, "Personal");
        addLabeledRow(emailsPanel, "Personal");
        addLabeledRow(addressesPanel, "Personal");

        form.add(groupWithAddButton("Phones", phonesPanel, () -> addLabeledRow(phonesPanel, "Work")));
        form.add(groupWithAddButton("Emails", emailsPanel, () -> addLabeledRow(emailsPanel, "Work")));
        form.add(groupWithAddButton("Addresses", addressesPanel, () -> addLabeledRow(addressesPanel, "Work")));

        JScrollPane notesScroll = new JScrollPane(taNotes);
        JPanel notesPanel = new JPanel(new BorderLayout());
        notesPanel.add(new JLabel("Notes"), BorderLayout.NORTH);
        notesPanel.add(notesScroll, BorderLayout.CENTER);
        notesPanel.setBorder(new EmptyBorder(10, 0, 0, 0));
        form.add(notesPanel);

        // Map section to display address location
        JPanel mapSection = mapHandler.createMapSection();
        form.add(mapSection);

        editorView.add(new JScrollPane(form), BorderLayout.CENTER);

        // Footer with actions
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnBack = new JButton("Back");
        btnBack.addActionListener(e -> {
            if (hasUnsavedChanges()) {
                int result = JOptionPane.showConfirmDialog(this,
                        "You have unsaved changes. Do you want to save them before leaving?",
                        "Unsaved Changes",
                        JOptionPane.YES_NO_CANCEL_OPTION,
                        JOptionPane.WARNING_MESSAGE);

                if (result == JOptionPane.YES_OPTION) {
                    if (saveContact()) {
                        showList();
                    }
                } else if (result == JOptionPane.NO_OPTION) {
                    showList();
                }
                // If CANCEL_OPTION, do nothing (stay in editor)
            } else {
                showList();
            }
        });
        JButton btnSave = new JButton("Save");
        btnSave.addActionListener(e -> {
            if (saveContact()) {
                showList();
            }
        });
        JButton btnDelete = new JButton("Delete");
        btnDelete.addActionListener(e -> deleteContact());
        footer.add(btnBack);
        footer.add(btnSave);
        footer.add(btnDelete);
        editorView.add(footer, BorderLayout.SOUTH);
    }

    /**
     * Builds the full-screen map view.
     */
    private void buildMapFullView() {
        mapFullView = new JPanel(new BorderLayout());
        mapFullView.setBorder(new EmptyBorder(10, 10, 10, 10));

        mapFullLabel.setHorizontalAlignment(SwingConstants.CENTER);
        JScrollPane scrollPane = new JScrollPane(mapFullLabel);
        mapFullView.add(scrollPane, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton btnBack = new JButton("Back to Contact");
        btnBack.addActionListener(e -> cardLayout.show(cards, "EDITOR"));
        footer.add(btnBack);
        mapFullView.add(footer, BorderLayout.SOUTH);
    }

    /**
     * Shows the contact list view.
     */
    private void showList() {
        // Refresh listing and clear selection
        filterList();
        contactsList.clearSelection();
        cardLayout.show(cards, "LIST");
        searchField.requestFocusInWindow();
    }

    /**
     * Shows the contact editor view.
     */
    private void showEditor() {
        cardLayout.show(cards, "EDITOR");
        tfFirstName.requestFocusInWindow();
    }

    /**
     * Reloads contacts from storage and refreshes the list.
     */
    private void reloadContacts() {
        allContacts = ContactsStorage.loadAll();
        refreshList(allContacts);
    }

    /**
     * Refreshes the list model with the provided contacts.
     *
     * @param contacts The list of contacts to display.
     */
    private void refreshList(List<Contact> contacts) {
        listModel.clear();
        for (Contact c : Contact.sortedByLastName(contacts)) {
            listModel.addElement(c);
        }
    }

    /**
     * Filters the contact list based on the search field text.
     */
    private void filterList() {
        String q = searchField.getText();
        if (q == null || q.isBlank()) {
            refreshList(allContacts);
            return;
        }
        String qq = q.toLowerCase();
        List<Contact> filtered = allContacts.stream()
                .filter(c -> (safe(c.getFirstName()).toLowerCase().contains(qq)) ||
                        (safe(c.getLastName()).toLowerCase().contains(qq)) ||
                        (safe(c.getNickName()).toLowerCase().contains(qq)) ||
                        (safe(c.getCompany()).toLowerCase().contains(qq)))
                .collect(Collectors.toList());
        refreshList(filtered);
    }

    /**
     * Safely returns a string, converting null to empty string.
     *
     * @param s The string to check.
     * @return The string or empty if null.
     */
    private String safe(String s) {
        return s == null ? "" : s;
    }

    /**
     * Creates a labeled panel for a form field.
     *
     * @param field The component field.
     * @param label The label text.
     * @return A panel containing the label and field.
     */
    private JPanel labeled(JComponent field, String label) {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        JLabel l = new JLabel(label);
        p.add(l, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        p.setBorder(new EmptyBorder(5, 0, 0, 0));
        return p;
    }

    /**
     * Creates a group panel with a title and an "Add" button.
     *
     * @param title   The group title.
     * @param content The content panel.
     * @param onAdd   The action to run when "Add" is clicked.
     * @return The constructed panel.
     */
    private JPanel groupWithAddButton(String title, JPanel content, Runnable onAdd) {
        JPanel group = new JPanel(new BorderLayout());
        JPanel header = new JPanel(new BorderLayout());
        header.add(new JLabel(title), BorderLayout.WEST);
        JButton add = new JButton("Add");
        add.addActionListener(e -> {
            onAdd.run();
            content.revalidate();
            content.repaint();
        });
        header.add(add, BorderLayout.EAST);
        group.add(header, BorderLayout.NORTH);
        group.add(content, BorderLayout.CENTER);
        group.setBorder(new EmptyBorder(10, 0, 0, 0));
        return group;
    }

    /**
     * Adds a dynamic row with a label selector, text field, and remove button.
     *
     * @param container    The parent container.
     * @param defaultLabel The default label selected.
     */
    private void addLabeledRow(JPanel container, String defaultLabel) {
        JPanel row = new JPanel(new BorderLayout(5, 5));
        String[] labels = new String[] { "Personal", "Work", "Other" };
        JComboBox<String> combo = new JComboBox<>(labels);
        combo.setSelectedItem(defaultLabel);
        JTextField tf = new JTextField();
        JButton remove = new JButton("-");
        remove.addActionListener(e -> {
            container.remove(row);
            container.revalidate();
            container.repaint();
        });
        row.add(combo, BorderLayout.WEST);
        row.add(tf, BorderLayout.CENTER);
        row.add(remove, BorderLayout.EAST);
        row.putClientProperty("combo", combo);
        row.putClientProperty("field", tf);
        container.add(row);
    }

    /**
     * Collects data from dynamic rows into a list of LabeledValues.
     *
     * @param container The container with rows.
     * @return A list of LabeledValue objects.
     */
    private List<LabeledValue> collectRows(JPanel container) {
        List<LabeledValue> list = new ArrayList<>();
        for (Component c : container.getComponents()) {
            if (c instanceof JPanel row) {
                JComboBox<?> combo = (JComboBox<?>) row.getClientProperty("combo");
                JTextField tf = (JTextField) row.getClientProperty("field");
                if (tf != null) {
                    String val = tf.getText();
                    if (val != null && !val.isBlank()) {
                        String label = Objects.toString(combo != null ? combo.getSelectedItem() : "", "");
                        list.add(new LabeledValue(label, val));
                    }
                }
            }
        }
        return list;
    }

    /**
     * Populates a dynamic group container with existing values.
     *
     * @param container The container to populate.
     * @param values    The list of values to add.
     */
    private void populateGroup(JPanel container, List<LabeledValue> values) {
        container.removeAll();
        if (values == null || values.isEmpty()) {
            addLabeledRow(container, "Personal");
        } else {
            for (LabeledValue v : values) {
                JPanel row = new JPanel(new BorderLayout(5, 5));
                String[] labels = new String[] { "Personal", "Work", "Other" };
                JComboBox<String> combo = new JComboBox<>(labels);
                if (v.getLabel() != null)
                    combo.setSelectedItem(v.getLabel());
                JTextField tf = new JTextField(v.getValue() == null ? "" : v.getValue());
                JButton remove = new JButton("-");
                remove.addActionListener(e -> {
                    container.remove(row);
                    container.revalidate();
                    container.repaint();
                });
                row.add(combo, BorderLayout.WEST);
                row.add(tf, BorderLayout.CENTER);
                row.add(remove, BorderLayout.EAST);
                row.putClientProperty("combo", combo);
                row.putClientProperty("field", tf);
                container.add(row);
            }
        }
        container.revalidate();
        container.repaint();
    }

    /**
     * Populates the editor form with data from a contact.
     *
     * @param c The contact to edit.
     */
    private void populateForm(Contact c) {
        tfFirstName.setText(safe(c.getFirstName()));
        tfLastName.setText(safe(c.getLastName()));
        tfNickName.setText(safe(c.getNickName()));
        tfCompany.setText(safe(c.getCompany()));
        taNotes.setText(safe(c.getNotes()));
        populateGroup(phonesPanel, c.getPhones());
        populateGroup(emailsPanel, c.getEmails());
        populateGroup(addressesPanel, c.getAddresses());

        // Delegate image loading to imageHandler
        imageHandler.displayImage(c.getImagePath());

        // Delegate map display to mapHandler
        mapHandler.updateMap(c);
    }

    /**
     * Clears the editor form fields.
     */
    private void clearForm() {
        tfFirstName.setText("");
        tfLastName.setText("");
        tfNickName.setText("");
        tfCompany.setText("");
        taNotes.setText("");
        phonesPanel.removeAll();
        emailsPanel.removeAll();
        addressesPanel.removeAll();
        addLabeledRow(phonesPanel, "Personal");
        addLabeledRow(emailsPanel, "Personal");
        addLabeledRow(addressesPanel, "Personal");
        phonesPanel.revalidate();
        emailsPanel.revalidate();
        addressesPanel.revalidate();

        // Reset image components via handler
        imageHandler.removeImage();

        // Clear the map display via handler
        mapHandler.clearMap();
    }

    /**
     * Validates and saves the current contact being edited.
     *
     * @return {@code true} if saved successfully, {@code false} otherwise.
     */
    private boolean saveContact() {
        // Collect rows
        List<LabeledValue> phones = collectRows(phonesPanel);
        List<LabeledValue> emails = collectRows(emailsPanel);
        List<LabeledValue> addresses = collectRows(addressesPanel);

        // Build contact using Builder pattern
        Contact.Builder builder = new Contact.Builder()
                .withFirstName(tfFirstName.getText())
                .withLastName(tfLastName.getText())
                .withNickName(tfNickName.getText())
                .withCompany(tfCompany.getText())
                .withPhones(phones)
                .withEmails(emails)
                .withAddresses(addresses)
                .withNotes(taNotes.getText());

        if (currentContact != null) {
            builder.withId(currentContact.getId());
        }

        // Handle contact image via imageHandler
        File selectedFile = imageHandler.getSelectedImageFile();
        if (selectedFile != null) {
            builder.withImagePath(selectedFile.getName());
        } else {
            builder.withImagePath(imageHandler.getCurrentImagePath());
        }

        // Handle map cache via mapHandler
        String newAddress = addresses.isEmpty() ? null : addresses.get(0).getValue();
        String oldAddress = (currentContact != null && !currentContact.getAddresses().isEmpty())
                ? currentContact.getAddresses().get(0).getValue()
                : null;

        if (newAddress != null) {
            if (oldAddress != null && oldAddress.equals(newAddress) && currentContact.getMapCachePath() != null) {
                builder.withMapCachePath(currentContact.getMapCachePath());
            } else {
                String mapCachePath = mapHandler.generateMapCachePath(newAddress);
                if (mapCachePath != null) {
                    builder.withMapCachePath(mapCachePath);
                }
            }
        }

        Contact contactToSave = builder.build();

        // Validate using ContactValidator
        ContactValidator validator = new ContactValidator();
        ContactValidator.ValidationResult validationResult = validator.validate(contactToSave);

        if (!validationResult.isValid()) {
            JOptionPane.showMessageDialog(this,
                    "Please correct the following errors:\n\n" + validationResult.getErrorMessage(),
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }

        try {
            ContactsStorage.save(contactToSave);
            imageHandler.resetSelectedFile();
            reloadContacts();
            searchField.setText("");
            return true;
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to save contact: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    /**
     * Deletes the current contact after confirmation.
     */
    private void deleteContact() {
        if (currentContact == null) {
            // Should not happen, but just in case
            return;
        }

        // Show confirmation dialog
        int result = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this contact?\n" + currentContact.displayName(),
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            try {
                // Delete the contact from storage
                ContactsStorage.delete(currentContact);

                reloadContacts();
                showList();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Failed to delete contact: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Checks if there are any unsaved changes in the editor form.
     *
     * @return {@code true} if there are unsaved changes, {@code false} otherwise.
     */
    private boolean hasUnsavedChanges() {
        // If creating a new contact, any non-empty field is a change
        if (currentContact == null) {
            return !tfFirstName.getText().isBlank() ||
                    !tfLastName.getText().isBlank() ||
                    !tfNickName.getText().isBlank() ||
                    !tfCompany.getText().isBlank() ||
                    !taNotes.getText().isBlank() ||
                    !collectRows(phonesPanel).isEmpty() ||
                    !collectRows(emailsPanel).isEmpty() ||
                    !collectRows(addressesPanel).isEmpty() ||
                    imageHandler.getSelectedImageFile() != null;
        }

        // Check basic fields
        if (!safe(currentContact.getFirstName()).equals(tfFirstName.getText()) ||
                !safe(currentContact.getLastName()).equals(tfLastName.getText()) ||
                !safe(currentContact.getNickName()).equals(tfNickName.getText()) ||
                !safe(currentContact.getCompany()).equals(tfCompany.getText()) ||
                !safe(currentContact.getNotes()).equals(taNotes.getText())) {
            return true;
        }

        // Check image changes via handler
        if (imageHandler.getSelectedImageFile() != null)
            return true;

        // If current image path is null but form had an image before, it was removed
        if (currentContact.getImagePath() != null && imageHandler.getCurrentImagePath() == null)
            return true;

        // Check lists
        List<LabeledValue> currentPhones = collectRows(phonesPanel);
        if (!listsEqual(currentContact.getPhones(), currentPhones))
            return true;

        List<LabeledValue> currentEmails = collectRows(emailsPanel);
        if (!listsEqual(currentContact.getEmails(), currentEmails))
            return true;

        List<LabeledValue> currentAddresses = collectRows(addressesPanel);
        if (!listsEqual(currentContact.getAddresses(), currentAddresses))
            return true;

        return false;
    }

    /**
     * Helper to compare two lists of LabeledValues.
     */
    private boolean listsEqual(List<LabeledValue> list1, List<LabeledValue> list2) {
        if (list1.size() != list2.size())
            return false;
        for (int i = 0; i < list1.size(); i++) {
            LabeledValue v1 = list1.get(i);
            LabeledValue v2 = list2.get(i);
            if (!Objects.equals(v1.getLabel(), v2.getLabel()) ||
                    !Objects.equals(v1.getValue(), v2.getValue())) {
                return false;
            }
        }
        return true;
    }

}
