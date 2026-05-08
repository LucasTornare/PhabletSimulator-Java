package ch.hevs.gallery;

import ch.hevs.gallery.PexelsClient.PexelsPhoto;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

/**
 * Dialog that searches photos using the Pexels API and saves selected results into the local gallery.
 * AI has been used to code part of this code.
 */
public class PexelsSearchDialog extends JDialog {

    public interface SaveListener {
        /**
         * Called after a remote photo has been downloaded and saved into the gallery folder.
         *
         * @param savedFile path to the saved file
         */
        void onPhotoSaved(Path savedFile);
    }

    private final PexelsClient client;
    private final Path galleryFolder;
    private final SaveListener saveListener;

    private final JTextField queryField = new JTextField();
    private final JButton searchButton = new JButton("Search");
    private final JLabel statusLabel = new JLabel(" ");
    private final JPanel resultsPanel = new JPanel(new GridLayout(0, 5, 6, 6));
    private final JScrollPane scrollPane = new JScrollPane(resultsPanel);

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    /**
     * Creates a modal dialog for searching and importing photos from Pexels.
     *
     * @param owner parent window (used for positioning and sizing)
     * @param client Pexels API client
     * @param galleryFolder destination folder where images are stored
     * @param saveListener callback invoked after an image has been saved
     */
    public PexelsSearchDialog(Window owner, PexelsClient client, Path galleryFolder, SaveListener saveListener) {
        super(owner, "Add from Pexels", ModalityType.APPLICATION_MODAL);
        this.client = client;
        this.galleryFolder = galleryFolder;
        this.saveListener = saveListener;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        int ownerW = owner != null ? owner.getWidth() : 520;
        int ownerH = owner != null ? owner.getHeight() : 700;

        int w = Math.max(420, ownerW - 40);
        int h = Math.max(520, Math.min(720, ownerH - 60));

        setPreferredSize(new Dimension(w, h));
        pack();
        setLocationRelativeTo(owner);
        setResizable(false);


        buildUi();
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(10, 10, 10, 10));
        setContentPane(root);

        JPanel top = new JPanel(new BorderLayout(8, 8));
        JLabel hint = new JLabel("Keyword:");
        top.add(hint, BorderLayout.WEST);
        top.add(queryField, BorderLayout.CENTER);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.add(searchButton);
        top.add(right, BorderLayout.EAST);

        root.add(top, BorderLayout.NORTH);

        resultsPanel.setBackground(Color.DARK_GRAY);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        root.add(scrollPane, BorderLayout.CENTER);

        statusLabel.setForeground(new Color(220, 220, 220));
        root.add(statusLabel, BorderLayout.SOUTH);

