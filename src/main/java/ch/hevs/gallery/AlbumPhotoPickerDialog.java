package ch.hevs.gallery;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.*;
import java.util.List;

/**
 * Dialog that lets the user select existing gallery photos to add to an album.
 * AI has been used to code part of this code.
 */

public class AlbumPhotoPickerDialog extends JDialog {

    public interface Listener {
        void onAddSelected(List<Path> selected);
    }

    private final JPanel grid = new JPanel();
    private final JLabel info = new JLabel(" ");
    private final Set<Path> selected = new LinkedHashSet<>();

    /**
     * Creates a modal picker dialog.
     *
     * @param owner parent window (used for positioning and sizing)
     * @param allPhotos list of available photos
     * @param listener callback invoked when photos are confirmed
     */
    public AlbumPhotoPickerDialog(Window owner, List<Path> allPhotos, Listener listener) {
        super(owner, "Add photos to album", ModalityType.APPLICATION_MODAL);

        int ownerW = owner != null ? owner.getWidth() : 520;
        int ownerH = owner != null ? owner.getHeight() : 700;
        setPreferredSize(new Dimension(Math.max(420, ownerW - 40), Math.max(520, ownerH - 60)));
        setResizable(false);

        grid.setBackground(Color.BLACK);
        grid.setLayout(new ResponsiveGridLayout(grid, 140, 6));

        JScrollPane scroll = new JScrollPane(grid);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getViewport().setBackground(Color.BLACK);
        scroll.setBorder(null);

        JButton addBtn = new JButton("Add selected");
        JButton cancelBtn = new JButton("Cancel");

        addBtn.addActionListener(e -> {
            if (listener != null) listener.onAddSelected(new ArrayList<>(selected));
            dispose();
        });

        cancelBtn.addActionListener(e -> dispose());

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(info, BorderLayout.WEST);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.add(cancelBtn);
        right.add(addBtn);
        bottom.add(right, BorderLayout.EAST);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        root.setBackground(Color.BLACK);
        info.setForeground(Color.WHITE);

        root.add(scroll, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);

        setContentPane(root);

        loadThumbnails(allPhotos);

        pack();
        setLocationRelativeTo(owner);
    }

    private void loadThumbnails(List<Path> photos) {
        grid.removeAll();

        for (Path p : photos) {
            grid.add(createTile(p));
        }
        updateInfo();
        grid.revalidate();
        grid.repaint();
    }

    private JComponent createTile(Path path) {
        JPanel tile = new JPanel(new BorderLayout());
        tile.setPreferredSize(new Dimension(140, 110));
        tile.setBackground(Color.BLACK);
        tile.setBorder(new LineBorder(Color.BLACK, 2));

        JLabel img = new JLabel("…", SwingConstants.CENTER);
        img.setForeground(Color.WHITE);

        tile.add(img, BorderLayout.CENTER);

        // Load image async
        new SwingWorker<ImageIcon, Void>() {
            @Override protected ImageIcon doInBackground() throws Exception {
                BufferedImage bi = ImageIO.read(path.toFile());
                if (bi == null) return null;
                Image scaled = bi.getScaledInstance(140, 110, Image.SCALE_SMOOTH);
                return new ImageIcon(scaled);
            }
            @Override protected void done() {
                try {
                    ImageIcon icon = get();
                    if (icon != null) {
                        img.setText("");
                        img.setIcon(icon);
                    } else {
                        img.setText("X");
                    }
                } catch (Exception e) {
                    img.setText("X");
                }
            }
        }.execute();

        tile.setToolTipText(path.getFileName().toString());

        tile.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                toggle(path, tile);
            }
        });

        return tile;
    }

    private void toggle(Path path, JPanel tile) {
        if (selected.contains(path)) {
            selected.remove(path);
            tile.setBorder(new LineBorder(Color.BLACK, 2));
        } else {
            selected.add(path);
            tile.setBorder(new LineBorder(Color.WHITE, 2));
        }
        updateInfo();
    }

    private void updateInfo() {
        info.setText(selected.size() + " selected");
    }

    // Same layout idea as the one used for Pexels results. It can be extracted to a shared util later.
    static class ResponsiveGridLayout extends GridLayout {
        private final JPanel panel;
        private final int cellWidth;
        private final int gap;

        ResponsiveGridLayout(JPanel panel, int cellWidth, int gap) {
            super(0, 1, gap, gap);
            this.panel = panel;
            this.cellWidth = cellWidth;
            this.gap = gap;

            panel.addComponentListener(new java.awt.event.ComponentAdapter() {
                @Override public void componentResized(java.awt.event.ComponentEvent e) {
                    updateCols();
                }
            });
            updateCols();
        }

        private void updateCols() {
            int w = panel.getWidth();
            if (w <= 0) return;
            int cols = Math.max(1, (w + gap) / (cellWidth + gap));
            setColumns(cols);
            panel.revalidate();
        }
    }
}
