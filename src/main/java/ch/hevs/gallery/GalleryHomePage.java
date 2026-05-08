package ch.hevs.gallery;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Main user interface panel for the Gallery application.
 *
 * <p>This panel provides the navigation between the main views: photo grid, album list,
 * album content, single photo viewer and filters.</p>
 * AI has been used to code part of this code.
 */
public class GalleryHomePage extends JPanel {

    // --- View / config constants ---
    private static final int COLUMNS = 4;

    private static final String VIEW_GALLERY       = "GALLERY";
    private static final String VIEW_ALBUMS        = "ALBUMS";
    private static final String VIEW_ALBUM_CONTENT = "ALBUM_CONTENT";
    private static final String VIEW_PHOTO         = "PHOTO";
    private static final String VIEW_FILTERS       = "FILTERS";



    // --- Navigation / layout ---
    private CardLayout cardLayout;
    private JPanel centerPanel;

    private JButton photosTabButton;
    private JButton albumsTabButton;

    // --- Dynamic views ---
    private JComponent galleryView;
    private JComponent albumContentView;
    private PhotoPanel photoPanel;
    private PhotoPanel filtersPreviewPanel;

    private JButton saveCopyButton;      // <-- nouveau
    private String currentFilterSuffix = "";

    // --- Persistence ---
    private final GalleryRepository repository;

    // --- Albums ---
    private final AlbumStore albumStore;
    private DefaultListModel<String> albumsModel;

    // --- Current image ---
    private Path currentImagePath;
    private BufferedImage currentOriginalImage;
    private BufferedImage currentFilteredImage;

    // Album context (used when a photo is opened from an album view)
    private String currentAlbumName;      // Currently displayed album grid
    private String currentAlbumContext;   // Album the photo was opened from

    private JButton removeFromAlbumButton;

    /**
     * Creates the Gallery home page and initializes the persistence layer and UI components.
     */
    public GalleryHomePage() {
        super();

        // Initialize persistence layer
        repository = new GalleryRepository();
        albumStore = new AlbumStore(repository.getAlbumsFile());
        albumsModel = new DefaultListModel<>();
        for (Album a : albumStore.getAlbums()) {
            albumsModel.addElement(a.getName());
        }

        initUI();
    }

    // =========================================================
    //  Principal UI
    // =========================================================

    private void initUI() {
        //root UI
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(10, 10, 10, 10));

        cardLayout = new CardLayout();
        centerPanel = new JPanel(cardLayout);

        galleryView      = createGalleryView();
        albumContentView = createEmptyAlbumContentView();

        centerPanel.add(galleryView,            VIEW_GALLERY);
        centerPanel.add(createAlbumsView(),     VIEW_ALBUMS);
        centerPanel.add(albumContentView,       VIEW_ALBUM_CONTENT);
        centerPanel.add(createPhotoView(),      VIEW_PHOTO);
        centerPanel.add(createFiltersView(),    VIEW_FILTERS);

        // Bottom bar to switch between the two main sections
        JPanel bottomBar = new JPanel(new GridLayout(1, 2, 10, 0));
        bottomBar.setBorder(new EmptyBorder(8, 0, 0, 0));

        photosTabButton = createTabButton("Photos");
        albumsTabButton = createTabButton("Albums");

        photosTabButton.addActionListener(e -> showGallery());
        albumsTabButton.addActionListener(e -> showAlbums());

        bottomBar.add(photosTabButton);
        bottomBar.add(albumsTabButton);

        add(centerPanel, BorderLayout.CENTER);
        add(bottomBar, BorderLayout.SOUTH);