        searchButton.addActionListener(e -> doSearch());
        queryField.addActionListener(e -> doSearch());
    }

    private void doSearch() {
        String q = queryField.getText().trim();
        if (q.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a keyword.", "Missing keyword", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setBusy(true, "Searching…");
        resultsPanel.removeAll();
        resultsPanel.revalidate();
        resultsPanel.repaint();

        SwingWorker<List<PexelsPhoto>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<PexelsPhoto> doInBackground() throws Exception {
                return client.searchPhotos(q, 10);
            }

            @Override
            protected void done() {
                try {
                    List<PexelsPhoto> results = get();
                    if (results.isEmpty()) {
                        setBusy(false, "No results.");
                        return;
                    }

                    for (PexelsPhoto p : results) {
                        resultsPanel.add(createResultTile(p));
                    }
                    resultsPanel.revalidate();
                    resultsPanel.repaint();

                    setBusy(false, "Click an image to save it to the gallery.");
                } catch (Exception ex) {
                    setBusy(false, "Error.");
                    JOptionPane.showMessageDialog(PexelsSearchDialog.this,
                            "Search failed:\n" + ex.getMessage(),
                            "Pexels error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private JComponent createResultTile(PexelsPhoto photo) {
        JPanel tile = new JPanel(new BorderLayout());
        tile.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        tile.setBackground(Color.BLACK);

        JLabel imgLabel = new JLabel("Loading…", SwingConstants.CENTER);
        imgLabel.setForeground(Color.WHITE);
        imgLabel.setPreferredSize(new Dimension(160, 110));
        tile.add(imgLabel, BorderLayout.CENTER);

        JLabel caption = new JLabel("<html><span style='color:white;font-size:10px'>"
                + escape(photo.photographer()) + "</span></html>");
        caption.setBorder(new EmptyBorder(4, 6, 4, 6));
        tile.add(caption, BorderLayout.SOUTH);

        // Load thumbnail async
        SwingWorker<BufferedImage, Void> thumbWorker = new SwingWorker<>() {
            @Override
            protected BufferedImage doInBackground() throws Exception {
                return downloadImage(photo.tinyUrl());
            }

            @Override
            protected void done() {
                try {
                    BufferedImage img = get();
                    if (img != null) {
                        Image scaled = img.getScaledInstance(160, 110, Image.SCALE_SMOOTH);
                        imgLabel.setText("");
                        imgLabel.setIcon(new ImageIcon(scaled));
                    } else {
                        imgLabel.setText("No preview");
                    }
                } catch (Exception e) {
                    imgLabel.setText("Preview error");
                }
            }
        };
        thumbWorker.execute();

        tile.setToolTipText(photo.alt() == null || photo.alt().isBlank() ? ("Pexels #" + photo.id()) : photo.alt());

        tile.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                savePhotoToGallery(photo);
            }
        });

        return tile;
    }

    private void savePhotoToGallery(PexelsPhoto photo) {
        setBusy(true, "Downloading…");

        SwingWorker<Path, Void> saver = new SwingWorker<>() {
            @Override
            protected Path doInBackground() throws Exception {
                Files.createDirectories(galleryFolder);

                // Download the "large" version (good enough quality for the gallery).
                byte[] bytes = downloadBytes(photo.largeUrl());

                // Stable file name to avoid duplicates: pexels_<id>.jpg
                Path out = galleryFolder.resolve("pexels_" + photo.id() + ".jpg");
                Files.write(out, bytes);

                return out;
            }

            @Override
            protected void done() {
                try {
                    Path saved = get();
                    setBusy(false, "Saved: " + saved.getFileName());

                    if (saveListener != null) saveListener.onPhotoSaved(saved);

                    JOptionPane.showMessageDialog(PexelsSearchDialog.this,
                            "Image saved to gallery:\n" + saved.getFileName(),
                            "Saved", JOptionPane.INFORMATION_MESSAGE);

                } catch (Exception ex) {
                    setBusy(false, "Error.");
                    JOptionPane.showMessageDialog(PexelsSearchDialog.this,
                            "Download/save failed:\n" + ex.getMessage(),
                            "Save error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        saver.execute();
    }

    private BufferedImage downloadImage(String url) throws Exception {
        if (url == null || url.isBlank()) return null;

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();

        HttpResponse<InputStream> resp = http.send(req, HttpResponse.BodyHandlers.ofInputStream());
        if (resp.statusCode() < 200 || resp.statusCode() >= 300) return null;

        try (InputStream in = resp.body()) {
            return ImageIO.read(in);
        }
    }

    private byte[] downloadBytes(String url) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(30))
                .GET()
                .build();

        HttpResponse<byte[]> resp = http.send(req, HttpResponse.BodyHandlers.ofByteArray());
        if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
            throw new IllegalStateException("HTTP " + resp.statusCode() + " while downloading image.");
        }
        return resp.body();
    }

    private void setBusy(boolean busy, String status) {
        searchButton.setEnabled(!busy);
        queryField.setEnabled(!busy);
        statusLabel.setText(status == null ? " " : status);
        setCursor(busy ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
