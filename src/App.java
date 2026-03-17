import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;

public class App {
    CardLayout cardLayout = new CardLayout();
    JPanel mainPanel = new JPanel(cardLayout);
    PacMan pacmanGame;
    StartScreen startScreen;
    MapSelectionScreen mapSelectionScreen;
    PacManCandyland pacmanCandylandGame;
    PacManJungle pacmanJungleGame;
    PacManAsylum pacmanAsylumGame;
    static String mapName;
    static Image backButtonImage;
    static boolean isBackButtonHovered = false;

    class MouseHandler extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            if (backButtonImage != null) {
                int x = 20;
                int y = 20;
                int w = backButtonImage.getWidth(null);
                int h = backButtonImage.getHeight(null);
                Rectangle backButtonRect = new Rectangle(x, y, w, h);

                if (backButtonRect.contains(e.getPoint())) {
                    // Tell the active game to show the thematic exit prompt
                    if (pacmanGame != null) {
                        pacmanGame.showExitPrompt = true;
                    } else if (pacmanCandylandGame != null) {
                        pacmanCandylandGame.showExitPrompt = true;
                    } else if (pacmanJungleGame != null) {
                        pacmanJungleGame.showExitPrompt = true;
                    } else if (pacmanAsylumGame != null) {
                        pacmanAsylumGame.showExitPrompt = true;
                    }
                }
            }
        }

        @Override
        public void mouseMoved(MouseEvent e) {
            if (backButtonImage != null) {
                int x = 20;
                int y = 20;
                int w = backButtonImage.getWidth(null);
                int h = backButtonImage.getHeight(null);
                Rectangle backButtonRect = new Rectangle(x, y, w, h);

                if (backButtonRect.contains(e.getPoint())) {
                    isBackButtonHovered = true;
                    e.getComponent().setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                } else {
                    isBackButtonHovered = false;
                    e.getComponent().setCursor(Cursor.getDefaultCursor());
                }
            }
        }
    }

    public static void main(String[] args) throws Exception {
        new App();
    }

    public App() {
        FontLoader.loadFont();

        JFrame frame = new JFrame("Pac-Man");

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        mainPanel.setPreferredSize(screenSize);

        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        startScreen = new StartScreen(this);
        mainPanel.add(startScreen, "StartScreen");

        mapSelectionScreen = new MapSelectionScreen(this);
        mainPanel.add(mapSelectionScreen, "Menu");

        cardLayout.show(mainPanel, "StartScreen");

        frame.add(mainPanel);
        frame.pack();
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // -----------------------------------------------------------------------
    // HUD Panel — drawn in the black space above the game board
    // -----------------------------------------------------------------------

    /** Reads live state from whatever game is currently running. */
    interface GameState {
        int getScore();

        int getLives();

        int getRound();

        int getMaxRounds();

        int getScaredTime();

        int getFreezeTime();

        int getRevealTime();

        int getSlowTime();

        int getSpeedTime();

        int getRoundTimer();

        // Jungle-specific
        default int getPuzzlePieces() {
            return 0;
        }

        default int getPuzzlePiecesRequired() {
            return 0;
        }

        default int getGateTimer() {
            return 0;
        }

        default int getGateDuration() {
            return 1;
        } // avoid div-by-zero

        default boolean getTreasureUnlocked() {
            return false;
        }
    }

    static class HUDPanel extends JPanel {
        private final GameState state;
        private static final int HEIGHT = 72;
        private static final Color BG = Color.BLACK;
        private static final Color GOLD = new Color(255, 210, 50);
        private static final Color SOFT = new Color(200, 200, 200);
        private static final Color LIFE_ON = new Color(255, 80, 80);
        private static final Color LIFE_OFF = new Color(60, 40, 40);

        HUDPanel(GameState state) {
            this.state = state;
            setBackground(BG);
            setPreferredSize(new Dimension(0, HEIGHT));
            setOpaque(true);
            // Refresh at game speed (50 ms = 20 fps — matches game timer)
            new Timer(50, e -> repaint()).start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Subtle separator line at the bottom of the HUD
            g2.setColor(new Color(50, 50, 50));
            g2.fillRect(0, h - 2, w, 2);

            Font base = FontLoader.pixelFont != null
                    ? FontLoader.pixelFont.deriveFont(10f)
                    : new Font("Monospaced", Font.BOLD, 10);
            Font big = FontLoader.pixelFont != null
                    ? FontLoader.pixelFont.deriveFont(15f)
                    : new Font("Monospaced", Font.BOLD, 15);

            int pad = 40;

            // --- SCORE (left) ---
            g2.setFont(base);
            g2.setColor(SOFT);
            g2.drawString("SCORE", pad + 50, 28);

            g2.setFont(big);
            g2.setColor(GOLD);
            g2.drawString(String.valueOf(state.getScore()), pad + 50, 54);

            // --- ROUND (centre) ---
            String roundLabel = "ROUND  " + state.getRound() + " / " + state.getMaxRounds();
            g2.setFont(base);
            FontMetrics fm = g2.getFontMetrics();
            int rx = (w - fm.stringWidth(roundLabel)) / 2;
            g2.setColor(SOFT);
            g2.drawString(roundLabel, rx, 28);

            if (mapName.equals("Asylum")) {
                String timerLabel = String.valueOf(state.getRoundTimer() / 20);
                g2.setFont(base.deriveFont(7f));
                FontMetrics tfm = g2.getFontMetrics();
                int tx = (w - tfm.stringWidth(timerLabel)) / 2;
                if (state.getRoundTimer() <= 1200) {
                    g2.setColor(Color.RED);
                } else {
                    g2.setColor(new Color(150, 150, 150));
                }
                g2.setFont(base.deriveFont(15f));
                g2.drawString(timerLabel, tx + 160, 40);
            }

            // Round progress bar
            int barW = 160;
            int barH = 8;
            int bx = (w - barW) / 2;
            int by = 38;
            g2.setColor(new Color(40, 40, 40));
            g2.fill(new RoundRectangle2D.Float(bx, by, barW, barH, barH, barH));
            int filled = (int) (barW * (double) state.getRound() / state.getMaxRounds());
            g2.setColor(GOLD);
            g2.fill(new RoundRectangle2D.Float(bx, by, filled, barH, barH, barH));

            // --- LIVES (right) ---
            int maxLives = Math.max(state.getLives(), 1);
            int lifeR = 10; // radius of each heart
            int lifeGap = 6;
            int totalLivesW = Math.max(state.getLives(), 5) * (lifeR * 2 + lifeGap) - lifeGap;
            int lx = w - pad - totalLivesW;
            int ly = 22;

            g2.setFont(base);
            g2.setColor(SOFT);
            g2.drawString("LIVES", w - pad - fm.stringWidth("LIVES"), 28);

            for (int i = 0; i < Math.max(state.getLives(), 5); i++) {
                int cx = lx + i * (lifeR * 2 + lifeGap) + lifeR;
                int cy = 50;
                boolean alive = i < state.getLives();
                drawHeart(g2, cx, cy, lifeR, alive ? LIFE_ON : LIFE_OFF);
            }
            if (backButtonImage != null) {
                bx = 20;
                by = 20;
                int bw = backButtonImage.getWidth(null);
                int bh = backButtonImage.getHeight(null);

                if (isBackButtonHovered) {
                    // Enlarge by 8 pixels (4 pixels in every direction to keep it centered)
                    int enlarge = 8;
                    g2.drawImage(backButtonImage, bx - enlarge / 2, by - enlarge / 2, bw + enlarge, bh + enlarge, null);
                } else {
                    g2.drawImage(backButtonImage, bx, by, bw, bh, null);
                }
            }
        }

        /** Draws a pixel-art style pac-man arc as a life icon. */
        private void drawHeart(Graphics2D g2, int cx, int cy, int r, Color color) {
            g2.setColor(color);
            // Pac-man shape: filled arc with a wedge cut out
            g2.fillArc(cx - r, cy - r, r * 2, r * 2, 35, 290);
        }
    }

    static class HUDPanelBottom extends JPanel {
        private final GameState state;
        private static final int HEIGHT = 72;

        // One distinct color per buff type (Scared, Freeze, Reveal, Slow, Speed)
        private static final Color[] BUFF_COLORS = {
                new Color(255, 120, 80), // Scared — orange-red
                new Color(100, 180, 255), // Freeze — ice blue
                new Color(100, 225, 140), // Reveal — mint green
                new Color(255, 200, 70), // Slow — amber
                new Color(190, 90, 255), // Speed — purple
        };
        private static final String[] BUFF_LABELS = { "Powered", "Freeze", "Reveal", "Slow", "Speed" };
        private static final int[] BUFF_MAX = { 200, 200, 200, 200, 200 };

        // Activation-order tracking — updated once per repaint, O(n) for n=5
        // buffOrder holds buff indices (0-4) in the order they first became active.
        // Entries are appended on activation and removed on expiry.
        private final java.util.List<Integer> buffOrder = new java.util.ArrayList<>();
        private final boolean[] wasActive = new boolean[5];

        // Map image cache — loaded once when mapName changes, never inside
        // paintComponent
        private String cachedMapName = null;
        private Image cachedMapImage = null;

        HUDPanelBottom(GameState state) {
            this.state = state;
            setBackground(Color.BLACK);
            setPreferredSize(new Dimension(0, HEIGHT));
            setOpaque(true);
            new Timer(50, e -> repaint()).start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Separator line at top edge
            g2.setColor(new Color(50, 50, 50));
            g2.fillRect(0, 0, w, 2);

            // ── Map banner / name (centred) ────────────────────────────────────
            // Refresh cached image only when mapName actually changes
            if (!java.util.Objects.equals(mapName, cachedMapName)) {
                cachedMapName = mapName;
                cachedMapImage = loadMapImage(mapName);
            }

            int mapRightEdge; // x coordinate just past the right edge of the map label
            if (cachedMapImage != null) {
                int imgW = cachedMapImage.getWidth(null);
                int imgX = w / 2 - imgW / 2;
                g2.drawImage(cachedMapImage, imgX, -10, null);
                mapRightEdge = imgX + imgW;
            } else {
                Font nameFont = FontLoader.pixelFont != null
                        ? FontLoader.pixelFont.deriveFont(20f)
                        : new Font("Monospaced", Font.BOLD, 10);
                g2.setFont(nameFont);
                FontMetrics fm = g2.getFontMetrics();
                String label = (mapName != null ? mapName : "GAME").toUpperCase();
                int textW = fm.stringWidth(label);
                int textX = w / 2 - textW / 2;
                g2.setColor(Color.WHITE);
                g2.drawString(label, textX, 28);
                mapRightEdge = textX + textW;
            }

            // ── Update buff activation order (O(5) per frame) ─────────────────
            int[] times = {
                    state.getScaredTime(), state.getFreezeTime(), state.getRevealTime(),
                    state.getSlowTime(), state.getSpeedTime()
            };
            for (int i = 0; i < 5; i++) {
                boolean active = times[i] > 0;
                if (active && !wasActive[i])
                    buffOrder.add(Integer.valueOf(i)); // newly activated
                if (!active && wasActive[i])
                    buffOrder.remove(Integer.valueOf(i)); // just expired
                wasActive[i] = active;
            }

            // ── Jungle-specific: puzzle counter & gate timer (right side) ─────
            if ("Jungle".equals(App.mapName)) {
                Font jFont = FontLoader.pixelFont != null
                        ? FontLoader.pixelFont.deriveFont(9f)
                        : new Font("Monospaced", Font.BOLD, 9);
                g2.setFont(jFont);
                FontMetrics jfm = g2.getFontMetrics();

                int pieces = state.getPuzzlePieces();
                int required = state.getPuzzlePiecesRequired();
                boolean done = pieces >= required && required > 0;
                String pLabel = "ARTIFACTS  " + pieces + " / " + required;
                int px = w - 20 - jfm.stringWidth(pLabel);
                g2.setColor(done ? new Color(255, 215, 0) : new Color(200, 200, 200));
                g2.drawString(pLabel, px, 26);

                // Treasure flash: "+500 TREASURE!" blinks below the counter
                if (state.getTreasureUnlocked()) {
                    long blinkPhase = (System.currentTimeMillis() / 500) % 2;
                    if (blinkPhase == 0) {
                        Font tFont = FontLoader.pixelFont != null
                                ? FontLoader.pixelFont.deriveFont(8f)
                                : new Font("Monospaced", Font.BOLD, 8);
                        g2.setFont(tFont);
                        FontMetrics tfm = g2.getFontMetrics();
                        String tLabel = "+500 TREASURE!";
                        g2.setColor(new Color(255, 215, 0));
                        g2.drawString(tLabel, w - 20 - tfm.stringWidth(tLabel), 38);
                    }
                    g2.setFont(jFont); // restore font
                }

                int gTimer = state.getGateTimer();
                if (gTimer > 0) {
                    int gBarW = 120;
                    int gBarH = 6;
                    int gx = w - 20 - gBarW;
                    int gy = 38;
                    // track
                    g2.setColor(new Color(40, 40, 40));
                    g2.fill(new RoundRectangle2D.Float(gx, gy, gBarW, gBarH, gBarH, gBarH));
                    // fill
                    int gFilled = Math.max(1, (int) (gBarW * (double) gTimer / state.getGateDuration()));
                    g2.setColor(new Color(50, 220, 80));
                    g2.fill(new RoundRectangle2D.Float(gx, gy, gFilled, gBarH, gBarH, gBarH));
                    // label
                    Font gFont = FontLoader.pixelFont != null
                            ? FontLoader.pixelFont.deriveFont(7f)
                            : new Font("Monospaced", Font.BOLD, 7);
                    g2.setFont(gFont);
                    FontMetrics gfm = g2.getFontMetrics();
                    String gLabel = "GATES OPEN";
                    g2.setColor(new Color(50, 220, 80));
                    g2.drawString(gLabel, w - 20 - gfm.stringWidth(gLabel), gy - 2);
                }
            }

            if (buffOrder.isEmpty())
                return; // nothing to draw

            // ── Draw buff progress bars ────────────────────────────────────────
            // Layout: column = slot/3, row = slot%3
            // Column 0: slots 0,1,2 (rows 0,1,2)
            // Column 1: slots 3,4 (rows 0,1)
            Font buffFont = FontLoader.pixelFont != null
                    ? FontLoader.pixelFont.deriveFont(7f)
                    : new Font("Monospaced", Font.PLAIN, 7);
            g2.setFont(buffFont);
            FontMetrics bfm = g2.getFontMetrics();

            int colW = 140; // pixels between column starts
            int rowH = 22; // pixels between row starts
            int barW = 120; // progress bar pixel width
            int barH = 5; // progress bar pixel height
            int startX = mapRightEdge + 14; // first column starts here
            int startY = 12; // y of the first row label baseline

            for (int slot = 0; slot < buffOrder.size(); slot++) {
                int buffIdx = buffOrder.get(slot);
                int col = slot / 3;
                int row = slot % 3;

                int x = startX + col * colW;
                int y = startY + row * rowH;

                Color c = BUFF_COLORS[buffIdx];
                String label = BUFF_LABELS[buffIdx];
                int time = times[buffIdx];
                int max = BUFF_MAX[buffIdx];

                // Label text
                g2.setColor(c);
                g2.drawString(label, x, y);

                // Progress bar track
                int barY = y + 3;
                g2.setColor(new Color(40, 40, 40));
                g2.fill(new RoundRectangle2D.Float(x, barY, barW, barH, barH, barH));

                // Progress bar fill (proportional to remaining time)
                int filled = Math.max(1, (int) (barW * (double) time / max));
                g2.setColor(c);
                g2.fill(new RoundRectangle2D.Float(x, barY, filled, barH, barH, barH));
            }
        }

        /**
         * Loads a map banner image. Only called when mapName changes, never per-frame.
         */
        private Image loadMapImage(String name) {
            if (name == null)
                return null;
            String path = switch (name) {
                case "Candyland" -> "./images/candyBanner.png";
                case "Jungle" -> "./images/JungleBanner.png";
                case "Asylum" -> "./images/AsylumBanner.png";
                default -> null;
            };
            if (path == null)
                return null;
            try {
                var url = getClass().getResource(path);
                return url != null ? new ImageIcon(url).getImage() : null;
            } catch (Exception e) {
                return null;
            }
        }
    }

    // -----------------------------------------------------------------------
    // Wraps a game panel with a HUD bar above it
    // -----------------------------------------------------------------------

    private JPanel gameWithHUD(JPanel game, GameState state) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Color.BLACK);

        // Create the HUD and attach the MouseHandler
        HUDPanel topHUD = new HUDPanel(state);
        MouseHandler handler = new MouseHandler();
        topHUD.addMouseListener(handler);
        topHUD.addMouseMotionListener(handler);

        // HUD across the top
        wrapper.add(topHUD, BorderLayout.NORTH);
        wrapper.add(new HUDPanelBottom(state), BorderLayout.SOUTH);

        // Game board centred in the remaining space
        JPanel centre = new JPanel(new GridBagLayout());
        centre.setBackground(Color.BLACK);
        centre.add(game, new GridBagConstraints());
        wrapper.add(centre, BorderLayout.CENTER);

        return wrapper;
    }

    // -----------------------------------------------------------------------
    // Game lifecycle
    // -----------------------------------------------------------------------

    public void startGame(int mapNumber) {
        if (pacmanGame != null)
            mainPanel.remove(pacmanGame);
        switch (mapNumber) {
            case 1 -> {
                backButtonImage = new ImageIcon(getClass().getResource("/images/classicBack.png")).getImage();
                pacmanGame = new PacMan(this);
                PacMan pg = pacmanGame;
                GameState st = new GameState() {
                    public int getScore() {
                        return pg.score;
                    }

                    public int getLives() {
                        return pg.lives;
                    }

                    public int getRound() {
                        return pg.round;
                    }

                    public int getMaxRounds() {
                        return 5;
                    }

                    public int getScaredTime() {
                        return 0;
                    }

                    public int getFreezeTime() {
                        return 0;
                    }

                    public int getRevealTime() {
                        return 0;
                    }

                    public int getSlowTime() {
                        return 0;
                    }

                    public int getSpeedTime() {
                        return 0;
                    }

                    public int getRoundTimer() {
                        return 0;
                    }
                };
                mainPanel.add(gameWithHUD(pacmanGame, st), "classicGame");
                cardLayout.show(mainPanel, "classicGame");
                pacmanGame.requestFocus();
                mapName = "Classic";
            }
            case 2 -> {
                backButtonImage = new ImageIcon(getClass().getResource("/images/candyBack.png")).getImage();
                pacmanCandylandGame = new PacManCandyland(this);
                PacManCandyland cg = pacmanCandylandGame;
                GameState st = new GameState() {
                    public int getScore() {
                        return cg.score;
                    }

                    public int getLives() {
                        return cg.lives;
                    }

                    public int getRound() {
                        return cg.round;
                    }

                    public int getSpeedTime() {
                        return cg.speedTime;
                    }

                    public int getScaredTime() {
                        return cg.scaredTime;
                    }

                    public int getFreezeTime() {
                        return cg.freezeTime;
                    }

                    public int getRevealTime() {
                        return cg.revealTime;
                    }

                    public int getSlowTime() {
                        return cg.slowTime;
                    }

                    public int getMaxRounds() {
                        return 5;
                    }

                    public int getRoundTimer() {
                        return 0;
                    }
                };
                mainPanel.add(gameWithHUD(pacmanCandylandGame, st), "candylandGame");
                cardLayout.show(mainPanel, "candylandGame");
                pacmanCandylandGame.requestFocus();
                mapName = "Candyland";
            }
            case 3 -> {
                backButtonImage = new ImageIcon(getClass().getResource("/images/jungleBack.png")).getImage();
                pacmanJungleGame = new PacManJungle(this);
                PacManJungle cg = pacmanJungleGame;
                GameState st = new GameState() {
                    public int getScore() {
                        return cg.score;
                    }

                    public int getLives() {
                        return cg.lives;
                    }

                    public int getRound() {
                        return cg.round;
                    }

                    public int getSpeedTime() {
                        return cg.speedTime;
                    }

                    public int getScaredTime() {
                        return cg.scaredTime;
                    }

                    public int getFreezeTime() {
                        return cg.freezeTime;
                    }

                    public int getRevealTime() {
                        return cg.revealTime;
                    }

                    public int getSlowTime() {
                        return cg.slowTime;
                    }

                    public int getMaxRounds() {
                        return 5;
                    }

                    public int getRoundTimer() {
                        return 0;
                    }

                    public int getPuzzlePieces() {
                        return cg.puzzlePiecesCollected;
                    }

                    public int getPuzzlePiecesRequired() {
                        return PacManJungle.PUZZLE_PIECES_REQUIRED;
                    }

                    public int getGateTimer() {
                        return cg.gateOpenTimer;
                    }

                    public int getGateDuration() {
                        return cg.getGateDuration();
                    }

                    public boolean getTreasureUnlocked() {
                        return cg.treasureUnlocked;
                    }
                };
                mainPanel.add(gameWithHUD(pacmanJungleGame, st), "jungleGame");
                cardLayout.show(mainPanel, "jungleGame");
                pacmanJungleGame.requestFocus();
                mapName = "Jungle";
            }
            case 4 -> {
                backButtonImage = new ImageIcon(getClass().getResource("/images/asylumBack.png")).getImage();
                pacmanAsylumGame = new PacManAsylum(this);
                PacManAsylum ag = pacmanAsylumGame;
                GameState st = new GameState() {
                    public int getScore() {
                        return ag.score;
                    }

                    public int getLives() {
                        return ag.lives;
                    }

                    public int getRound() {
                        return ag.round;
                    }

                    public int getSpeedTime() {
                        return ag.speedTime;
                    }

                    public int getScaredTime() {
                        return ag.scaredTime;
                    }

                    public int getFreezeTime() {
                        return ag.freezeTime;
                    }

                    public int getRevealTime() {
                        return ag.revealTime;
                    }

                    public int getSlowTime() {
                        return ag.slowTime;
                    }

                    public int getMaxRounds() {
                        return 5;
                    }

                    public int getRoundTimer() {
                        return ag.roundTimer;
                    }
                };
                mainPanel.add(gameWithHUD(pacmanAsylumGame, st), "asylumGame");
                cardLayout.show(mainPanel, "asylumGame");
                pacmanAsylumGame.requestFocus();
                mapName = "Asylum";
            }
            default -> {
                pacmanGame = new PacMan(this);
                PacMan pg = pacmanGame;
                GameState st = new GameState() {
                    public int getScore() {
                        return pg.score;
                    }

                    public int getLives() {
                        return pg.lives;
                    }

                    public int getRound() {
                        return pg.round;
                    }

                    public int getMaxRounds() {
                        return 5;
                    }

                    public int getScaredTime() {
                        return 0;
                    }

                    public int getFreezeTime() {
                        return 0;
                    }

                    public int getRevealTime() {
                        return 0;
                    }

                    public int getSlowTime() {
                        return 0;
                    }

                    public int getSpeedTime() {
                        return 0;
                    }

                    public int getRoundTimer() {
                        return 0;
                    }
                };
                mainPanel.add(gameWithHUD(pacmanGame, st), "classicGame");
                cardLayout.show(mainPanel, "classicGame");
                pacmanGame.requestFocus();
            }
        }
    }

    public void returnToMenu() {
        cardLayout.show(mainPanel, "Menu");
        if (pacmanCandylandGame != null) {
            pacmanCandylandGame.gameLoop.stop();
            mainPanel.remove(pacmanCandylandGame);
            pacmanCandylandGame = null;
        }
        if (pacmanJungleGame != null) {
            pacmanJungleGame.gameLoop.stop();
            mainPanel.remove(pacmanJungleGame);
            pacmanJungleGame = null;
        }
        if (pacmanGame != null) {
            mainPanel.remove(pacmanGame);
            pacmanGame = null;
        }
        mainPanel.requestFocus();
    }

    public void unlockNextMap(int completedMapNumber) {
        mapSelectionScreen.unlockMapAfter(completedMapNumber);
    }
}