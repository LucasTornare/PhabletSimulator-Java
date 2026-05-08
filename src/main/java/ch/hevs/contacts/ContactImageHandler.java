package ch.hevs.contacts;

import ch.hevs.gallery.GalleryPaths;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles contact profile image operations including selection, display, and
 * circular cropping.
 * This class encapsulates all image-related functionality for the Contacts
 * application.
 */
public class ContactImageHandler {
    private JLabel imageLabel;
    private File selectedImageFile;
    private String currentImagePath;
    private JPanel parentPanel; // For dialog positioning

    /**
     * Creates a new ContactImageHandler.
     *
     * @param parentPanel The parent panel for dialog positioning.
     */
    public ContactImageHandler(JPanel parentPanel) {
        this.parentPanel = parentPanel;
    }

    /**
     * Creates the image section panel with image display and action buttons.
     *
     * @return The image section panel.
     */
    public JPanel createImagePanel() {
        JPanel imagePanel = new JPanel(new BorderLayout(10, 10));
        imagePanel.setBorder(new EmptyBorder(10, 10, 20, 10));
        imagePanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Center panel to hold the image and button
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));

        // Create the image label with default placeholder
        imageLabel = new JLabel();
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Use a single Dimension object for all size properties
        Dimension imageSize = new Dimension(ContactsConstants.CONTACT_IMAGE_SIZE,
                ContactsConstants.CONTACT_IMAGE_SIZE);
        imageLabel.setPreferredSize(imageSize);
        imageLabel.setMinimumSize(imageSize);
        imageLabel.setMaximumSize(imageSize);
        setDefaultImage();

        // Wrap the label in a panel for centering
        JPanel imageLabelWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        imageLabelWrapper.add(imageLabel);
        centerPanel.add(imageLabelWrapper);

        // Add spacing
        centerPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        JPanel buttonWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));

        // Button to select from gallery
        JButton btnGallery = new JButton("From Gallery");
        btnGallery.addActionListener(e -> selectFromGallery());
        buttonWrapper.add(btnGallery);

        // Button to remove image
        JButton btnRemoveImage = new JButton("Remove");
        btnRemoveImage.addActionListener(e -> removeImage());
        buttonWrapper.add(btnRemoveImage);

        centerPanel.add(buttonWrapper);

        imagePanel.add(centerPanel, BorderLayout.CENTER);
        return imagePanel;
    }

    /**
     * Sets the default placeholder image for a contact.
     */
    public void setDefaultImage() {
        BufferedImage placeholder = ContactsStorage.getDefaultProfileImage();
        if (placeholder != null) {
            BufferedImage circular = createCircularImage(placeholder, ContactsConstants.CONTACT_IMAGE_SIZE);
            imageLabel.setIcon(new ImageIcon(circular));
        } else {
            imageLabel.setIcon(null);
            imageLabel.setText("No Image");
        }
    }

    /**
     * Opens the gallery photo picker to select a contact image.
     */
    public void selectFromGallery() {
        Path galleryDir = GalleryPaths.getImagesDir();

        if (!java.nio.file.Files.exists(galleryDir)) {
            JOptionPane.showMessageDialog(parentPanel,
                    "No gallery images found at: " + galleryDir.toAbsolutePath(),
                    "Gallery Empty", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        List<Path> images = new ArrayList<>();
        try (java.util.stream.Stream<Path> stream = java.nio.file.Files.list(galleryDir)) {
            stream.filter(p -> !java.nio.file.Files.isDirectory(p))
                    .filter(p -> {
                        String name = p.getFileName().toString().toLowerCase();
                        return name.endsWith(".jpg") || name.endsWith(".jpeg") ||
                                name.endsWith(".png") || name.endsWith(".gif");
                    })
                    .forEach(images::add);
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        if (images.isEmpty()) {
            JOptionPane.showMessageDialog(parentPanel,
                    "No images found in gallery.",
                    "Gallery Empty", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Window owner = SwingUtilities.getWindowAncestor(parentPanel);
        ch.hevs.gallery.AlbumPhotoPickerDialog dialog = new ch.hevs.gallery.AlbumPhotoPickerDialog(owner, images,
                selected -> {
                    if (!selected.isEmpty()) {
                        Path first = selected.get(0);
                        selectedImageFile = first.toFile();
                        try {
                            BufferedImage originalImage = ImageIO.read(selectedImageFile);
                            if (originalImage != null) {
                                displayImage(originalImage);
                            }
                        } catch (IOException ex) {
                            JOptionPane.showMessageDialog(parentPanel,
                                    "Error loading gallery image: " + ex.getMessage(),
                                    "Error", JOptionPane.ERROR_MESSAGE);
                            selectedImageFile = null;
                        }
                    }
                });
        dialog.setVisible(true);
    }

    /**
     * Removes the current contact image and resets to default.
     */
    public void removeImage() {
        selectedImageFile = null;
        currentImagePath = null;
        setDefaultImage();
    }

    /**
     * Displays a contact image from a file path.
     *
     * @param imagePath The path to the image file (relative to gallery directory).
     */
    public void displayImage(String imagePath) {
        if (imagePath == null || imagePath.isEmpty()) {
            setDefaultImage();
            return;
        }

        currentImagePath = imagePath;
        BufferedImage loadedImage = ContactsStorage.loadContactImage(imagePath);
        if (loadedImage != null) {
            displayImage(loadedImage);
        } else {
            setDefaultImage();
        }
    }

    /**
     * Displays a contact image as a circular crop, scaled to fit.
     *
     * @param originalImage The original image to process and display.
     */
    private void displayImage(BufferedImage originalImage) {
        BufferedImage circular = createCircularImage(originalImage, ContactsConstants.CONTACT_IMAGE_SIZE);
        imageLabel.setIcon(new ImageIcon(circular));
    }

    /**
     * Creates a circular cropped and scaled image.
     *
     * @param source The source image.
     * @param size   The target diameter.
     * @return A circular {@link BufferedImage}.
     */
    private BufferedImage createCircularImage(BufferedImage source, int size) {
        // First, create a square crop centered on the original
        int srcSize = Math.min(source.getWidth(), source.getHeight());
        int srcX = (source.getWidth() - srcSize) / 2;
        int srcY = (source.getHeight() - srcSize) / 2;
        BufferedImage cropped = source.getSubimage(srcX, srcY, srcSize, srcSize);

        // Scale to desired size
        Image scaled = cropped.getScaledInstance(size, size, Image.SCALE_SMOOTH);
        BufferedImage scaledBuffered = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = scaledBuffered.createGraphics();
        g2d.drawImage(scaled, 0, 0, null);
        g2d.dispose();

        // Create circular mask
        BufferedImage circular = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        g2d = circular.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw circular clip
        g2d.setClip(new java.awt.geom.Ellipse2D.Float(0, 0, size, size));
        g2d.drawImage(scaledBuffered, 0, 0, null);

        // Draw border
        g2d.setClip(null);
        g2d.setColor(new Color(180, 180, 180));
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawOval(1, 1, size - 2, size - 2);

        g2d.dispose();
        return circular;
    }

    /**
     * Gets the selected image file.
     *
     * @return The selected image file, or {@code null} if none selected.
     */
    public File getSelectedImageFile() {
        return selectedImageFile;
    }

    /**
     * Gets the current image path.
     *
     * @return The current image path.
     */
    public String getCurrentImagePath() {
        return currentImagePath;
    }

    /**
     * Sets the current image path (for editing existing contacts).
     *
     * @param imagePath The image path to set.
     */
    public void setCurrentImagePath(String imagePath) {
        this.currentImagePath = imagePath;
    }

    /**
     * Resets the selected image file (used after saving).
     */
    public void resetSelectedFile() {
        this.selectedImageFile = null;
    }
}
