import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.PriorityQueue;
import java.util.Random;
import javax.swing.*;

public class PacManJungle extends JPanel implements ActionListener, KeyListener {
    public boolean showExitPrompt = false;
    PixelButton exitYesButton;
    PixelButton exitNoButton;
    ArrayList<Ripple> ripples = new ArrayList<>();
    Buff fasterPacmanBuff = new Buff("fasterPacman",
            new ImageIcon(getClass().getResource("./images/fasterPacmanIcon.png")).getImage(),
            "Makes Pac-Man move faster");
    Buff dumberGhostsBuff = new Buff("dumberGhosts",
            new ImageIcon(getClass().getResource("./images/dumberGhostsIcon.png")).getImage(),
            "Makes ghosts move randomly");
    Buff slowerGhostsBuff = new Buff("slowerGhosts",
            new ImageIcon(getClass().getResource("./images/slowerGhostsIcon.png")).getImage(),
            "Makes ghosts move slower");
    Buff betterPelletsBuff = new Buff("betterPellets",
            new ImageIcon(getClass().getResource("./images/betterPelletsIcon.png")).getImage(),
            "Longer special pellet durations");
    Buff biggerRadarBuff = new Buff("biggerRadar",
            new ImageIcon(getClass().getResource("./images/biggerRadarIcon.png")).getImage(), "Increases radar size");
    Buff shieldBuff = new Buff("shield", new ImageIcon(getClass().getResource("./images/shieldIcon.png")).getImage(),
            "Provides temporary protection");
    Buff extraLifeBuff = new Buff("extraLife",
            new ImageIcon(getClass().getResource("./images/extraLifeIcon.png")).getImage(), "Adds an extra life");
    Buff scoreMultiplierBuff = new Buff("scoreMultiplier",
            new ImageIcon(getClass().getResource("./images/scoreMultiplierIcon.png")).getImage(),
            "Increases pellet value");
    Buff biggerReachBuff = new Buff("biggerReach",
            new ImageIcon(getClass().getResource("./images/biggerReachIcon.png")).getImage(),
            "Increases Pac-Man's reach");

    Buff[] buffs;
    String[] pellets;

    class Ripple {
        int x, y;
        int currentRadius = 0;
        int maxRadius = 200 + additionalDetectionRadius; // Matches your exact radius + 100 range!
        int alpha = Math.min(255, 200 + additionalDetectionRadius); // Start more opaque if detection radius is bigger

        public Ripple(int x, int y) {
            this.x = x;
            this.y = y;
        }

        public void update() {
            // --- ADD THESE TWO LINES ---
            // Constantly lock the ripple's center to Pac-Man's current moving center
            this.x = pacman.x + pacman.width / 2;
            this.y = pacman.y + pacman.height / 2;

            currentRadius += 5; // Precisely timed to hit max range in 40 frames
            alpha -= 5; // Fades out perfectly at the edge
            if (alpha < 0)
                alpha = 0;
        }

        public boolean isDone() {
            return alpha <= 0 || currentRadius >= maxRadius;
        }
    }

    class MouseHandler extends MouseAdapter {

        @Override
        public void mouseMoved(MouseEvent e) {
            if (showExitPrompt) {
                exitYesButton.setHovered(exitYesButton.contains(e.getX(), e.getY()));
                exitNoButton.setHovered(exitNoButton.contains(e.getX(), e.getY()));
                repaint();
                return;
            }
            if (!gameOver && !mapComplete && !inBuffSelection)
                return;

            if (mapComplete) {
                mapCompleteMenuButton.setHovered(mapCompleteMenuButton.contains(e.getX(), e.getY()));
            }

            // Check hover state for animations
            restartButton.setHovered(restartButton.contains(e.getX(), e.getY()));
            menuButton.setHovered(menuButton.contains(e.getX(), e.getY()));
            repaint(); // Redraw to show the hover color change

            int mouseX = e.getX();
            int mouseY = e.getY();

            if (inBuffSelection) {
                if (tab1Bounds.contains(mouseX, mouseY)) {
                    hoverTab = 0;
                } else if (tab2Bounds.contains(mouseX, mouseY)) {
                    hoverTab = 1;
                } else if (tab3Bounds.contains(mouseX, mouseY)) {
                    hoverTab = 2;
                } else {
                    hoverTab = -1;
                }
            }
        }

        @Override
        public void mousePressed(MouseEvent e) {
            if (showExitPrompt) {
                if (exitYesButton.contains(e.getX(), e.getY()))
                    exitYesButton.setPressed(true);
                if (exitNoButton.contains(e.getX(), e.getY()))
                    exitNoButton.setPressed(true);
                repaint();
                return;
            }
            if (mapComplete && mapCompleteMenuButton.contains(e.getX(), e.getY())) {
                mapCompleteMenuButton.setPressed(true);
            }
            if (!gameOver && !mapComplete)
                return;

            if (restartButton.contains(e.getX(), e.getY())) {
                restartButton.setPressed(true);
            }
            if (menuButton.contains(e.getX(), e.getY())) {
                menuButton.setPressed(true);
            }
            repaint(); // Redraw to show the "pressed" down state
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            if (showExitPrompt) {
                exitYesButton.setPressed(false);
                exitNoButton.setPressed(false);
                if (exitYesButton.contains(e.getX(), e.getY())) {
                    showExitPrompt = false;
                    app.returnToMenu();
                } else if (exitNoButton.contains(e.getX(), e.getY())) {
                    showExitPrompt = false;
                }
                repaint();
                return;
            }
            if (!gameOver && !mapComplete && !inBuffSelection)
                return;

            restartButton.setPressed(false);
            menuButton.setPressed(false);

            // ACTUAL CLICK LOGIC
            if (mapComplete) {
                mapCompleteMenuButton.setPressed(false);
                if (mapCompleteMenuButton.contains(e.getX(), e.getY())) {
                    System.out.println("Map Complete Menu Clicked!");
                    app.returnToMenu();
                }
            }
            if (restartButton.contains(e.getX(), e.getY())) {
                System.out.println("Restart Clicked!");
                gameOver = false;
                mapComplete = false;
                mapComplete = false;
                score = 0;
                lives = 5;
                round = 1;
                revealState = false;
                revealTime = 0;
                freezeState = false;
                freezeTime = 0;
                puzzlePiecesCollected = 0;
                treasureUnlocked = false;
                gateOpenTimer = 0;
                continueToNextRound();
                for (Block ghost : ghosts) {
                    char newDirection = getNewRandomDirection(ghost);
                    ghost.updateDirection(newDirection);
                }
            }
            if (menuButton.contains(e.getX(), e.getY())) {
                System.out.println("Menu Clicked!");
                app.returnToMenu();
            }

            if (inBuffSelection) {
                int mouseY = e.getY();
                int mouseX = e.getX();
                int selectedBuff = -1;
                if (tab1Bounds.contains(mouseX, mouseY)) {
                    selectedBuff = 0;
                } else if (tab2Bounds.contains(mouseX, mouseY)) {
                    selectedBuff = 1;
                } else if (tab3Bounds.contains(mouseX, mouseY)) {
                    selectedBuff = 2;
                }
                if (selectedBuff != -1) {
                    applyBuff(randomBuffSelection[selectedBuff].buffName);
                    inBuffSelection = false;
                    buffSelectionDone = true;
                    hoverTab = -1;
                    continueToNextRound(); // load next map now so foods.isEmpty() can't re-fire
                }
            }

            repaint();
        }
    }

    public void applyBuff(String buffName) {
        switch (buffName) {
            case "fasterPacman" -> {
                if (fasterPacmanBuff.level <= 3)
                    fasterPacmanBuff.level++;
                switch (fasterPacmanBuff.level) {
                    case 1 -> normalSpeed = tileSize / 4 + 2;
                    case 2 -> normalSpeed = tileSize / 4 + 4;
                    case 3 -> normalSpeed = tileSize / 4 + 6;
                    case 4 -> normalSpeed = tileSize / 4 + 8;
                }
                if (speedTime <= 0)
                    speed = normalSpeed;
            }
            case "dumberGhosts" -> {
                if (dumberGhostsBuff.level <= 3)
                    dumberGhostsBuff.level++;
                switch (dumberGhostsBuff.level) {
                    case 1 -> AStarResetInterval = 30;
                    case 2 -> AStarResetInterval = 60;
                    case 3 -> AStarResetInterval = 90;
                    case 4 -> AStarResetInterval = 120;
                }
            }
            case "slowerGhosts" -> {
                if (slowerGhostsBuff.level <= 3)
                    slowerGhostsBuff.level++;
                normalGhostSpeed = tileSize / 4 - 1 * slowerGhostsBuff.level;
                for (Block ghost : ghosts)
                    ghost.updateSpeed();
            }
            case "betterPellets" -> {
                if (betterPelletsBuff.level <= 3)
                    betterPelletsBuff.level++;
                additionalPelletTime = 30 * betterPelletsBuff.level;
            }
            case "biggerRadar" -> {
                if (biggerRadarBuff.level <= 3)
                    biggerRadarBuff.level++;
                additionalDetectionRadius = 20 * biggerRadarBuff.level;
            }
            case "shield" -> {
                if (shieldBuff.level <= 3)
                    shieldBuff.level++;
                shieldNumber = shieldBuff.level;
            }
            case "extraLife" -> {
                if (extraLifeBuff.level <= 3) {
                    extraLifeBuff.level++;
                    lives++;
                }
            }
            case "scoreMultiplier" -> {
                if (scoreMultiplierBuff.level <= 3)
                    scoreMultiplierBuff.level++;
            }
            case "biggerReach" -> {
                if (biggerReachBuff.level <= 3)
                    biggerReachBuff.level++;
                magnetRadius = 48 + ((biggerReachBuff.level - 1) * 32);
            }
        }
    }

    class AStarNode implements Comparable<AStarNode> {
        int x;
        int y;
        int hCost;
        int gCost;
        int fCost;
        AStarNode parent;

        public AStarNode(int x, int y, AStarNode parent) {
            this.x = x;
            this.y = y;
            this.parent = parent;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj)
                return true;
            if (!(obj instanceof AStarNode))
                return false;
            AStarNode other = (AStarNode) obj;
            return this.x == other.x && this.y == other.y;
        }

        @Override
        public int hashCode() {
            return 31 * x + y;
        }