        showGallery();
    }

    // =========================================================
    //  Gallery view (thumbnails grid)
    // =========================================================

    private JComponent createGalleryView() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBackground(Color.BLACK);

        // --- Top bar (title + "+ Add") ---
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel title = new JLabel("Gallery");
        title.setForeground(Color.WHITE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        topBar.add(title, BorderLayout.WEST);

        JButton addButton = createPrimaryButton("+ Add");
        addButton.addActionListener(e -> openPexelsDialog());
        topBar.add(addButton, BorderLayout.EAST);

        root.add(topBar, BorderLayout.NORTH);

        // --- Thumbnails grid ---
        JPanel thumbnailsPanel = new JPanel(new GridLayout(0, COLUMNS, 2, 2));
        thumbnailsPanel.setBackground(Color.BLACK);

        List<Path> imageFiles = loadImageFiles();

        if (imageFiles.isEmpty()) {
            thumbnailsPanel.setLayout(new BorderLayout());
            JLabel label = new JLabel("No images found.", SwingConstants.CENTER);
            label.setForeground(Color.WHITE);
            thumbnailsPanel.add(label, BorderLayout.CENTER);
        } else {
            for (Path path : imageFiles) {
                try {
                    BufferedImage img = repository.readImage(path);
                    if (img == null) continue;

                    ThumbnailPanel thumbPanel = new ThumbnailPanel(img);
                    thumbPanel.setToolTipText(path.getFileName().toString());

                    thumbPanel.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseClicked(MouseEvent e) {
                            openPhoto(path);
                        }
                    });

                    thumbnailsPanel.add(thumbPanel);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }

        JScrollPane scrollPane = new JScrollPane(thumbnailsPanel);
        scrollPane.getViewport().setBackground(Color.BLACK);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        root.add(scrollPane, BorderLayout.CENTER);
        return root;
    }


    private List<Path> loadImageFiles() {
        return repository.listImages();
    }

    private void reloadGallery() {
        if (galleryView != null) {
            centerPanel.remove(galleryView);
        }
        galleryView = createGalleryView();
        centerPanel.add(galleryView, VIEW_GALLERY);

        centerPanel.revalidate();
        centerPanel.repaint();
    }

    private void openPexelsDialog() {
        String apiKey = System.getenv("PEXELS_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Missing Pexels API key.\n\nSet environment variable: PEXELS_API_KEY",
                    "Pexels configuration",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        PexelsClient client;
        try {
            client = new PexelsClient(apiKey);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Pexels error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Path galleryFolder = GalleryPaths.getImagesDir();

        Window owner = SwingUtilities.getWindowAncestor(this);
        PexelsSearchDialog dialog = new PexelsSearchDialog(owner, client, galleryFolder, saved -> {
            // Refresh gallery after save
            reloadGallery();
            showGallery();
        });

        dialog.setVisible(true);
    }


    // =========================================================
    //  Albums view (list)
    // =========================================================

    private JComponent createAlbumsView() {
        JPanel main = new JPanel(new BorderLayout());

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(new EmptyBorder(0, 0, 8, 0));

        JButton backButton = new JButton("← Photos");
        styleBackButton(backButton);
        backButton.addActionListener(e -> showGallery());

        JLabel title = new JLabel("Albums", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));

        topBar.add(backButton, BorderLayout.WEST);
        topBar.add(title, BorderLayout.CENTER);

        // Album list
        JList<String> albumsList = new JList<>(albumsModel);
        JScrollPane listScroll = new JScrollPane(albumsList);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        JButton addButton   = createPrimaryButton("New album");
        JButton deleteButton = createPrimaryButton("Delete");
        JButton openButton  = createPrimaryButton("Open");

        addButton.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(
                    this, "Album name:", "New album", JOptionPane.PLAIN_MESSAGE);
            if (name != null && !name.isBlank()) {
                name = name.trim();
                if (albumStore.getAlbumByName(name) == null) {
                    albumStore.createAlbum(name);
                    albumsModel.addElement(name);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "An album with this name already exists.",
                            "Duplicate album",
                            JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        deleteButton.addActionListener(e -> {
            String selected = albumsList.getSelectedValue();
            if (selected != null) {
                int confirm = JOptionPane.showConfirmDialog(
                        this,
                        "Delete album \"" + selected + "\" ?",
                        "Confirm delete",
                        JOptionPane.YES_NO_OPTION
                );
                if (confirm == JOptionPane.YES_OPTION) {
                    albumStore.deleteAlbum(selected);
                    albumsModel.removeElement(selected);
                }
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Please select an album to delete.",
                        "No album selected",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        });

        openButton.addActionListener(e -> {
            String selected = albumsList.getSelectedValue();
            if (selected != null) {
                showAlbumContent(selected);
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Please select an album to open.",
                        "No album selected",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        });

        buttonsPanel.add(addButton);
        buttonsPanel.add(deleteButton);
        buttonsPanel.add(openButton);

        main.add(topBar,   BorderLayout.NORTH);
        main.add(listScroll, BorderLayout.CENTER);
        main.add(buttonsPanel, BorderLayout.SOUTH);

        return main;
    }

    // =========================================================
    //  Album content view (grid)
    // =========================================================

    private JComponent createEmptyAlbumContentView() {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel label = new JLabel("No album selected", SwingConstants.CENTER);
        panel.add(label, BorderLayout.CENTER);
        return panel;
    }

    private void showAlbumContent(String albumName) {
        currentAlbumName = albumName;

        if (albumContentView != null) {
            centerPanel.remove(albumContentView);
        }
        albumContentView = createAlbumContentView(albumName);
        centerPanel.add(albumContentView, VIEW_ALBUM_CONTENT);

        cardLayout.show(centerPanel, VIEW_ALBUM_CONTENT);
        highlightTab(photosTabButton, false);
        highlightTab(albumsTabButton, true);

        centerPanel.revalidate();
        centerPanel.repaint();
    }

    private JComponent createAlbumContentView(String albumName) {
        JPanel main = new JPanel(new BorderLayout());

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(new EmptyBorder(0, 0, 8, 0));

        JButton backButton = new JButton("← Albums");
        styleBackButton(backButton);
        backButton.addActionListener(e -> showAlbums());

        JLabel title = new JLabel(albumName, SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));

        topBar.add(backButton, BorderLayout.WEST);
        topBar.add(title, BorderLayout.CENTER);

        // Album photos grid
        JPanel gridPanel = new JPanel(new GridLayout(0, COLUMNS, 2, 2));
        gridPanel.setBackground(Color.BLACK);

        Album album = albumStore.getAlbumByName(albumName);
        if (album != null) {
            Path folder = GalleryPaths.getImagesDir();

            for (String fileName : album.getPhotos()) {
                Path imgPath = folder.resolve(fileName);
                if (!Files.exists(imgPath)) continue;

                try {
                    BufferedImage img = repository.readImage(imgPath);
                    if (img == null) continue;

                    ThumbnailPanel thumb = new ThumbnailPanel(img);
                    thumb.setToolTipText(fileName);

                    thumb.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseClicked(MouseEvent e) {
                            openPhotoFromAlbum(imgPath, albumName);
                        }
                    });

                    gridPanel.add(thumb);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }

        JScrollPane scroll = new JScrollPane(gridPanel);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getViewport().setBackground(Color.BLACK);

        // Add photos button
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        JButton addPhotosButton = createPrimaryButton("Add photos");
        addPhotosButton.addActionListener(e -> addPhotosToCurrentAlbum());
        bottom.add(addPhotosButton);

        main.add(topBar, BorderLayout.NORTH);
        main.add(scroll, BorderLayout.CENTER);
        main.add(bottom, BorderLayout.SOUTH);

        return main;
    }

    private void reloadCurrentAlbumContent() {
        if (currentAlbumName == null) return;
        showAlbumContent(currentAlbumName);
    }

    private void addPhotosToCurrentAlbum() {
        if (currentAlbumName == null) return;

        Album album = albumStore.getAlbumByName(currentAlbumName);
        if (album == null) return;

        // all gallery images
        List<Path> allImages = loadImageFiles();

        // Propose only images that are not already in the album
        List<Path> candidates = new ArrayList<>();
        for (Path p : allImages) {
            String fileName = p.getFileName().toString();
            if (!album.getPhotos().contains(fileName)) {
                candidates.add(p);
            }
        }

        if (candidates.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No more photos available to add.",
                    "No photos",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Window owner = SwingUtilities.getWindowAncestor(this);

        AlbumPhotoPickerDialog dlg = new AlbumPhotoPickerDialog(owner, candidates, selected -> {
            // selected = path list chosen in the picker
            for (Path p : selected) {
                String fileName = p.getFileName().toString();
                albumStore.addPhotoToAlbum(currentAlbumName, fileName);
            }
            reloadCurrentAlbumContent();
        });

        dlg.setVisible(true);
    }


    // =========================================================
    //  Photo view (full screen)
    // =========================================================

    private JComponent createPhotoView() {
        JPanel main = new JPanel(new BorderLayout());

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(new EmptyBorder(0, 0, 8, 0));

        JButton backButton = new JButton("← Gallery");
        styleBackButton(backButton);
        backButton.addActionListener(e -> {
            if (currentAlbumContext != null) {
                showAlbumContent(currentAlbumContext);
            } else {
                showGallery();
            }
        });

        JLabel title = new JLabel("", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));

        JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        rightButtons.setOpaque(false);

        JButton filtersButton = new JButton("Filters");
        filtersButton.setFocusPainted(false);
        filtersButton.setBorder(new EmptyBorder(4, 8, 4, 8));
        filtersButton.setForeground(new Color(0, 122, 255));
        filtersButton.setContentAreaFilled(false);
        filtersButton.addActionListener(e -> showFilters());

        removeFromAlbumButton = new JButton("Remove from album");
        removeFromAlbumButton.setFocusPainted(false);
        removeFromAlbumButton.setBorder(new EmptyBorder(4, 8, 4, 8));
        removeFromAlbumButton.setForeground(new Color(0, 122, 255));
        removeFromAlbumButton.setContentAreaFilled(false);
        removeFromAlbumButton.addActionListener(e -> removeCurrentPhotoFromAlbum());

        rightButtons.add(filtersButton);
        rightButtons.add(removeFromAlbumButton);

        topBar.add(backButton, BorderLayout.WEST);
        topBar.add(title, BorderLayout.CENTER);
        topBar.add(rightButtons, BorderLayout.EAST);

        photoPanel = new PhotoPanel();
        photoPanel.setBackground(Color.BLACK);

        main.add(topBar, BorderLayout.NORTH);
        main.add(photoPanel, BorderLayout.CENTER);

        return main;
    }

    private void openPhoto(Path imagePath) {
        currentAlbumContext = null; // Opened from the global gallery
        openPhotoInternal(imagePath);
    }

    private void openPhotoFromAlbum(Path imagePath, String albumName) {
        currentAlbumContext = albumName;
        openPhotoInternal(imagePath);
    }

    private void openPhotoInternal(Path imagePath) {
        try {
            BufferedImage img = repository.readImage(imagePath);
            if (img == null) return;

            currentOriginalImage = img;
            currentFilteredImage = null;
            currentImagePath = imagePath;

            photoPanel.setImage(img);
            updateRemoveFromAlbumButtonVisibility();
            showPhoto();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateRemoveFromAlbumButtonVisibility() {
        if (removeFromAlbumButton != null) {
            removeFromAlbumButton.setVisible(currentAlbumContext != null);
        }
    }

    private void removeCurrentPhotoFromAlbum() {
        if (currentAlbumContext == null || currentImagePath == null) {
            return;
        }
        String fileName = currentImagePath.getFileName().toString();
        albumStore.removePhotoFromAlbum(currentAlbumContext, fileName);
        reloadCurrentAlbumContent();
        showAlbumContent(currentAlbumContext);
    }

    // =========================================================
    //  Filters vue
    // =========================================================

    private JComponent createFiltersView() {
        JPanel main = new JPanel(new BorderLayout());

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(new EmptyBorder(0, 0, 8, 0));

        JButton backButton = new JButton("← Photo");
        styleBackButton(backButton);
        backButton.addActionListener(e -> showPhoto());

        JLabel title = new JLabel("Filters", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));

        topBar.add(backButton, BorderLayout.WEST);
        topBar.add(title, BorderLayout.CENTER);

        filtersPreviewPanel = new PhotoPanel();
        filtersPreviewPanel.setBackground(Color.BLACK);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton normalButton = createPrimaryButton("Normal");
        JButton sepiaButton  = createPrimaryButton("Sepia");
        JButton bwButton     = createPrimaryButton("B & W");

        normalButton.addActionListener(e -> resetFilter());
        sepiaButton.addActionListener(e -> applySepiaFilter());
        bwButton.addActionListener(e -> applyBlackAndWhiteFilter());

        saveCopyButton = createPrimaryButton("Save copy");
        saveCopyButton.setEnabled(false);
        saveCopyButton.addActionListener(e -> saveFilteredCopyToDisk());

        buttonsPanel.add(normalButton);
        buttonsPanel.add(sepiaButton);
        buttonsPanel.add(bwButton);
        buttonsPanel.add(saveCopyButton);

        main.add(topBar, BorderLayout.NORTH);
        main.add(filtersPreviewPanel, BorderLayout.CENTER);
        main.add(buttonsPanel, BorderLayout.SOUTH);

        return main;
    }

    private void showFilters() {
        if (currentOriginalImage == null) {
            return;
        }
        BufferedImage imgToShow = (currentFilteredImage != null) ? currentFilteredImage : currentOriginalImage;
        filtersPreviewPanel.setImage(imgToShow);
        cardLayout.show(centerPanel, VIEW_FILTERS);
    }

    private void applyBlackAndWhiteFilter() {
        if (currentOriginalImage == null) return;

        BufferedImage filtered = ImageFilters.toBlackAndWhite(currentOriginalImage);
        currentFilteredImage = filtered;
        currentFilterSuffix = "_bw";   // suffix for the name of hte copy
        photoPanel.setImage(filtered);
        filtersPreviewPanel.setImage(filtered);


        updateSaveCopyButtonState();
    }

    private void applySepiaFilter() {
        if (currentOriginalImage == null) return;

        BufferedImage filtered = ImageFilters.toSepia(currentOriginalImage);
        currentFilteredImage = filtered;
        currentFilterSuffix = "_sepia";  // suffix for the name of the copy
        photoPanel.setImage(filtered);
        filtersPreviewPanel.setImage(filtered);


        updateSaveCopyButtonState();
    }

    private void resetFilter() {
        if (currentOriginalImage == null) return;
        currentFilteredImage = null;
        currentFilterSuffix = "";
        photoPanel.setImage(currentOriginalImage);
        filtersPreviewPanel.setImage(currentOriginalImage);
        updateSaveCopyButtonState();              // <-- nouveau
    }

    private void updateSaveCopyButtonState() {
        if (saveCopyButton != null) {
            // Enable the button only when a filter is applied.
            saveCopyButton.setEnabled(currentFilteredImage != null);
        }
    }

    private void saveFilteredCopyToDisk() {
        if (currentImagePath == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "No image is currently open.",
                    "Cannot save copy",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        BufferedImage toSave = (currentFilteredImage != null)
                ? currentFilteredImage
                : currentOriginalImage;

        if (toSave == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "No image data to save.",
                    "Cannot save copy",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        try {
            String fileName = currentImagePath.getFileName().toString();
            String suffix = (currentFilterSuffix != null && !currentFilterSuffix.isBlank())
                    ? currentFilterSuffix
                    : "_copy";

            Path target = repository.saveCopyAsPng(toSave, fileName, suffix);

            JOptionPane.showMessageDialog(
                    this,
                    "Copy saved as " + target.getFileName(),
                    "Copy saved",
                    JOptionPane.INFORMATION_MESSAGE
            );

            reloadGallery();
            if (currentAlbumContext != null) {
                reloadCurrentAlbumContent();
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Error while saving copy: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }




    // =========================================================
    //  Navigation (CardLayout)
    // =========================================================

    private void showGallery() {
        cardLayout.show(centerPanel, VIEW_GALLERY);
        highlightTab(photosTabButton, true);
        highlightTab(albumsTabButton, false);
    }

    private void showAlbums() {
        cardLayout.show(centerPanel, VIEW_ALBUMS);
        highlightTab(photosTabButton, false);
        highlightTab(albumsTabButton, true);
    }

    private void showPhoto() {
        cardLayout.show(centerPanel, VIEW_PHOTO);
        highlightTab(photosTabButton, true);
        highlightTab(albumsTabButton, false);
        updateRemoveFromAlbumButtonVisibility();
    }

    // =========================================================
    //  Buttons style UI
    // =========================================================

    private JButton createTabButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        button.setBackground(new Color(245, 245, 245));
        button.setBorder(new LineBorder(new Color(210, 210, 210), 1, true));
        button.setFont(button.getFont().deriveFont(Font.PLAIN, 13f));
        return button;
    }

    private void highlightTab(JButton button, boolean selected) {
        if (selected) {
            button.setBackground(Color.WHITE);
            button.setBorder(new LineBorder(new Color(0, 122, 255), 2, true));
        } else {
            button.setBackground(new Color(245, 245, 245));
            button.setBorder(new LineBorder(new Color(210, 210, 210), 1, true));
        }
    }

    private JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setBorder(new LineBorder(new Color(0, 122, 255), 1, true));
        button.setBackground(new Color(0, 122, 255));
        button.setForeground(Color.WHITE);
        button.setOpaque(true);
        button.setFont(button.getFont().deriveFont(Font.PLAIN, 13f));
        button.setPreferredSize(new Dimension(110, 32));
        return button;
    }

    private void styleBackButton(JButton button) {
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setBorder(new EmptyBorder(4, 4, 4, 4));
        button.setForeground(new Color(0, 122, 255));
        button.setFont(button.getFont().deriveFont(Font.PLAIN, 13f));
    }
}
