import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class MapSelectionScreen extends JPanel {

    private App app;
    private List<MapLevel> maps;
    private JPanel mapsContainer;
    private JLabel statusLabel;

    public MapSelectionScreen(App app) {
        this.app = app;
        setLayout(new BorderLayout());

        BackgroundPanel mainPanel = new BackgroundPanel();
        mainPanel.setLayout(new BorderLayout());
        add(mainPanel, BorderLayout.CENTER);

        initMapData();

        // Use a wrapper that vertically AND horizontally centers the map buttons
        mainPanel.add(createCenteredMapsWrapper(), BorderLayout.CENTER);
        mainPanel.add(createDebugPanel(), BorderLayout.SOUTH);
    }

    private void initMapData() {
        maps = new ArrayList<>();
        maps.add(new MapLevel("CLASSIC",   new Color(50, 80, 220),  true,  1));
        maps.add(new MapLevel("CANDYLAND", new Color(220, 80, 140), false, 2));
        maps.add(new MapLevel("JUNGLE",    new Color(40, 150, 60),  false, 3));
        maps.add(new MapLevel("ASYLUM",    new Color(80, 80, 90),   false, 4));
    }

    /**
     * Creates a wrapper panel that perfectly centers the map buttons
     * both vertically and horizontally using GridBagLayout.
     */
    private JPanel createCenteredMapsWrapper() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);

        mapsContainer = new JPanel();
        mapsContainer.setOpaque(false);
        mapsContainer.setLayout(new BoxLayout(mapsContainer, BoxLayout.Y_AXIS));

        refreshMapGrid();

        // GridBagLayout with no constraints = centers the component in both axes
        wrapper.add(mapsContainer, new GridBagConstraints());
        return wrapper;
    }

    private void refreshMapGrid() {
        mapsContainer.removeAll();
        for (int i = 0; i < maps.size(); i++) {
            MapPixelButton btn = new MapPixelButton(maps.get(i));
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            mapsContainer.add(btn);
            if (i < maps.size() - 1) {
                mapsContainer.add(Box.createRigidArea(new Dimension(0, 20)));
            }
        }
        mapsContainer.revalidate();
        mapsContainer.repaint();
    }

    private JPanel createDebugPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(0, 0, 0, 180));
        JButton winButton = new JButton("[DEBUG] Unlock Next Map");
        winButton.setFocusable(false);
        winButton.addActionListener(e -> unlockNextMap());
        statusLabel = new JLabel("Select a map to start");
        statusLabel.setForeground(Color.WHITE);
        if (FontLoader.pixelFont != null)
            statusLabel.setFont(FontLoader.pixelFont.deriveFont(10f));
        panel.add(winButton);
        panel.add(statusLabel);
        return panel;
    }

    private void unlockNextMap() {
        for (int i = 0; i < maps.size() - 1; i++) {
            if (maps.get(i).isUnlocked && !maps.get(i + 1).isUnlocked) {
                maps.get(i + 1).unlock();
                statusLabel.setText("Unlocked: " + maps.get(i + 1).name + "!");
                refreshMapGrid();
                return;
            }
        }
        statusLabel.setText("All maps already unlocked!");
        refreshMapGrid();
    }

    private void onMapSelected(MapLevel map) {
        if (!map.isUnlocked) {
            statusLabel.setText("Locked! Complete previous map first.");
            return;
        }
        statusLabel.setText("Starting: " + map.name + "...");
        app.startGame(map.mapNumber);
    }

    public void unlockMapAfter(int completedMapNumber) {
        for (int i = 0; i < maps.size(); i++) {
            if (maps.get(i).mapNumber == completedMapNumber && i < maps.size() - 1) {
                maps.get(i + 1).unlock();
                System.out.println("Unlocked: " + maps.get(i + 1).name);
                refreshMapGrid();
                break;
            }
        }
    }

    class BackgroundPanel extends JPanel {
        private Image backgroundImage;
        public BackgroundPanel() {
            try {
                backgroundImage = new ImageIcon(getClass().getResource("./images/background.png")).getImage();
            } catch (Exception e) {
                System.out.println("Could not load background image.");
            }
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null && backgroundImage.getWidth(null) > -1) {
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            } else {
                g.setColor(Color.DARK_GRAY);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Color.WHITE);
                g.drawString("Background image not found.", 20, 20);
            }
        }
    }

    class MapLevel {
        String name;
        Color themeColor;
        boolean isUnlocked;
        int mapNumber;
        public MapLevel(String name, Color themeColor, boolean isUnlocked, int mapNumber) {
            this.name = name;
            this.themeColor = themeColor;
            this.isUnlocked = isUnlocked;
            this.mapNumber = mapNumber;
        }
        public void unlock() { this.isUnlocked = true; }
    }

    class MapPixelButton extends JComponent {
        private MapLevel map;
        private boolean isHovered = false;
        private boolean isPressed = false;

        public MapPixelButton(MapLevel map) {
            this.map = map;
            setPreferredSize(new Dimension(500, 70));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e)  { onMapSelected(map); }
                @Override public void mouseEntered(MouseEvent e)  { isHovered = true;  repaint(); }
                @Override public void mouseExited(MouseEvent e)   { isHovered = false; repaint(); }
                @Override public void mousePressed(MouseEvent e)  { isPressed = true;  repaint(); }
                @Override public void mouseReleased(MouseEvent e) { isPressed = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

            int w = getWidth();
            int h = getHeight();
            int shadow = isPressed ? 0 : 5;
            int ox = isPressed ? 4 : 0;
            int oy = isPressed ? 4 : 0;

            Color base = map.isUnlocked ? map.themeColor : map.themeColor.darker().darker();
            Color body = (isHovered && map.isUnlocked && !isPressed) ? base.brighter() : base;

            // 1. Hard pixel drop shadow
            g2d.setColor(new Color(0, 0, 0, 150));
            g2d.fillRect(shadow, shadow, w - shadow, h - shadow);

            // 2. Main body
            g2d.setColor(body);
            g2d.fillRect(ox, oy, w - shadow, h - shadow);

            // 3. Top + left highlight strip
            g2d.setColor(body.brighter().brighter());
            g2d.fillRect(ox, oy, w - shadow, 5);
            g2d.fillRect(ox, oy, 5, h - shadow);

            // 4. Bottom + right shadow strip
            g2d.setColor(body.darker().darker());
            g2d.fillRect(ox, oy + h - shadow - 5, w - shadow, 5);
            g2d.fillRect(ox + w - shadow - 5, oy, 5, h - shadow);

            // 5. Hard black pixel border
            g2d.setColor(Color.BLACK);
            g2d.setStroke(new BasicStroke(3f));
            g2d.drawRect(ox, oy, w - shadow - 1, h - shadow - 1);

            // 6. Pixel font text
            Font pixelFont = FontLoader.pixelFont != null
                ? FontLoader.pixelFont.deriveFont(Font.PLAIN, 16f)
                : new Font("Monospaced", Font.BOLD, 16);
            g2d.setFont(pixelFont);
            FontMetrics fm = g2d.getFontMetrics();
            String text = map.name;
            int textX = ox + (w - shadow - fm.stringWidth(text)) / 2;
            int textY = oy + (h - shadow - fm.getHeight()) / 2 + fm.getAscent();

            // Text shadow
            g2d.setColor(new Color(0, 0, 0, 120));
            g2d.drawString(text, textX + 2, textY + 2);

            // Main text
            g2d.setColor(map.isUnlocked ? Color.WHITE : new Color(255, 255, 255, 70));
            g2d.drawString(text, textX, textY);

            // 7. Lock icon if locked
            if (!map.isUnlocked) {
                drawPixelLock(g2d, ox + (w - shadow) / 2, oy + (h - shadow) / 2);
            }
        }

        private void drawPixelLock(Graphics2D g2d, int cx, int cy) {
            int lw = 20, lh = 16;
            int lx = cx - lw / 2;
            int ly = cy - lh / 2 + 4;

            g2d.setColor(new Color(200, 200, 200));
            g2d.setStroke(new BasicStroke(3f));
            g2d.drawLine(lx + 4, ly - 8, lx + 4, ly);
            g2d.drawLine(lx + 4, ly - 8, lx + lw - 4, ly - 8);
            g2d.drawLine(lx + lw - 4, ly - 8, lx + lw - 4, ly);

            g2d.setColor(new Color(255, 200, 0));
            g2d.fillRect(lx, ly, lw, lh);
            g2d.setColor(Color.BLACK);
            g2d.setStroke(new BasicStroke(2f));
            g2d.drawRect(lx, ly, lw, lh);

            g2d.setColor(Color.BLACK);
            g2d.fillRect(cx - 2, ly + 4, 4, 4);
            g2d.drawLine(cx, ly + 8, cx, ly + lh - 2);
        }
    }
}