        @Override
        public int compareTo(AStarNode other) {
            return Integer.compare(this.fCost, other.fCost); // lowest f-cost first
        }

    }

    public ArrayList<AStarNode> aStar(Block start, Block target) {
        PriorityQueue<AStarNode> openSet = new PriorityQueue<>();
        HashSet<AStarNode> closedSet = new HashSet<>();
        AStarNode startNode = new AStarNode(start.x, start.y, null);
        startNode.gCost = 0;
        startNode.hCost = Math.abs(start.x - target.x) / 32 + Math.abs(start.y - target.y) / 32;
        startNode.fCost = startNode.gCost + startNode.hCost;
        openSet.add(startNode);

        while (!openSet.isEmpty()) {
            AStarNode current = openSet.poll();
            if (closedSet.contains(current))
                continue;

            if (current.x == target.x && current.y == target.y) {
                // Retrace path
                ArrayList<AStarNode> path = new ArrayList<>();
                AStarNode temp = current;
                while (temp != null) {
                    path.add(0, temp);
                    temp = temp.parent;
                }
                return path;
            }

            closedSet.add(current);

            int[] dx = { 0, 0, -tileSize, tileSize };
            int[] dy = { -tileSize, tileSize, 0, 0 };

            for (int i = 0; i < 4; i++) {
                int newX = current.x + dx[i];
                int newY = current.y + dy[i];

                if (isInBounds(newX, newY) && !isWall(newX, newY)) {
                    AStarNode neighbor = new AStarNode(newX, newY, current);
                    neighbor.gCost = current.gCost + 1;
                    neighbor.hCost = Math.abs(newX - target.x) / 32 + Math.abs(newY - target.y) / 32;
                    neighbor.fCost = neighbor.gCost + neighbor.hCost;

                    if (!closedSet.contains(neighbor)) {
                        openSet.add(neighbor);
                    }
                }
            }
        }
        return null; // no path found
    }

    public char getAStarDirection(Block ghost, Block target) {
        ArrayList<AStarNode> path = aStar(ghost, target);

        if (path == null || path.size() < 2)
            return getNewRandomDirection(ghost);

        AStarNode current = path.get(0);
        AStarNode next = path.get(1);

        if (next.x > current.x)
            return 'R';
        if (next.x < current.x)
            return 'L';
        if (next.y > current.y)
            return 'D';
        if (next.y < current.y)
            return 'U';

        return ghost.direction;
    }

    public boolean isInBounds(int x, int y) {
        return x >= 0 && x < boardWidth && y >= 0 && y < boardHeight;
    }

    public boolean isWall(int x, int y) {
        for (Block wall : walls) {
            if (wall.name.equals("gate") && gateOpenTimer > 0)
                continue;
            if (x >= wall.x && x < wall.x + wall.width && y >= wall.y && y < wall.y + wall.height) {
                return true;
            }
        }
        return false;
    }

    class Block {
        String name;
        int x;
        int y;
        int width;
        int height;
        Image image;
        Image shadowImage;
        Image outlineImage;

        int startX;
        int startY;

        int speedX = 0;
        int speedY = 0;
        char direction = 'U';

        public Block(String name, Image image, int x, int y, int width, int height) {
            this.name = name;
            this.x = x;
            this.y = y;
            this.image = image;
            this.width = width;
            this.height = height;
            this.startX = x;
            this.startY = y;

            if (name.equals("wall")) {
                this.shadowImage = generateShadow(image);
            } else if (name.equals("food") || name.equals("freeze") || name.equals("speed") || name.equals("reveal")
                    || name.equals("classic") || name.equals("slow")) {
                this.outlineImage = generateSilhouette(image, new Color(0, 0, 0, 180)); // Dark, mostly solid black
            }
        }

        void updateDirection(char direction) {
            this.direction = direction;
            updateSpeed();
        }

        void updateSpeed() {
            int targetSpeed = normalGhostSpeed;

            if (eatGhostState || slowState) {
                targetSpeed = tileSize / 8;
            }

            if (freezeState) {
                targetSpeed = 0;
            }

            if (this.direction == 'R') {
                this.speedX = targetSpeed;
                this.speedY = 0;
            } else if (this.direction == 'L') {
                this.speedX = -targetSpeed;
                this.speedY = 0;
            } else if (this.direction == 'U') {
                this.speedX = 0;
                this.speedY = -targetSpeed;
            } else if (this.direction == 'D') {
                this.speedX = 0;
                this.speedY = targetSpeed;
            }
        }

        void reset() {
            this.x = this.startX;
            this.y = this.startY;
        }

    }

    private int rowCount = 19;
    private int columnCount = 29;
    private int tileSize = 32;
    private int boardWidth = columnCount * tileSize;
    private int boardHeight = rowCount * tileSize;

    private Image wallImage;
    private Image wallImageY;
    private Image wallImageV;
    private Image floorImage;
    private Image stoneWallImage;
    private Image mayanTileUnpressed;
    private Image mayanTilePressed;

    private Image tabletImage = new ImageIcon(getClass().getResource("./images/skillTablet.png")).getImage();
    private Image cyanGhostImage;
    private Image pinkGhostImage;
    private Image orangeGhostImage;
    private Image redGhostImage;

    private Image whiteGhost;
    private Image foodImage;

    private Image textBoxImage = new ImageIcon(getClass().getResource("./images/candylandTextBox.png")).getImage();
    private Image textBoxShadow = new ImageIcon(getClass().getResource("./images/candylandTextBoxShadow.png"))
            .getImage();
    private Image pacmanRightImage = new ImageIcon(getClass().getResource("./images/pacManCandylandRight1.png"))
            .getImage();

    private String[] tileMap = {
            "ZJJJJKJJJJJJJJKJJJJJJJJKJJJJY",
            "Ls   V        V        V   sM",
            "L NW GHW NHHW U NHHW NHA NW M",
            "L                           M",
            "1W NHHHW Q NHHHHHW Q NHHHW N2",
            "Ls       V         V       sM",
            "J7 THHHF 9HHHW NHHH8 THHHF TJ",
            " V V0c0V V    t    V V0c0V V ",
            "HA GHSHA U NHWrNHW U GHSHA GH",
            "             bpo             ",
            "HF THHHF Q NHHHHHW Q THHHF TH",
            " V V0c0V V         V V0c0V V ",
            "5A GHSHA GW NHIHW NA GHSHA G6",
            "Ls            V            sM",
            "1W Q Q NF NHW U NHW TW Q Q N2",
            "L  V V  V     P     V  V V  M",
            "L NA GW U NW NHW NW U NA GW M",
            "Ls                         sM",
            "3XXXXXXXXXXXXXXXXXXXXXXXXXXX4"
    };

    HashSet<Block> walls = new HashSet<>();
    HashSet<Block> foods = new HashSet<>();
    HashSet<Block> ghosts = new HashSet<>();
    HashSet<Block> floors = new HashSet<>();

    Block pacman;
    Block pacmanCover;
    private Image[] pacmanRightImages = new Image[6];
    private Image[] pacmanLeftImages = new Image[6];
    private Image[] pacmanUpImages = new Image[6];
    private Image[] pacmanDownImages = new Image[6];

    private Image[] cyanDownImages = new Image[4];
    private Image[] cyanLeftImages = new Image[4];
    private Image[] cyanUpImages = new Image[4];
    private Image[] cyanRightImages = new Image[4];

    private Image[] orangeDownImages = new Image[4];
    private Image[] orangeLeftImages = new Image[4];
    private Image[] orangeUpImages = new Image[4];
    private Image[] orangeRightImages = new Image[4];

    private Image[] pinkDownImages = new Image[4];
    private Image[] pinkLeftImages = new Image[4];
    private Image[] pinkUpImages = new Image[4];
    private Image[] pinkRightImages = new Image[4];

    private Image[] redDownImages = new Image[4];
    private Image[] redLeftImages = new Image[4];
    private Image[] redUpImages = new Image[4];
    private Image[] redRightImages = new Image[4];

    // ── Candyland Scared State (4 frames, 4 dirs, 4 ghosts) ──────────────────
    private Image[] cyanScaredDownImages = new Image[4];
    private Image[] cyanScaredLeftImages = new Image[4];
    private Image[] cyanScaredUpImages = new Image[4];
    private Image[] cyanScaredRightImages = new Image[4];

    private Image[] orangeScaredDownImages = new Image[4];
    private Image[] orangeScaredLeftImages = new Image[4];
    private Image[] orangeScaredUpImages = new Image[4];
    private Image[] orangeScaredRightImages = new Image[4];

    private Image[] pinkScaredDownImages = new Image[4];
    private Image[] pinkScaredLeftImages = new Image[4];
    private Image[] pinkScaredUpImages = new Image[4];
    private Image[] pinkScaredRightImages = new Image[4];

    private Image[] redScaredDownImages = new Image[4];
    private Image[] redScaredLeftImages = new Image[4];
    private Image[] redScaredUpImages = new Image[4];
    private Image[] redScaredRightImages = new Image[4];

    // ── Candyland Freeze State (2 frames, 4 dirs; RED has no DOWN → reuse LEFT) ─
    private Image[] cyanFreezeDownImages = new Image[2];
    private Image[] cyanFreezeLeftImages = new Image[2];
    private Image[] cyanFreezeUpImages = new Image[2];
    private Image[] cyanFreezeRightImages = new Image[2];

    private Image[] orangeFreezeDownImages = new Image[2];
    private Image[] orangeFreezeLeftImages = new Image[2];
    private Image[] orangeFreezeUpImages = new Image[2];
    private Image[] orangeFreezeRightImages = new Image[2];

    private Image[] pinkFreezeDownImages = new Image[2];
    private Image[] pinkFreezeLeftImages = new Image[2];
    private Image[] pinkFreezeUpImages = new Image[2];
    private Image[] pinkFreezeRightImages = new Image[2];

    // RED has no freeze DOWN sprite — we use LEFT frames as fallback for DOWN
    private Image[] redFreezeDownImages = new Image[2]; // reused from left
    private Image[] redFreezeLeftImages = new Image[2];
    private Image[] redFreezeUpImages = new Image[2];
    private Image[] redFreezeRightImages = new Image[2];

    Timer gameLoop;
    Random random = new Random();
    char[] directions = { 'U', 'D', 'L', 'R' };

    Image[] pelletImages = {
            new ImageIcon(getClass().getResource("./images/cherries.png")).getImage(),
            new ImageIcon(getClass().getResource("./images/banana.png")).getImage(),
            new ImageIcon(getClass().getResource("./images/watermelon.png")).getImage(),
            new ImageIcon(getClass().getResource("./images/rope.png")).getImage(),
            new ImageIcon(getClass().getResource("./images/carrot.png")).getImage()
    };
    char reqDirection = 'P';
    char currentDirection = 'P';
    int score = 0;
    int lives = 5;
    boolean gameOver = false;
    boolean inBuffSelection = false;
    boolean buffSelectionDone = false;
    int hoverTab = -1;
    boolean mapComplete = false;
    boolean inRoundTransition = false;
    boolean eatGhostState = false;
    boolean freezeState = false;
    boolean speedState = false;
    boolean revealState = false;
    boolean slowState = false;
    boolean pacmanOnPlate = false;

    // ── Pressure Plate / Blocked Gate system ──────────────────────────────────
    HashSet<Block> gates = new HashSet<>();
    HashSet<Block> pressurePlates = new HashSet<>();
    int gateOpenTimer = 0;
    static final int BASE_GATE_OPEN_DURATION = 240; // ~12 s at 50 ms/frame

    public int getGateDuration() {
        // Decrease by 2 seconds (40 frames) each level. Ensure it doesn't get
        // ridiculously small.
        int reduction = (round - 1) * 40;
        return Math.max(20, BASE_GATE_OPEN_DURATION - reduction); // Minimum 1 second (20 frames)
    }

    // ── Treasure Hunt (puzzle pieces / totems) ────────────────────────────────
    HashSet<Block> puzzlePieces = new HashSet<>();
    int puzzlePiecesCollected = 0;
    static final int PUZZLE_PIECES_REQUIRED = 4;
    boolean treasureUnlocked = false;
    Image puzzlePieceImage;

    /**
     * Null-safe image loader. Returns null instead of throwing NPE
     * when the resource file doesn't exist in the images folder.
     */
    private static Image safeLoadImage(String path) {
        try {
            java.net.URL url = PacManJungle.class.getResource(path);
            if (url == null)
                return null;
            return new ImageIcon(url).getImage();
        } catch (Exception e) {
            return null;
        }
    }

    private Image AImage = safeLoadImage("./images/jungle_walls/LBR.png");
    private Image CImage = safeLoadImage("./images/jungle_walls/T.png");
    private Image DImage = safeLoadImage("./images/jungle_walls/T.png");
    private Image EImage = safeLoadImage("./images/jungle_walls/T.png");
    private Image FImage = safeLoadImage("./images/jungle_walls/TC2.png");
    private Image GImage = safeLoadImage("./images/jungle_walls/LBL.png");
    private Image HImage = safeLoadImage("./images/jungle_walls/BB.png");
    private Image IImage = safeLoadImage("./images/jungle_walls/BC.png");
    private Image JImage = safeLoadImage("./images/jungle_walls/BB.png");
    private Image KImage = safeLoadImage("./images/jungle_walls/BC (2).png");
    private Image LImage = safeLoadImage("./images/jungle_walls/BBC.png");
    private Image MImage = safeLoadImage("./images/jungle_walls/BBC2.png");
    private Image NImage = safeLoadImage("./images/jungle_walls/3.png");
    private Image OImage = safeLoadImage("./images/jungle_walls/T.png");
    private Image QImage = safeLoadImage("./images/jungle_walls/11.png");
    private Image TImage = safeLoadImage("./images/jungle_walls/TCL.png");
    private Image UImage = safeLoadImage("./images/jungle_walls/6.png");
    private Image VImage = safeLoadImage("./images/jungle_walls/8.png");
    private Image XImage = safeLoadImage("./images/jungle_walls/BU.png");
    private Image WImage = safeLoadImage("./images/jungle_walls/4.png");
    private Image YImage = safeLoadImage("./images/jungle_walls/TC2.png");
    private Image ZImage = safeLoadImage("./images/jungle_walls/TC.png");
    private Image OneImage = safeLoadImage("./images/jungle_walls/BBC2.png");
    private Image TwoImage = safeLoadImage("./images/jungle_walls/BBC.png");
    private Image ThreeImage = safeLoadImage("./images/jungle_walls/BCR.png");
    private Image FourImage = safeLoadImage("./images/jungle_walls/BCL.png");
    private Image FiveImage = safeLoadImage("./images/jungle_walls/TCL1.png");
    private Image SixImage = safeLoadImage("./images/jungle_walls/TCR1.png");
    private Image SevenImage = safeLoadImage("./images/jungle_walls/TCR.png");
    private Image EightImage = safeLoadImage("./images/jungle_walls/BBC.png");
    private Image NineImage = safeLoadImage("./images/jungle_walls/BBC2.png");
    private Image jungleBannerImage;
    private Image jungleBottomBanner;
    private Image jungleHeart;

    int scaredTime = 0;
    int AStarResetInterval = 0;
    int AStarInterval = 300;
    int freezeTime = 0;
    int speedTime = 0;
    int revealTime = 0;
    int proximityRevealInterval = 40;
    int slowTime = 0;
    int normalSpeed = tileSize / 4;
    int invincibilityTimer = 0;
    int speed = normalSpeed;
    int magnetRadius = 0;
    int shieldNumber = 0;
    int additionalPelletTime = 0;
    int additionalDetectionRadius = 0;
    int normalGhostSpeed = tileSize / 4;
    int roundDelayTime = 140;
    int round = 1;
    Rectangle tab1Bounds;
    Rectangle tab2Bounds;
    Rectangle tab3Bounds;

    PixelButton restartButton;
    PixelButton menuButton;
    PixelButton mapCompleteMenuButton;

    private App app;

    public PacManJungle(App app) {
        buffs = new Buff[] { fasterPacmanBuff, dumberGhostsBuff, slowerGhostsBuff, betterPelletsBuff, biggerRadarBuff,
                shieldBuff, extraLifeBuff, scoreMultiplierBuff, biggerReachBuff };
        pellets = new String[] { "freeze", "speed", "classic", "slow" };
        jungleHeart = new ImageIcon(getClass().getResource("./images/jungleHeart.png")).getImage();
        jungleBannerImage = new ImageIcon(getClass().getResource("./images/candyBanner.png")).getImage(); // change this
                                                                                                          // one to
                                                                                                          // jungle
                                                                                                          // theme
        jungleBottomBanner = new ImageIcon(getClass().getResource("./images/candyBottomBanner.png")).getImage(); // change
                                                                                                                 // this
                                                                                                                 // one
                                                                                                                 // to
                                                                                                                 // jungle
                                                                                                                 // theme
        this.app = app;
        MouseHandler handler = new MouseHandler();
        this.addMouseListener(handler);
        this.addMouseMotionListener(handler);
        // Create a "Restart" button centered on screen
        // Assuming you have 'boardWidth' and 'boardHeight'
        int buttonWidth = 80;
        int buttonHeight = 30;
        int centerX = (boardWidth - buttonWidth) / 2;
        exitYesButton = new PixelButton("YES", centerX - 50, boardHeight / 2 + 20, buttonWidth, buttonHeight,
                FontLoader.pixelFont.deriveFont(10f));
        exitNoButton = new PixelButton("NO", centerX + 50, boardHeight / 2 + 20, buttonWidth, buttonHeight,
                FontLoader.pixelFont.deriveFont(10f));

        // Place it slightly below the text box
        restartButton = new PixelButton("RETRY", centerX - 60, boardHeight / 2 + 20, buttonWidth, buttonHeight,
                FontLoader.pixelFont.deriveFont(10f));
        menuButton = new PixelButton("MENU", centerX + 60, boardHeight / 2 + 20, buttonWidth, buttonHeight,
                FontLoader.pixelFont.deriveFont(10f));
        mapCompleteMenuButton = new PixelButton("MENU", centerX, boardHeight / 2 + 50, buttonWidth, buttonHeight,
                FontLoader.pixelFont.deriveFont(10f));
        FontLoader.loadFont();
        setPreferredSize(new Dimension(boardWidth, boardHeight));
        setBackground(Color.BLACK);
        addKeyListener(this);
        setFocusable(true);

        whiteGhost = new ImageIcon(getClass().getResource("./images/whiteGhost.png")).getImage();
        foodImage = new ImageIcon(getClass().getResource("./images/pellet.png")).getImage();
        wallImage = new ImageIcon(getClass().getResource("./images/jungleWall1.png")).getImage();
        wallImageY = new ImageIcon(getClass().getResource("./images/jungleWall2.png")).getImage();
        wallImageV = new ImageIcon(getClass().getResource("./images/jungleVerticalWall.png")).getImage();
        stoneWallImage = safeLoadImage("./images/stoneWall.png");
        if (stoneWallImage == null)
            stoneWallImage = wallImage;
        mayanTileUnpressed = safeLoadImage("./images/mayan_tile.png");
        if (mayanTileUnpressed == null)
            mayanTileUnpressed = floorImage;
        mayanTilePressed = safeLoadImage("./images/mayan_tile_pressed.png");
        if (mayanTilePressed == null)
            mayanTilePressed = floorImage;
        puzzlePieceImage = safeLoadImage("./images/totem.png");
        if (puzzlePieceImage == null)
            puzzlePieceImage = foodImage;

        floorImage = new ImageIcon(getClass().getResource("./images/jungle_tile.png")).getImage();
        // Default ghost images for initial loadMap() call (before animation loop runs)
        cyanGhostImage = safeLoadImage("./images/jungle_cyan_right-1.png");
        pinkGhostImage = safeLoadImage("./images/jungle_pink_right-1.png");
        orangeGhostImage = safeLoadImage("./images/jungle_orange_right-1.png");
        redGhostImage = safeLoadImage("./images/jungle_red_right-1.png");

        for (int i = 0; i < 6; i++) {
            pacmanRightImages[i] = new ImageIcon(
                    getClass().getResource("./images/PacManJungleRight" + (i) + ".png")).getImage();
            pacmanLeftImages[i] = new ImageIcon(getClass().getResource("./images/PacManJungleLeft" + (i) + ".png"))
                    .getImage();
            pacmanUpImages[i] = new ImageIcon(getClass().getResource("./images/PacManJungleUp" + (i) + ".png"))
                    .getImage();
            if (i < 4) {
                pacmanDownImages[i] = new ImageIcon(
                        getClass().getResource("./images/PacManJungleDown" + (i) + ".png")).getImage();

                // ── Base sprites (jungle versions) ──────────────────────────
                cyanDownImages[i] = safeLoadImage("./images/jungle_cyan_down-" + (i + 1) + ".png");
                cyanLeftImages[i] = safeLoadImage("./images/jungle_cyan_left-" + (i + 1) + ".png");
                cyanUpImages[i] = safeLoadImage("./images/jungle_cyan_up-" + (i + 1) + ".png");
                cyanRightImages[i] = safeLoadImage("./images/jungle_cyan_right-" + (i + 1) + ".png");

                orangeDownImages[i] = safeLoadImage("./images/jungle_orange_down-" + (i + 1) + ".png");
                orangeLeftImages[i] = safeLoadImage("./images/jungle_orange_left-" + (i + 1) + ".png");
                orangeUpImages[i] = safeLoadImage("./images/jungle_orange_up-" + (i + 1) + ".png");
                orangeRightImages[i] = safeLoadImage("./images/jungle_orange_right-" + (i + 1) + ".png");

                pinkDownImages[i] = safeLoadImage("./images/jungle_pink_down-" + (i + 1) + ".png");
                pinkLeftImages[i] = safeLoadImage("./images/jungle_pink_left-" + (i + 1) + ".png");
                pinkUpImages[i] = safeLoadImage("./images/jungle_pink_up-" + (i + 1) + ".png");
                pinkRightImages[i] = safeLoadImage("./images/jungle_pink_right-" + (i + 1) + ".png");

                redDownImages[i] = safeLoadImage("./images/jungle_red_down-" + (i + 1) + ".png");
                redLeftImages[i] = safeLoadImage("./images/jungle_red_left-" + (i + 1) + ".png");
                redUpImages[i] = safeLoadImage("./images/jungle_red_up-" + (i + 1) + ".png");
                redRightImages[i] = safeLoadImage("./images/jungle_red_right-" + (i + 1) + ".png");

                // ── Scared sprites (4 frames) ──────────────────────────────────
                cyanScaredDownImages[i] = safeLoadImage("./images/scared_jungle_cyan_down-" + (i + 1) + ".png");
                cyanScaredLeftImages[i] = safeLoadImage("./images/scared_jungle_cyan_left-" + (i + 1) + ".png");
                cyanScaredUpImages[i] = safeLoadImage("./images/scared_jungle_cyan_up-" + (i + 1) + ".png");
                cyanScaredRightImages[i] = safeLoadImage("./images/scared_jungle_cyan_right-" + (i + 1) + ".png");

                orangeScaredDownImages[i] = safeLoadImage("./images/scared_jungle_orange_down-" + (i + 1) + ".png");
                orangeScaredLeftImages[i] = safeLoadImage("./images/scared_jungle_orange_left-" + (i + 1) + ".png");
                orangeScaredUpImages[i] = safeLoadImage("./images/scared_jungle_orange_up-" + (i + 1) + ".png");
                orangeScaredRightImages[i] = safeLoadImage("./images/scared_jungle_orange_right-" + (i + 1) + ".png");

                pinkScaredDownImages[i] = safeLoadImage("./images/scared_jungle_pink_down-" + (i + 1) + ".png");
                pinkScaredLeftImages[i] = safeLoadImage("./images/scared_jungle_pink_left-" + (i + 1) + ".png");
                pinkScaredUpImages[i] = safeLoadImage("./images/scared_jungle_pink_up-" + (i + 1) + ".png");
                pinkScaredRightImages[i] = safeLoadImage("./images/scared_jungle_pink_right-" + (i + 1) + ".png");

                redScaredDownImages[i] = safeLoadImage("./images/scared_jungle_red_down-" + (i + 1) + ".png");
                redScaredLeftImages[i] = safeLoadImage("./images/scared_jungle_red_left-" + (i + 1) + ".png");
                redScaredUpImages[i] = safeLoadImage("./images/scared_jungle_red_up-" + (i + 1) + ".png");
                redScaredRightImages[i] = safeLoadImage("./images/scared_jungle_red_right-" + (i + 1) + ".png");

                // ── Freeze sprites (2 frames only — guard i < 2) ───────────────
                if (i < 2) {
                    cyanFreezeDownImages[i] = safeLoadImage(
                            "./images/freeze_jungle_cyan_ghost_down-" + (i + 1) + ".png");
                    cyanFreezeLeftImages[i] = safeLoadImage(
                            "./images/freeze_jungle_cyan_ghost_left-" + (i + 1) + ".png");
                    cyanFreezeUpImages[i] = safeLoadImage("./images/freeze_jungle_cyan_ghost_up-" + (i + 1) + ".png");
                    cyanFreezeRightImages[i] = safeLoadImage(
                            "./images/freeze_jungle_cyan_ghost_right-" + (i + 1) + ".png");

                    orangeFreezeDownImages[i] = safeLoadImage(
                            "./images/freeze_jungle_orange_ghost_down-" + (i + 1) + ".png");
                    orangeFreezeLeftImages[i] = safeLoadImage(
                            "./images/freeze_jungle_orange_ghost_left-" + (i + 1) + ".png");
                    orangeFreezeUpImages[i] = safeLoadImage(
                            "./images/freeze_jungle_orange_ghost_up-" + (i + 1) + ".png");
                    orangeFreezeRightImages[i] = safeLoadImage(
                            "./images/freeze_jungle_orange_ghost_right-" + (i + 1) + ".png");

                    pinkFreezeDownImages[i] = safeLoadImage(
                            "./images/freeze_jungle_pink_ghost_down-" + (i + 1) + ".png");
                    pinkFreezeLeftImages[i] = safeLoadImage(
                            "./images/freeze_jungle_pink_ghost_left-" + (i + 1) + ".png");
                    pinkFreezeUpImages[i] = safeLoadImage("./images/freeze_jungle_pink_ghost_up-" + (i + 1) + ".png");
                    pinkFreezeRightImages[i] = safeLoadImage(
                            "./images/freeze_jungle_pink_ghost_right-" + (i + 1) + ".png");

                    // RED has no freeze DOWN sprite — reuse LEFT frames
                    redFreezeDownImages[i] = safeLoadImage("./images/freeze_jungle_red_ghost_down-" + (i + 1) + ".png");
                    redFreezeLeftImages[i] = safeLoadImage("./images/freeze_jungle_red_ghost_left-" + (i + 1) + ".png");
                    redFreezeUpImages[i] = safeLoadImage("./images/freeze_jungle_red_ghost_up-" + (i + 1) + ".png");
                    redFreezeRightImages[i] = safeLoadImage(
                            "./images/freeze_jungle_red_ghost_right-" + (i + 1) + ".png");
                }
            }
        }

        loadMap();
        for (Block ghost : ghosts) {
            char newDirection = getNewRandomDirection(ghost);
            if (!eatGhostState && !freezeState && !slowState) {
                ghost.updateDirection(newDirection);
            }
        }

        gameLoop = new Timer(50, this);
        gameLoop.start();
        continueToNextRound();

    }

    private char getNewRandomDirection(Block ghost) {
        java.util.List<Character> validMoves = new java.util.ArrayList<>();
        for (char dir : directions) {
            // Don't immediately reverse direction (optional, looks smoother)
            if (dir == 'U' && ghost.direction == 'D')
                continue;
            if (dir == 'D' && ghost.direction == 'U')
                continue;
            if (dir == 'L' && ghost.direction == 'R')
                continue;
            if (dir == 'R' && ghost.direction == 'L')
                continue;

            // check where this direction leads
            int nextX = ghost.x;
            int nextY = ghost.y;
            if (dir == 'U')
                nextY -= tileSize / 4;
            if (dir == 'D')
                nextY += tileSize / 4;
            if (dir == 'L')
                nextX -= tileSize / 4;
            if (dir == 'R')
                nextX += tileSize / 4;

            for (Block wall : walls) {

            }
            if (!checkWallCollision(nextX, nextY) && !checkGhostCollision(ghost, nextX, nextY)) {
                validMoves.add(dir);
            }
        }

        // If dead end, we MUST reverse
        if (validMoves.isEmpty()) {
            if (ghost.direction == 'U')
                return 'D';
            if (ghost.direction == 'D')
                return 'U';
            if (ghost.direction == 'L')
                return 'R';
            if (ghost.direction == 'R')
                return 'L';
        }

        // Pick a random VALID move
        return validMoves.get(random.nextInt(validMoves.size()));
    }

    public void loadMap() {
        walls = new HashSet<Block>();
        foods = new HashSet<Block>();
        ghosts = new HashSet<Block>();
        floors = new HashSet<Block>();
        gates = new HashSet<Block>();
        pressurePlates = new HashSet<Block>();
        puzzlePieces = new HashSet<Block>();
        gateOpenTimer = 0;
        pacmanOnPlate = false; // FIX: reset edge-detection state whenever map reloads
        if (round == 2) {
            AStarInterval = 600;
        } else if (round == 3) {
            AStarInterval = 400;
        } else if (round >= 4) {
            AStarInterval = 200;
        }

        for (int r = 0; r < rowCount; r++) {
            for (int c = 0; c < columnCount; c++) {
                String row = tileMap[r];
                char tileMapChar = row.charAt(c);

                int x = c * tileSize;
                int y = r * tileSize;

                Block floorTile = new Block("floorTile", floorImage, x, y, tileSize, tileSize);
                floors.add(floorTile);

                if ("TLIHKFVGANWMQJUXxZY123456789".indexOf(tileMapChar) >= 0) {
                    Image img = getCharWallImage(tileMapChar);
                    walls.add(new Block("wall", img, x, y, tileSize, tileSize));
                } else if (tileMapChar == 'S') {
                    // Blocked gate: uses stoneWall.png, solid wall until pressure plate triggered
                    Block gate = new Block("gate", stoneWallImage, x, y, tileSize, tileSize);
                    gates.add(gate);
                    walls.add(gate);
                } else if (tileMapChar == 't') {
                    // Mayan pressure plate: walkable, switches image when active
                    Block plate = new Block("pressurePlate", mayanTileUnpressed, x, y, tileSize, tileSize);
                    pressurePlates.add(plate);
                } else if (tileMapChar == 'b') {
                    Block ghost = new Block("cyanGhost", cyanGhostImage, x, y, tileSize, tileSize);
                    ghosts.add(ghost);
                } else if (tileMapChar == 'o') {
                    Block ghost = new Block("orangeGhost", orangeGhostImage, x, y, tileSize, tileSize);
                    ghosts.add(ghost);
                } else if (tileMapChar == 'p') {
                    Block ghost = new Block("pinkGhost", pinkGhostImage, x, y, tileSize, tileSize);
                    ghosts.add(ghost);
                } else if (tileMapChar == 'r') {
                    Block ghost = new Block("redGhost", redGhostImage, x, y, tileSize, tileSize);
                    ghosts.add(ghost);
                } else if (tileMapChar == 'P') {
                    pacman = new Block("pacman", pacmanRightImages[0], x, y, tileSize, tileSize);
                    pacmanCover = new Block("pacmanCover", pacmanRightImages[0], x - 12, y - 9, 50, 50);
                } else if (tileMapChar == ' ') {
                    if (c > 0 && c < columnCount - 1) {
                        Block food = new Block("food", foodImage, x + 14, y + 14, 4, 4);
                        foods.add(food);
                    }
                } else if (tileMapChar == 's') {
                    int pelletTypeNum = random.nextInt(pellets.length);
                    String pelletType = pellets[pelletTypeNum];
                    Image pelletImage = pelletImages[pelletTypeNum];
                    Block food = new Block(pelletType, pelletImage, x + 8, y + 8, 16, 16);
                    foods.add(food);
                } else if (tileMapChar == 'c') {
                    // Fixed totem (puzzle piece) spawn point
                    Block piece = new Block("puzzlePiece", puzzlePieceImage, x + 8, y + 8, 16, 16);
                    puzzlePieces.add(piece);
                }
            }
        }
    }

    private Image getCharWallImage(char c) {
        Image img = null;
        switch (c) {
            case 'T' -> img = TImage;
            case 'H' -> img = HImage;
            case 'K' -> img = KImage;
            case 'F' -> img = FImage;
            case 'V' -> img = VImage;
            case 'G' -> img = GImage;
            case 'L' -> img = LImage;
            case 'A' -> img = AImage;
            case 'M' -> img = MImage;
            case 'J' -> img = JImage;
            case 'I' -> img = IImage;
            case 'N' -> img = NImage;
            case 'W' -> img = WImage;
            case 'Q' -> img = QImage;
            case 'U' -> img = UImage;
            case 'X' -> img = XImage;
            case 'Z' -> img = ZImage;
            case 'Y' -> img = YImage;
            case '1' -> img = OneImage;
            case '2' -> img = TwoImage;
            case '3' -> img = ThreeImage;
            case '4' -> img = FourImage;
            case '5' -> img = FiveImage;
            case '6' -> img = SixImage;
            case '7' -> img = SevenImage;
            case '8' -> img = EightImage;
            case '9' -> img = NineImage;
        }
        return (img != null) ? img : wallImage;
    }

    public void drawPromptBox(Graphics g, String message, int x, int y, int width, int height) {
        Graphics2D g2d = (Graphics2D) g;

        g2d.setColor(new Color(0, 0, 0, 100));
        g2d.fillRoundRect(x + 5, y + 5, width, height, 20, 20);

        g2d.setColor(new Color(45, 25, 20, 230));
        g2d.fillRoundRect(x, y, width, height, 20, 20);

        g2d.setStroke(new BasicStroke(4));
        g2d.setColor(new Color(255, 150, 200));
        g2d.drawRoundRect(x, y, width, height, 20, 20);

        // 4. Draw the Text
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Monospaced", Font.BOLD, 18));

        // Center the text inside the box
        FontMetrics fm = g2d.getFontMetrics();
        int textX = x + (width - fm.stringWidth(message)) / 2;
        int textY = y + (height - fm.getHeight()) / 2 + fm.getAscent();

        g2d.drawString(message, textX, textY);

        g2d.drawImage(pacmanRightImage, x + 10, y + (height / 2) - 15, 30, 30, null);
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (FontLoader.pixelFont != null) {
            g.setFont(FontLoader.pixelFont.deriveFont(12f));
        }

        Graphics2D g2d = (Graphics2D) g;
        Area darkness = new Area(new Rectangle2D.Double(0, 0, getWidth(), getHeight()));
        draw(g);
        if (pacman == null)
            return;
        int radius = 100; // The radius in pixels (not tiles!)
        double x = pacman.x - radius + 10;
        double y = pacman.y - radius + 15;

        Shape lightCircle = new Ellipse2D.Double(x, y, radius * 2, radius * 2);
        Area light = new Area(lightCircle);

        darkness.subtract(light);

        if (!revealState && round >= 4) {
            int currentTintAlpha = 80;
            int currentDarkAlpha = 255;
            float fadeProgress = 1.0f;

            // If transitioning to Round 4, calculate fade-in based on roundDelayTime (140
            // down to 0)
            if (inRoundTransition && round == 4) {
                fadeProgress = (140f - roundDelayTime) / 140f;
                currentTintAlpha = (int) (80 * fadeProgress);
                currentDarkAlpha = (int) (255 * fadeProgress);
            }

            // 1. Draw a global "night tint" to dim and cool down the bright colors
            g2d.setColor(new Color(15, 15, 50, currentTintAlpha));
            g2d.fillRect(0, 0, boardWidth, boardHeight);

            // 2. Draw the pitch-black darkness outside the circle
            g2d.setColor(new Color(0, 0, 0, currentDarkAlpha));
            g2d.fill(darkness);

            g2d.setStroke(new BasicStroke(2));
            for (Ripple r : ripples) {
                // Also smoothly fade the ripples so they don't pop brightly over the fading
                // dark
                int adjustedAlpha = (int) (r.alpha * fadeProgress);
                g2d.setColor(new Color(0, 255, 255, adjustedAlpha));
                g2d.drawOval(r.x - r.currentRadius, r.y - r.currentRadius, r.currentRadius * 2, r.currentRadius * 2);
            }
            g2d.setStroke(new BasicStroke(1));

            for (Block ghost : ghosts) {
                // Distance to Pacman just to check if it is outside the standard 100px light
                // circle
                double distToPacman = Math.sqrt(
                        Math.pow((ghost.x + ghost.width / 2) - (pacman.x + pacman.width / 2), 2) +
                                Math.pow((ghost.y + ghost.height / 2) - (pacman.y + pacman.height / 2), 2));

                if (distToPacman > 100) {
                    for (Ripple r : ripples) {
                        double distToRipple = Math.sqrt(
                                Math.pow((ghost.x + ghost.width / 2) - r.x, 2) +
                                        Math.pow((ghost.y + ghost.height / 2) - r.y, 2));

                        if (r.currentRadius >= distToRipple && r.currentRadius <= distToRipple + 25) {
                            if (fadeProgress < 1.0f) {
                                Composite original = g2d.getComposite();
                                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeProgress));
                                drawGhost(g, ghost, whiteGhost);
                                g2d.setComposite(original);
                            } else {
                                drawGhost(g, ghost, whiteGhost);
                            }
                            break;
                        }
                    }
                }
            }
        }

        if (mapComplete) {
            int boxWidth = 400;
            int boxHeight = 200;
            int boxX = (boardWidth - boxWidth) / 2;
            int boxY = (boardHeight - boxHeight) / 2;
            drawPromptBox(g, "", boxX, boxY, boxWidth, boxHeight);
            String mainText = "Map Complete!";
            g.setColor(Color.YELLOW);
            g.setFont(FontLoader.pixelFont != null ? FontLoader.pixelFont.deriveFont(20f)
                    : new Font("Monospaced", Font.BOLD, 20));
            g.drawString(mainText, boxX + (boxWidth - g.getFontMetrics().stringWidth(mainText)) / 2, boxY + 60);
            String scoreText = "Score: " + score;
            g.setColor(Color.WHITE);
            g.setFont(FontLoader.pixelFont != null ? FontLoader.pixelFont.deriveFont(14f)
                    : new Font("Monospaced", Font.BOLD, 14));
            g.drawString(scoreText, boxX + (boxWidth - g.getFontMetrics().stringWidth(scoreText)) / 2, boxY + 95);
            String subtext = "Next map unlocked!";
            g.setFont(FontLoader.pixelFont != null ? FontLoader.pixelFont.deriveFont(10f)
                    : new Font("Monospaced", Font.BOLD, 10));
            g.drawString(subtext, boxX + (boxWidth - g.getFontMetrics().stringWidth(subtext)) / 2, boxY + 120);
            mapCompleteMenuButton.draw(g);
        }

        if (gameOver) {
            Graphics2D g2 = (Graphics2D) g;
            java.awt.Composite originalComposite = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
            int boxX = boardWidth / 2 - 250;
            int boxY = boardHeight / 2 - 103;
            int shadowOffset = 3; // Shift it down-right by 10 pixels

            // 2. Draw the Shadow Image FIRST (offset slightly)
            // Make sure you loaded 'textBoxShadowImage' just like you loaded 'textBoxImage'
            g.drawImage(textBoxShadow, boxX + shadowOffset, boxY + shadowOffset, 500, 205, null);
            g2.setComposite(originalComposite);
            g.drawImage(textBoxImage, boardWidth / 2 - 250, boardHeight / 2 - 103, 500, 205, null);

            g.setColor(new Color(0, 0, 0, 128));
            String message = "Game Over: " + String.valueOf(score);
            g.drawString(message, boardWidth / 2 - (g.getFontMetrics().stringWidth(message) / 2) + 3,
                    boardHeight / 2 - 5);
            String message2 = "Continue ?";
            g.drawString(message2, boardWidth / 2 - (g.getFontMetrics().stringWidth(message2) / 2) + 3,
                    boardHeight / 2 + 15);
            g.setColor(Color.WHITE);
            g.drawString(message2, boardWidth / 2 - (g.getFontMetrics().stringWidth(message2) / 2),
                    boardHeight / 2 + 14);
            g.drawString(message, boardWidth / 2 - (g.getFontMetrics().stringWidth(message) / 2), boardHeight / 2 - 6);
            restartButton.draw(g);
            menuButton.draw(g);

            activatePowerUp("reveal");
            revealState = true;

        }

        int heartSize = 30;
        int spacing = 5;
        int startX = 20;
        int startY = 10;

        if (inBuffSelection && !buffSelectionDone) {
            int tabWidth = boardWidth / 4 + 20;
            int padding = tabWidth / 5;
            int tabHeight = boardHeight * 3 / 4;
            int tabY = (boardHeight - tabHeight) / 2;

            tab1Bounds = new Rectangle(boardWidth / 16, tabY, tabWidth, tabHeight);
            tab2Bounds = new Rectangle(boardWidth / 8 + tabWidth - 20, tabY, tabWidth, tabHeight);
            tab3Bounds = new Rectangle(boardWidth - boardWidth / 16 - tabWidth + 20, tabY, tabWidth, tabHeight);
            int silhouetteOffsetX = 4;

            // 1. Darken the background
            g2d.setColor(new Color(0, 0, 0, 100));
            g2d.fillRect(0, 0, boardWidth, boardHeight);

            java.awt.geom.AffineTransform originalTransform = g2d.getTransform();
            double scaleFactor = 1.05; // Increases size by 5%

            if (hoverTab == 0) {
                double centerX = tab1Bounds.x + tab1Bounds.width / 2.0;
                double centerY = tab1Bounds.y + tab1Bounds.height / 2.0;
                g2d.translate(centerX, centerY);
                g2d.scale(scaleFactor, scaleFactor);
                g2d.translate(-centerX, -centerY);
            }
            g2d.drawImage(tabletImage, tab1Bounds.x, tab1Bounds.y, tab1Bounds.width, tab1Bounds.height, null);
            g2d.drawImage(generateSilhouette(randomBuffSelection[0].buffImage, Color.BLACK),
                    boardWidth / 16 + tabWidth / 2 - 75 + silhouetteOffsetX, tabY + 80, 150, 150, null);
            g2d.drawImage(randomBuffSelection[0].buffImage, boardWidth / 16 + tabWidth / 2 - 75, tabY + 80, 150, 150,
                    null);
            g2d.setColor(Color.WHITE);
            drawCenteredWrappedString(g2d, randomBuffSelection[0].description, boardWidth / 16, tabWidth,
                    tabY + 80 + 150 + 20);

            g2d.setTransform(originalTransform);

            if (hoverTab == 1) {
                double centerX = tab2Bounds.x + tab2Bounds.width / 2.0;
                double centerY = tab2Bounds.y + tab2Bounds.height / 2.0;
                g2d.translate(centerX, centerY);
                g2d.scale(scaleFactor, scaleFactor);
                g2d.translate(-centerX, -centerY);
            }
            g2d.drawImage(tabletImage, tab2Bounds.x, tab2Bounds.y, tab2Bounds.width, tab2Bounds.height, null);
            g2d.drawImage(generateSilhouette(randomBuffSelection[1].buffImage, Color.BLACK),
                    boardWidth / 8 + tabWidth - 20 + tabWidth / 2 - 75 + silhouetteOffsetX, tabY + 80, 150, 150, null);
            g2d.drawImage(randomBuffSelection[1].buffImage, boardWidth / 8 + tabWidth - 20 + tabWidth / 2 - 75,
                    tabY + 80, 150, 150, null);
            g2d.setColor(Color.WHITE);
            drawCenteredWrappedString(g2d, randomBuffSelection[1].description, boardWidth / 8 + tabWidth - 20, tabWidth,
                    tabY + 80 + 150 + 20);

            g2d.setTransform(originalTransform);

            if (hoverTab == 2) {
                double centerX = tab3Bounds.x + tab3Bounds.width / 2.0;
                double centerY = tab3Bounds.y + tab3Bounds.height / 2.0;
                g2d.translate(centerX, centerY);
                g2d.scale(scaleFactor, scaleFactor);
                g2d.translate(-centerX, -centerY);
            }
            g2d.drawImage(tabletImage, tab3Bounds.x, tab3Bounds.y, tab3Bounds.width, tab3Bounds.height, null);
            g2d.drawImage(generateSilhouette(randomBuffSelection[2].buffImage, Color.BLACK),
                    boardWidth - boardWidth / 16 - tabWidth + 20 + tabWidth / 2 - 75 + silhouetteOffsetX, tabY + 80,
                    150, 150, null);
            g2d.drawImage(randomBuffSelection[2].buffImage,
                    boardWidth - boardWidth / 16 - tabWidth + 20 + tabWidth / 2 - 75, tabY + 80, 150, 150, null);
            g2d.setColor(Color.WHITE);
            drawCenteredWrappedString(g2d, randomBuffSelection[2].description,
                    boardWidth - boardWidth / 16 - tabWidth + 20, tabWidth, tabY + 80 + 150 + 20);

            g2d.setTransform(originalTransform);
        }

        if (inRoundTransition) {
            String roundMessage = "";
            if (roundDelayTime > 120)
                roundMessage = "Round " + round;
            else if (roundDelayTime > 100)
                roundMessage = "Ready";
            else if (roundDelayTime > 80)
                roundMessage = "5";
            else if (roundDelayTime > 60)
                roundMessage = "4";
            else if (roundDelayTime > 40)
                roundMessage = "3";
            else if (roundDelayTime > 20)
                roundMessage = "2";
            else if (roundDelayTime > 0)
                roundMessage = "Go!";
            g.setColor(new Color(0, 0, 0, 128));
            g.setFont(FontLoader.pixelFont.deriveFont(40f));
            g.drawString(roundMessage, boardWidth / 2 - (g.getFontMetrics().stringWidth(roundMessage) / 2) + 3,
                    boardHeight / 2 + 3);
            g.setColor(Color.WHITE);
            g.setFont(FontLoader.pixelFont.deriveFont(40f));
            g.drawString(roundMessage, boardWidth / 2 - (g.getFontMetrics().stringWidth(roundMessage) / 2),
                    boardHeight / 2);
        }
        if (showExitPrompt) {
            int boxWidth = 400;
            int boxHeight = 200;
            int boxX = (boardWidth - boxWidth) / 2;
            int boxY = (boardHeight - boxHeight) / 2;

            drawPromptBox(g, "", boxX, boxY, boxWidth, boxHeight);

            String mainText = "Return to map selection?";
            g.setColor(Color.WHITE);
            g.setFont(FontLoader.pixelFont != null ? FontLoader.pixelFont.deriveFont(14f)
                    : new Font("Monospaced", Font.BOLD, 14));
            g.drawString(mainText, boxX + (boxWidth - g.getFontMetrics().stringWidth(mainText)) / 2, boxY + 70);

            exitYesButton.draw(g);
            exitNoButton.draw(g);
        }

    }

    public void drawCenteredWrappedString(Graphics g, String text, int tabletX, int tabletWidth, int startY) {
        FontMetrics fm = g.getFontMetrics();
        int padding = 30; // Increase this to keep text further from the edges
        int usableWidth = tabletWidth - (padding * 2);

        int lineHeight = fm.getHeight();
        String[] words = text.split(" ");
        StringBuilder currentLine = new StringBuilder();
        int currentY = startY;

        for (String word : words) {
            // Measure if the next word fits within the USABLE width
            if (fm.stringWidth(currentLine.toString() + word) < usableWidth) {
                currentLine.append(word).append(" ");
            } else {
                // Center the completed line within the tablet
                int lineWidth = fm.stringWidth(currentLine.toString().trim());
                int x = tabletX + (tabletWidth - lineWidth) / 2;
                g.drawString(currentLine.toString().trim(), x, currentY);

                currentLine = new StringBuilder(word).append(" ");
                currentY += lineHeight;
            }
        }
        // Draw the final line
        int lineWidth = fm.stringWidth(currentLine.toString().trim());
        int x = tabletX + (tabletWidth - lineWidth) / 2;
        g.drawString(currentLine.toString().trim(), x, currentY);
    }

    // Per-ghost padding to normalise visual size. Tune values per ghost.
    private int ghostPad(Block ghost) {
        return switch (ghost.name) {
            case "cyanGhost" -> 0;
            case "pinkGhost" -> 0;
            case "orangeGhost" -> 3;
            case "redGhost" -> 0;
            default -> 0;
        };
    }

    private void drawGhost(Graphics g, Block ghost, Image img) {
        int pad = ghostPad(ghost);
        g.drawImage(img,
                ghost.x - pad, ghost.y - pad,
                ghost.width + pad * 2,
                ghost.height + pad * 2,
                null);
    }

    public void draw(Graphics g) {
        for (Block floor : floors) {
            g.drawImage(floor.image, floor.x, floor.y, floor.width, floor.height, null);
        }

        // ── Mayan pressure plates ─────────────────────────────────────────────
        for (Block plate : pressurePlates) {
            boolean active = gateOpenTimer > 0;
            // Swap sprite: pressed vs unpressed
            Image tileImg = active ? mayanTilePressed : mayanTileUnpressed;
            g.drawImage(tileImg, plate.x, plate.y, plate.width, plate.height, null);
            // Pulsing green border while active to signal gates are open
            if (active) {
                Graphics2D g2dP = (Graphics2D) g;
                int pulse = (int) (80 + 60 * Math.abs(Math.sin(frameCount * 0.15)));
                g2dP.setColor(new Color(50, 255, 80, pulse));
                g2dP.setStroke(new BasicStroke(2));
                g2dP.drawRect(plate.x + 1, plate.y + 1, plate.width - 2, plate.height - 2);
                g2dP.setStroke(new BasicStroke(1));
            }
        }

        for (Block food : foods) {
            if (food.outlineImage != null) {
                g.drawImage(food.outlineImage, food.x - 1, food.y, food.width, food.height, null); // Left
                g.drawImage(food.outlineImage, food.x + 1, food.y, food.width, food.height, null); // Right
                g.drawImage(food.outlineImage, food.x, food.y - 1, food.width, food.height, null); // Up
                g.drawImage(food.outlineImage, food.x, food.y + 1, food.width, food.height, null); // Down
            }
            g.setColor(Color.WHITE);
            g.drawImage(food.image, food.x, food.y, food.width, food.height, null);
        }

        // ── Totem puzzle pieces with pulsing gold glow ───────────────────────
        for (Block piece : puzzlePieces) {
            Graphics2D g2dPiece = (Graphics2D) g;
            int glow = (int) (100 + 80 * Math.abs(Math.sin(frameCount * 0.1)));
            g2dPiece.setColor(new Color(255, 215, 0, glow));
            g2dPiece.fillOval(piece.x - 3, piece.y - 3, piece.width + 6, piece.height + 6);
            g.drawImage(piece.image, piece.x, piece.y, piece.width, piece.height, null);
        }

        // ── Character shadows ─────────────────────────────────────────────────
        Graphics2D g2d = (Graphics2D) g;
        g2d.setColor(new Color(0, 0, 0, 100));
        if (pacman != null) {
            g2d.fillOval(pacman.x + 4, pacman.y + pacman.height - 6, pacman.width - 8, 12);
        }
        for (Block ghost : ghosts) {
            int pad = ghostPad(ghost);
            g2d.fillOval(ghost.x - pad + 4, ghost.y + ghost.height + pad - 6,
                    ghost.width + pad * 2 - 8, 12);
        }

        for (Block ghost : ghosts) {
            drawGhost(g, ghost, ghost.image);
        }

        // ── Wall shadows (skip open gates) ────────────────────────────────────
        for (Block wall : walls) {
            if (wall.name.equals("gate") && gateOpenTimer > 0)
                continue;
            if (wall.shadowImage != null) {
                g.drawImage(wall.shadowImage, wall.x - 5, wall.y + 5, wall.width, wall.height, null);
            }
        }

        // ── Walls and gates ───────────────────────────────────────────────────
        for (Block wall : walls) {
            if (wall.name.equals("gate")) {
                if (gateOpenTimer > 0) {
                    // Fade gate out while open
                    Graphics2D g2dGate = (Graphics2D) g;
                    Composite origComp = g2dGate.getComposite();
                    float gateAlpha = Math.min(0.35f, gateOpenTimer / (float) getGateDuration() * 0.5f);
                    g2dGate.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, gateAlpha));
                    g.drawImage(wall.image, wall.x, wall.y, wall.width, wall.height, null);
                    g2dGate.setComposite(origComp);
                } else {
                    g.drawImage(wall.image, wall.x, wall.y, wall.width, wall.height, null);
                }
                continue;
            }
            g.drawImage(wall.image, wall.x, wall.y, wall.width, wall.height, null);
        }
        if (invincibilityTimer == 0 || (invincibilityTimer % 8 > 4)) {
            if (pacmanCover != null) {
                g.drawImage(pacmanCover.image, pacmanCover.x, pacmanCover.y, pacmanCover.width, pacmanCover.height,
                        null);
            }
        }
        if (shieldNumber > 0 && pacman != null) {
            int padding = 6;
            int shieldSize = pacman.width + (padding * 2);
            int shieldX = pacman.x - padding;
            int shieldY = pacman.y - padding;

            // 1. FORCE PIXEL ART STYLE: Turn OFF anti-aliasing so the circle gets jagged,
            // retro edges!
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

            // 2. CORE BUBBLE: Flat, semi-transparent cyan tint
            g2d.setColor(new Color(100, 200, 255, 100));
            g2d.fillOval(shieldX, shieldY, shieldSize, shieldSize);

            // 3. CHUNKY OUTLINE: A thick, jagged border
            g2d.setColor(new Color(100, 255, 255, 220));
            g2d.setStroke(new BasicStroke(2f)); // 2 pixels thick for that retro chunkiness
            g2d.drawOval(shieldX, shieldY, shieldSize, shieldSize);

            // 4. PIXEL ART REFLECTION: Explicit blocks instead of a smooth gradient
            g2d.setColor(new Color(255, 255, 255, 220));
            // Top-left main highlight cluster
            g2d.fillRect(shieldX + 8, shieldY + 6, 10, 4); // Top block
            g2d.fillRect(shieldX + 6, shieldY + 8, 4, 8); // Side block
            // A single standalone "pixel" sparkle nearby
            g2d.fillRect(shieldX + 22, shieldY + 4, 4, 4);

            // 5. ANIMATED ENERGY PIXELS: Blinking squares that shift around the shield
            g2d.setColor(new Color(200, 255, 255, 255));
            int step = (frameCount / 4) % 4; // Changes every 4 frames
            if (step == 0) {
                g2d.fillRect(shieldX + 6, shieldY + 30, 4, 4); // Bottom left sparkle
            } else if (step == 1) {
                g2d.fillRect(shieldX + 34, shieldY + 16, 4, 4); // Right side sparkle
            } else if (step == 2) {
                g2d.fillRect(shieldX + 24, shieldY + 36, 4, 4); // Bottom center sparkle
            } else {
                g2d.fillRect(shieldX - 2, shieldY + 20, 4, 4); // Left edge sparkle
            }

            // 6. STACK INDICATOR
            if (shieldNumber > 1) {
                g2d.setColor(Color.WHITE);
                if (FontLoader.pixelFont != null) {
                    g2d.setFont(FontLoader.pixelFont.deriveFont(12f));
                } else {
                    g2d.setFont(new Font("Monospaced", Font.BOLD, 12));
                }
                // Add a tiny black shadow behind the text so it pops against the bright shield
                g2d.setColor(Color.BLACK);
                g2d.drawString(String.valueOf(shieldNumber), shieldX + shieldSize - 9, shieldY + 13);
                g2d.setColor(Color.WHITE);
                g2d.drawString(String.valueOf(shieldNumber), shieldX + shieldSize - 10, shieldY + 12);
            }

            // Always reset your stroke back to 1 when done!
            g2d.setStroke(new BasicStroke(1));
        }
    }

    private int frameCount = 0;

    private Image generateSilhouette(Image original, Color color) {
        if (original == null)
            return null;

        int w = original.getWidth(null) > 0 ? original.getWidth(null) : tileSize;
        int h = original.getHeight(null) > 0 ? original.getHeight(null) : tileSize;

        java.awt.image.BufferedImage silhouette = new java.awt.image.BufferedImage(w, h,
                java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = silhouette.createGraphics();

        // 1. Draw the original image
        g2d.drawImage(original, 0, 0, null);

        // 2. Use AlphaComposite to paint over the non-transparent pixels
        g2d.setComposite(AlphaComposite.SrcIn);
        g2d.setColor(color);
        g2d.fillRect(0, 0, w, h);

        g2d.dispose();
        return silhouette;
    }

    private Image generateShadow(Image original) {
        if (original == null)
            return null;

        int w = original.getWidth(null) > 0 ? original.getWidth(null) : tileSize;
        int h = original.getHeight(null) > 0 ? original.getHeight(null) : tileSize;

        java.awt.image.BufferedImage shadow = new java.awt.image.BufferedImage(w, h,
                java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = shadow.createGraphics();

        g2d.drawImage(original, 0, 0, null);

        g2d.setComposite(AlphaComposite.SrcIn);
        g2d.setColor(new Color(0, 0, 0, 100)); // Semi-transparent black

        g2d.fillRect(0, 0, w, h);

        g2d.dispose();
        return shadow;
    }

    public void freezeGame() {
        for (Block ghost : ghosts) {
            ghost.speedX = 0;
            ghost.speedY = 0;
        }
    }

    class Buff {
        String buffName;
        Image buffImage;
        String description;
        int level;

        Buff(String name, Image img, String desc) {
            this.buffName = name;
            this.buffImage = img;
            this.description = desc;
            this.level = 0;
        }
    }

    ArrayList<Buff> currentBuffs = new ArrayList<>();

    Buff[] randomBuffSelection = new Buff[3];

    public void generateBuffSelection() {
        java.util.Arrays.fill(randomBuffSelection, null);
        Buff randomBuff;
        for (int i = 0; i < 3; i++) {
            randomBuff = buffs[random.nextInt(buffs.length)];
            if (containsBuff(randomBuffSelection, randomBuff)) {
                i--;
            } else {
                randomBuffSelection[i] = randomBuff;
            }
        }
    }

    public boolean containsBuff(Buff[] buffArray, Buff buff) {
        for (Buff b : buffArray) {
            if (b != null && b.buffName.equals(buff.buffName)) {
                return true;
            }
        }
        return false;
    }

    public void continueToNextRound() {
        if (round >= 4) {
            buffs = new Buff[] { fasterPacmanBuff, dumberGhostsBuff, slowerGhostsBuff, betterPelletsBuff, shieldBuff,
                    extraLifeBuff, scoreMultiplierBuff, biggerReachBuff };
            pellets = new String[] { "freeze", "speed", "classic", "slow", "reveal" };
        }

        if (!inBuffSelection && !buffSelectionDone && round > 1) {
            generateBuffSelection();
            inBuffSelection = true;
            buffSelectionDone = false;
            return;
        }
        if (!inRoundTransition && !inBuffSelection) {
            inRoundTransition = true;
            puzzlePiecesCollected = 0;
            treasureUnlocked = false;
            gateOpenTimer = 0;
            loadMap();
            for (Block ghost : ghosts) {
                char newDirection = getNewRandomDirection(ghost);
                ghost.updateDirection(newDirection);
            }
        }
        if (roundDelayTime > 0) {
            roundDelayTime--;
        }
        if (roundDelayTime == 0) {
            inRoundTransition = false;
            roundDelayTime = 140;
        }
    }

    public char getScaredDirection(Block ghost, Block pacman) {

        char bestDir = ghost.direction;
        double maxDist = -1;
        char[] dirs = { 'U', 'D', 'L', 'R' };

        for (char dir : dirs) {
            if (dir == 'U' && ghost.direction == 'D')
                continue;
            if (dir == 'D' && ghost.direction == 'U')
                continue;
            if (dir == 'L' && ghost.direction == 'R')
                continue;
            if (dir == 'R' && ghost.direction == 'L')
                continue;
            int nextX = ghost.x;
            int nextY = ghost.y;

            switch (dir) {
                case 'U' -> nextY -= tileSize / 4;
                case 'D' -> nextY += tileSize / 4;
                case 'L' -> nextX -= tileSize / 4;
                case 'R' -> nextX += tileSize / 4;
                default -> {
                }
            }

            boolean wouldEnterTunnel = false;

            if (nextY == tileSize * 9 || ghost.y == tileSize * 9) {
                if ((dir == 'L' && nextX < tileSize * 2) ||
                        (dir == 'R' && nextX > boardWidth - (tileSize * 3))) {
                    wouldEnterTunnel = true;
                }
            }

            if (!checkWallCollision(nextX, nextY) && !wouldEnterTunnel && !checkGhostCollision(ghost, nextX, nextY)) {
                double dist = Math.sqrt(Math.pow(nextX - pacman.x, 2) + Math.pow(nextY - pacman.y, 2));
                if (dist > maxDist) {
                    maxDist = dist;
                    bestDir = dir;
                }
            }
        }
        if (maxDist == -1) {
            switch (ghost.direction) {
                case 'U':
                    bestDir = 'D';
                    break;
                case 'D':
                    bestDir = 'U';
                    break;
                case 'L':
                    bestDir = 'R';
                    break;
                case 'R':
                    bestDir = 'L';
                    break;
                default:
                    break;
            }
        }
        return bestDir;
    }

    public void move() {
        if (invincibilityTimer > 0) {
            invincibilityTimer--;
        }
        if (round >= 2)
            AStarInterval--;
        switch (round) {
            case 1 -> {
                if (AStarInterval == -1)
                    AStarInterval = 1200 + AStarResetInterval;
            }
            case 2 -> {
                if (AStarInterval == -1)
                    AStarInterval = 600 + AStarResetInterval;
            }
            case 3 -> {
                if (AStarInterval == -1)
                    AStarInterval = 400 + AStarResetInterval;
            }
            case 4 -> {
                if (AStarInterval == -1)
                    AStarInterval = 200 + AStarResetInterval;
            }
            case 5 -> {
                if (AStarInterval == -1)
                    AStarInterval = 100 + AStarResetInterval;
            }
        }

        if (inRoundTransition) {
            if (roundDelayTime > 0)
                continueToNextRound();
        }
        if (!gameOver && !inRoundTransition && !mapComplete && !inBuffSelection && !showExitPrompt) {

            java.util.Iterator<Ripple> it = ripples.iterator();
            while (it.hasNext()) {
                Ripple r = it.next();
                r.update();
                if (r.isDone())
                    it.remove();
            }

            // Tie the ripple spawn to your existing interval and range
            if (!revealState && round >= 4 && !inRoundTransition) {
                if (proximityRevealInterval > 0) {
                    proximityRevealInterval--;
                } else {
                    // Spawn the wave when interval hits 0, then reset the timer
                    ripples.add(new Ripple(pacman.x + pacman.width / 2, pacman.y + pacman.height / 2));
                    proximityRevealInterval = 40;
                }
            }
            if (foods.isEmpty() && puzzlePieces.isEmpty()) {
                score += 1000;
                if (round == 5) {
                    mapComplete = true;
                    app.unlockNextMap(2);
                } else {
                    round++;
                    continueToNextRound();
                }
            }

            int velocityX = 0;
            int velocityY = 0;

            if (speedTime > 0) {
                speedTime--;
                speed = tileSize / 2;
                if (speedTime == 0) {
                    speed = normalSpeed;
                }
            }

            if (freezeTime > 0) {
                freezeTime--;
                if (freezeTime == 0) {
                    freezeState = false;
                    System.out.println("Ghosts unfrozen!");
                    ghosts.forEach(ghost -> ghost.updateSpeed());
                }
            }

            if (revealTime > 0) {
                revealTime--;
                if (revealTime == 0) {
                    revealState = false;
                    System.out.println("Ghosts hidden again!");
                }
            }

            if (slowTime > 0) {
                slowTime--;
                if (slowTime == 0) {
                    slowState = false;
                    for (Block ghost : ghosts) {
                        ghost.updateSpeed();
                    }
                    System.out.println("Ghosts back to normal speed!");
                }
            }

            if (scaredTime > 0) {
                scaredTime--;
                if (scaredTime == 0) {
                    eatGhostState = false;
                    for (Block ghost : ghosts) {
                        ghost.updateSpeed();
                    }
                    System.out.println("Ghosts are normal again!");
                }
            }

            int reqVelX = 0;
            int reqVelY = 0;
            if (reqDirection == 'R')
                reqVelX = speed;
            else if (reqDirection == 'L')
                reqVelX = -speed;
            else if (reqDirection == 'U')
                reqVelY = -speed;
            else if (reqDirection == 'D')
                reqVelY = speed;

            boolean insideTunnel = (pacman.x <= 0 || pacman.x >= boardWidth - pacman.width);

            if (insideTunnel) {
                if (reqDirection == 'U' || reqDirection == 'D') {
                    reqDirection = currentDirection;
                    reqVelX = (currentDirection == 'R') ? speed : -speed;
                    reqVelY = 0;
                }
            }

            if (reqDirection != 'P') {
                // Determine if we are trying to turn 90 degrees
                boolean turningVertical = (reqDirection == 'U' || reqDirection == 'D')
                        && (currentDirection == 'L' || currentDirection == 'R');
                boolean turningHorizontal = (reqDirection == 'L' || reqDirection == 'R')
                        && (currentDirection == 'U' || currentDirection == 'D');

                if (turningVertical) {
                    // Find the nearest vertical tile column
                    int nearestX = Math.round((float) pacman.x / tileSize) * tileSize;

                    // If we are close enough to the intersection (within current speed limits),
                    // SNAP to it!
                    if (Math.abs(pacman.x - nearestX) <= speed) {
                        if (!checkWallCollision(nearestX, pacman.y + reqVelY)) {
                            pacman.x = nearestX; // Snap Pac-Man
                            pacmanCover.x = pacman.x - 12; // Snap the visual cover
                            currentDirection = reqDirection;
                        }
                    }
                } else if (turningHorizontal) {
                    // Find the nearest horizontal tile row
                    int nearestY = Math.round((float) pacman.y / tileSize) * tileSize;

                    if (Math.abs(pacman.y - nearestY) <= speed) {
                        if (!checkWallCollision(pacman.x + reqVelX, nearestY)) {
                            pacman.y = nearestY; // Snap Pac-Man
                            pacmanCover.y = pacman.y - 9; // Snap the visual cover
                            currentDirection = reqDirection;
                        }
                    }
                } else {
                    // Not a 90-degree turn (e.g. going straight or reversing), check normally
                    if (!checkWallCollision(pacman.x + reqVelX, pacman.y + reqVelY)) {
                        currentDirection = reqDirection;
                    }
                }
            }

            velocityX = 0;
            velocityY = 0;

            if (currentDirection == 'R')
                velocityX = speed;
            else if (currentDirection == 'L')
                velocityX = -speed;
            else if (currentDirection == 'U')
                velocityY = -speed;
            else if (currentDirection == 'D')
                velocityY = speed;

            if (currentDirection != 'P' && !checkWallCollision(pacman.x + velocityX, pacman.y + velocityY)) {
                pacmanCover.x += velocityX;
                pacmanCover.y += velocityY;
                pacman.x += velocityX;
                pacman.y += velocityY;

                if (currentDirection == 'R')
                    pacmanCover.image = pacmanRightImages[frameCount % 6];
                else if (currentDirection == 'L')
                    pacmanCover.image = pacmanLeftImages[frameCount % 6];
                else if (currentDirection == 'U')
                    pacmanCover.image = pacmanUpImages[frameCount % 6];
                else if (currentDirection == 'D')
                    pacmanCover.image = pacmanDownImages[frameCount % 4];
            }

            if (pacman.x <= 0 - pacman.width) {
                pacman.x = boardWidth;
                pacman.y = tileSize * 9;
                pacmanCover.x = pacman.x - 12;
                pacmanCover.y = pacman.y - 12;
            } else if (pacman.x >= boardWidth) {
                pacman.x = 0 - pacman.width;
                pacman.y = tileSize * 9;
                pacmanCover.x = pacman.x - 12;
                pacmanCover.y = pacman.y - 9;
            }

            // ghost movement

            for (Block ghost : ghosts) {

                boolean ghostInsideTunnelR = (ghost.x <= 0 - ghost.width);
                boolean ghostInsideTunnelL = (ghost.x >= boardWidth);

                if (ghost.x <= 0 - ghost.width) {
                    ghost.x = boardWidth;
                    ghost.y = tileSize * 9;
                    ghost.speedY = 0;
                    ghost.updateDirection('L');
                } else if (ghost.x >= boardWidth) {
                    ghost.x = 0 - ghost.width;
                    ghost.y = tileSize * 9;
                    ghost.speedY = 0;
                    ghost.updateDirection('R');
                }

                if (checkCollision(ghost, pacman) && !eatGhostState) {
                    if (invincibilityTimer == 0) { // Only take damage if NOT invincible
                        if (shieldNumber > 0) {
                            shieldNumber--;
                            invincibilityTimer = 40; // Gives 2 seconds of I-Frames (40 frames * 50ms)
                            speedTime = 40;
                        } else {
                            lives--;
                            resetPositions();
                            // Don't need I-Frames here because resetPositions() moves them apart
                        }
                        if (lives <= 0) {
                            gameOver = true;
                            resetPositions();
                        }
                    }
                }

                if (checkCollision(ghost, pacman) && eatGhostState) {
                    score += 200;
                    ghost.reset();
                }

                if (ghost.y == tileSize * 9
                        && ghost.direction != 'U'
                        && ghost.direction != 'D'
                        && ghost.x % tileSize == 0
                        && ghost.x > tileSize * 2
                        && ghost.x < boardWidth - (tileSize * 2)) {

                    ghost.updateDirection('U');
                }

                if (ghost.x % tileSize == 0 && ghost.y % tileSize == 0) {
                    char newDirection = ghost.direction;
                    if (freezeState) {
                        newDirection = ghost.direction;
                    } else if (eatGhostState) {
                        newDirection = getScaredDirection(ghost, pacman);
                    } else if (round == 1 || AStarInterval == 0) {
                        newDirection = getNewRandomDirection(ghost);
                    } else {
                        newDirection = getAStarDirection(ghost, pacman);
                    }
                    ghost.updateDirection(newDirection);
                }

                int dx = ghost.speedX;
                int dy = ghost.speedY;

                if (Math.abs(dx) == tileSize / 4 && ghost.x % (tileSize / 4) != 0) {
                    dx = (dx > 0) ? tileSize / 8 : -tileSize / 8;
                }
                if (Math.abs(dy) == tileSize / 4 && ghost.y % (tileSize / 4) != 0) {
                    dy = (dy > 0) ? tileSize / 8 : -tileSize / 8;
                }

                ghost.x += dx;
                ghost.y += dy;

                // ── Ghost sprite selection: Freeze > Scared > Base ──────────
                // Freeze: 2-frame loop. Scared: 4-frame. Base: 4-frame.
                int f4 = frameCount % 4;
                int f2 = frameCount % 2;

                if (ghost.name.equals("cyanGhost")) {
                    if (freezeState) {
                        ghost.image = switch (ghost.direction) {
                            case 'R' -> cyanFreezeRightImages[f2];
                            case 'L' -> cyanFreezeLeftImages[f2];
                            case 'U' -> cyanFreezeUpImages[f2];
                            case 'D' -> cyanFreezeDownImages[f2];
                            default -> ghost.image;
                        };
                    } else if (eatGhostState) {
                        ghost.image = switch (ghost.direction) {
                            case 'R' -> cyanScaredRightImages[f4];
                            case 'L' -> cyanScaredLeftImages[f4];
                            case 'U' -> cyanScaredUpImages[f4];
                            case 'D' -> cyanScaredDownImages[f4];
                            default -> ghost.image;
                        };
                    } else {
                        ghost.image = switch (ghost.direction) {
                            case 'R' -> cyanRightImages[f4];
                            case 'L' -> cyanLeftImages[f4];
                            case 'U' -> cyanUpImages[f4];
                            case 'D' -> cyanDownImages[f4];
                            default -> ghost.image;
                        };
                    }
                }

                if (ghost.name.equals("redGhost")) {
                    if (freezeState) {
                        ghost.image = switch (ghost.direction) {
                            case 'R' -> redFreezeRightImages[f2];
                            case 'L' -> redFreezeLeftImages[f2];
                            case 'U' -> redFreezeUpImages[f2];
                            case 'D' -> redFreezeDownImages[f2]; // reuses left frames
                            default -> ghost.image;
                        };
                    } else if (eatGhostState) {
                        ghost.image = switch (ghost.direction) {
                            case 'R' -> redScaredRightImages[f4];
                            case 'L' -> redScaredLeftImages[f4];
                            case 'U' -> redScaredUpImages[f4];
                            case 'D' -> redScaredDownImages[f4];
                            default -> ghost.image;
                        };
                    } else {
                        ghost.image = switch (ghost.direction) {
                            case 'R' -> redRightImages[f4];
                            case 'L' -> redLeftImages[f4];
                            case 'U' -> redUpImages[f4];
                            case 'D' -> redDownImages[f4];
                            default -> ghost.image;
                        };
                    }
                }

                if (ghost.name.equals("pinkGhost")) {
                    if (freezeState) {
                        ghost.image = switch (ghost.direction) {
                            case 'R' -> pinkFreezeRightImages[f2];
                            case 'L' -> pinkFreezeLeftImages[f2];
                            case 'U' -> pinkFreezeUpImages[f2];
                            case 'D' -> pinkFreezeDownImages[f2];
                            default -> ghost.image;
                        };
                    } else if (eatGhostState) {
                        ghost.image = switch (ghost.direction) {
                            case 'R' -> pinkScaredRightImages[f4];
                            case 'L' -> pinkScaredLeftImages[f4];
                            case 'U' -> pinkScaredUpImages[f4];
                            case 'D' -> pinkScaredDownImages[f4];
                            default -> ghost.image;
                        };
                    } else {
                        ghost.image = switch (ghost.direction) {
                            case 'R' -> pinkRightImages[f4];
                            case 'L' -> pinkLeftImages[f4];
                            case 'U' -> pinkUpImages[f4];
                            case 'D' -> pinkDownImages[f4];
                            default -> ghost.image;
                        };
                    }
                }

                if (ghost.name.equals("orangeGhost")) {
                    if (freezeState) {
                        ghost.image = switch (ghost.direction) {
                            case 'R' -> orangeFreezeRightImages[f2];
                            case 'L' -> orangeFreezeLeftImages[f2];
                            case 'U' -> orangeFreezeUpImages[f2];
                            case 'D' -> orangeFreezeDownImages[f2];
                            default -> ghost.image;
                        };
                    } else if (eatGhostState) {
                        ghost.image = switch (ghost.direction) {
                            case 'R' -> orangeScaredRightImages[f4];
                            case 'L' -> orangeScaredLeftImages[f4];
                            case 'U' -> orangeScaredUpImages[f4];
                            case 'D' -> orangeScaredDownImages[f4];
                            default -> ghost.image;
                        };
                    } else {
                        ghost.image = switch (ghost.direction) {
                            case 'R' -> orangeRightImages[f4];
                            case 'L' -> orangeLeftImages[f4];
                            case 'U' -> orangeUpImages[f4];
                            case 'D' -> orangeDownImages[f4];
                            default -> ghost.image;
                        };
                    }
                }
            }

            // ── Gate timer countdown ──────────────────────────────────────────
            if (gateOpenTimer > 0) {
                gateOpenTimer--;
            } else if (!gameOver) {
                // If gates are closed, check if Pac-Man is trapped inside a room
                int gridX = (pacman.x + pacman.width / 2) / tileSize;
                int gridY = (pacman.y + pacman.height / 2) / tileSize;
                if (gridY >= 0 && gridY < tileMap.length && gridX >= 0 && gridX < tileMap[gridY].length()) {
                    char currentTile = tileMap[gridY].charAt(gridX);
                    // '0' and 'c' are the interior tiles of the gated rooms
                    if (currentTile == '0' || currentTile == 'c') {
                        System.out.println("Pac-man trapped! Game Over.");
                        lives = 0;
                        gameOver = true;
                        resetPositions();
                    }
                }
            }

            // ── Pressure plate detection ──────────────────────────────────────
            boolean currentlyOnPlate = false;
            for (Block plate : pressurePlates) {
                if (checkCollision(pacman, plate)) {
                    currentlyOnPlate = true;
                    break;
                }
            }
            // Only trigger on the leading edge (just stepped ON, not while standing on it)
            // AND only if the gate is not already open (to prevent timer reset)
            if (currentlyOnPlate && !pacmanOnPlate && gateOpenTimer <= 0) {
                gateOpenTimer = getGateDuration();
            }
            pacmanOnPlate = currentlyOnPlate;

            // ── Puzzle piece collection ───────────────────────────────────────
            Block collectedPiece = null;
            for (Block piece : puzzlePieces) {
                if (checkCollision(pacman, piece)) {
                    collectedPiece = piece;
                    puzzlePiecesCollected++;
                    score += 150;
                    if (puzzlePiecesCollected >= PUZZLE_PIECES_REQUIRED) {
                        treasureUnlocked = true;
                        score += 500;
                    }
                    break;
                }
            }
            if (collectedPiece != null)
                puzzlePieces.remove(collectedPiece);

            Block eatenFood = null;
            int magnetSpeed = 12;
            for (Block food : foods) {
                // 1. Magnetic Pull Logic (Only affects ordinary "food")
                if (food.name.equals("food") && magnetRadius > 0) {
                    int pacCenterX = pacman.x + pacman.width / 2;
                    int pacCenterY = pacman.y + pacman.height / 2;
                    int foodCenterX = food.x + food.width / 2;
                    int foodCenterY = food.y + food.height / 2;

                    // Calculate distance between Pac-Man and this specific pellet
                    double dist = Math
                            .sqrt(Math.pow(pacCenterX - foodCenterX, 2) + Math.pow(pacCenterY - foodCenterY, 2));

                    if (dist <= magnetRadius) {
                        // Suck the pellet towards Pac-Man on the X axis
                        if (foodCenterX < pacCenterX)
                            food.x += Math.min(magnetSpeed, pacCenterX - foodCenterX);
                        else if (foodCenterX > pacCenterX)
                            food.x -= Math.min(magnetSpeed, foodCenterX - pacCenterX);

                        // Suck the pellet towards Pac-Man on the Y axis
                        if (foodCenterY < pacCenterY)
                            food.y += Math.min(magnetSpeed, pacCenterY - foodCenterY);
                        else if (foodCenterY > pacCenterY)
                            food.y -= Math.min(magnetSpeed, foodCenterY - pacCenterY);
                    }
                }
                if (checkCollision(pacman, food)) {
                    eatenFood = food;
                    if (!food.name.equals("food")) {
                        activatePowerUp(food.name);
                        score += 50;
                    } else {
                        score += 10 + (2 * scoreMultiplierBuff.level);
                    }
                    break;
                }
            }
            if (eatenFood != null) {
                foods.remove(eatenFood);
            }
        }
    }

    public void activatePowerUp(String pelletType) {
        switch (pelletType) {
            case "freeze":
                freezeState = true;
                freezeTime = 200 + additionalPelletTime * betterPelletsBuff.level;
                System.out.println("Ghosts frozen!");
                break;
            case "speed":
                speedTime = 200 + additionalPelletTime * betterPelletsBuff.level;
                System.out.println("Pacman speed increased!");
                break;
            case "reveal":
                revealState = true;
                revealTime = 200 + additionalPelletTime * betterPelletsBuff.level;
                System.out.println("Ghosts revealed!");
                break;
            case "classic":
                scaredTime = 200 + additionalPelletTime * betterPelletsBuff.level;
                eatGhostState = true;
                for (Block ghost : ghosts) {
                    ghost.updateSpeed();
                }
                System.out.println("Pacman can eat ghosts!");
                break;
            case "slow":
                slowTime = 200 + additionalPelletTime * betterPelletsBuff.level;
                slowState = true;
                for (Block ghost : ghosts) {
                    ghost.updateSpeed();
                }
                System.out.println("Ghosts slowed down!");
                break;
        }

    }

    public void resetPositions() {
        pacman.reset();
        pacmanCover.x = pacman.x - 12;
        pacmanCover.y = pacman.y - 9;
        pacman.speedX = 0;
        pacman.speedY = 0;
        pacmanCover.speedX = 0;
        pacmanCover.speedY = 0;
        for (Block ghost : ghosts) {
            ghost.reset();
            char newDirection = getNewRandomDirection(ghost);
            ghost.updateDirection(newDirection);
        }
    }

    public boolean checkCollision(Block a, Block b) {
        Rectangle rectA = new Rectangle(a.x, a.y, a.width, a.height);
        Rectangle rectB = new Rectangle(b.x, b.y, b.width, b.height);
        return rectA.intersects(rectB);
    }

    public boolean checkWallCollision(int nextX, int nextY) {
        Rectangle futurePacman = new Rectangle(nextX, nextY, pacman.width, pacman.height);
        for (Block wall : walls) {
            if (wall.name.equals("gate") && gateOpenTimer > 0)
                continue;
            Rectangle wallRect = new Rectangle(wall.x, wall.y, wall.width, wall.height);
            if (futurePacman.intersects(wallRect)) {
                return true;
            }
        }
        return false;
    }

    public boolean checkGhostCollision(Block currentGhost, int nextX, int nextY) {
        Rectangle futureGhostRect = new Rectangle(nextX, nextY, pacman.width, pacman.height);
        Rectangle currentGhostRect = new Rectangle(currentGhost.x, currentGhost.y, currentGhost.width,
                currentGhost.height);

        for (Block ghost : ghosts) {
            if (ghost == currentGhost)
                continue; // Don't check collision with itself
            Rectangle ghostRect = new Rectangle(ghost.x, ghost.y, ghost.width, ghost.height);
            if (currentGhostRect.intersects(ghostRect)) {
                continue;
            }

            if (futureGhostRect.intersects(ghostRect)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        frameCount++;
        move();
        repaint();
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyPressed(KeyEvent e) {
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
            reqDirection = 'R';
        } else if (e.getKeyCode() == KeyEvent.VK_LEFT) {
            reqDirection = 'L';
        } else if (e.getKeyCode() == KeyEvent.VK_UP) {
            reqDirection = 'U';
        } else if (e.getKeyCode() == KeyEvent.VK_DOWN) {
            reqDirection = 'D';
        }
    }
}
