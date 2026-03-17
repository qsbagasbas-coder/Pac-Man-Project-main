import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.PriorityQueue;
import java.util.Random;
import javax.swing.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class PacMan extends JPanel implements ActionListener, KeyListener {
    public boolean showExitPrompt = false;
    PixelButton exitYesButton;
    PixelButton exitNoButton;

    class MouseHandler extends MouseAdapter {

        @Override
        public void mouseMoved(MouseEvent e) {
            if (showExitPrompt) {
                exitYesButton.setHovered(exitYesButton.contains(e.getX(), e.getY()));
                exitNoButton.setHovered(exitNoButton.contains(e.getX(), e.getY()));
                repaint();
                return;
            }
            if (!gameOver && !mapComplete)
                return;

            restartButton.setHovered(restartButton.contains(e.getX(), e.getY()));
            menuButton.setHovered(menuButton.contains(e.getX(), e.getY()));
            repaint();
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
            if (!gameOver && !mapComplete)
                return;

            if (restartButton.contains(e.getX(), e.getY())) {
                restartButton.setPressed(true);
            }
            if (menuButton.contains(e.getX(), e.getY())) {
                menuButton.setPressed(true);
            }
            repaint();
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
                    showExitPrompt = false; // Close prompt and resume
                }
                repaint();
                return;
            }
            if (!gameOver && !mapComplete)
                return;

            restartButton.setPressed(false);
            menuButton.setPressed(false);

            if (restartButton.contains(e.getX(), e.getY())) {
                System.out.println("Restart Clicked!");
                gameOver = false;
                mapComplete = false;
                score = 0;
                lives = 5;
                round = 1;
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
            repaint();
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
        }

        void updateDirection(char direction) {
            this.direction = direction;
            updateSpeed();
        }

        void updateSpeed() {
            if (this.direction == 'R') {
                if (eatGhostState)
                    this.speedX = tileSize / 8;
                else
                    this.speedX = tileSize / 4;
                this.speedY = 0;
            } else if (this.direction == 'L') {
                if (eatGhostState)
                    this.speedX = -tileSize / 8;
                else
                    this.speedX = -tileSize / 4;
                this.speedY = 0;
            } else if (this.direction == 'U') {
                if (eatGhostState)
                    this.speedY = -tileSize / 8;
                else
                    this.speedY = -tileSize / 4;
                this.speedX = 0;
            } else if (this.direction == 'D') {
                if (eatGhostState)
                    this.speedY = tileSize / 8;
                else
                    this.speedY = tileSize / 4;
                this.speedX = 0;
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
    private Image cyanGhostImage;
    private Image pinkGhostImage;
    private Image orangeGhostImage;
    private Image redGhostImage;

    private Image pacmanRightImage = new ImageIcon(getClass().getResource("./images/pacManBaseRight1.png")).getImage();

    private String[] tileMap = {
            "XXXXXXXXXXXXXXXXXXXXXXXXXXXXX",
            "Xs   X        X        X   sX",
            "X XX XXX XXXX X XXXX XXX XX X",
            "X                           X",
            "XX XXXXX X XXXXXXX X XXXXX XX",
            "Xs       X         X       sX",
            "XX XXXXX XXXXX XXXXX XXXXX XX",
            " X X   X X         X X   X X ",
            "XX XXXXX X XXXrXXX X XXXXX XX",
            "             bpo             ",
            "XX XXXXX X XXXXXXX X XXXXX XX",
            " X X   X X         X X   X X ",
            "XX XXXXX XX XXXXX XX XXXXX XX",
            "Xs            X            sX",
            "XX X X XX XXX X XXX XX X X XX",
            "X  X X  X     P     X  X X  X",
            "X XX XX X XX XXX XX X XX XX X",
            "Xs                         sX",
            "XXXXXXXXXXXXXXXXXXXXXXXXXXXXX"
    };

    HashSet<Block> walls = new HashSet<>();
    HashSet<Block> foods = new HashSet<>();
    HashSet<Block> ghosts = new HashSet<>();
    Block pacman;
    App app;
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

    Timer gameLoop;
    int round = 1;
    int AStarInterval = 0;
    Random random = new Random();
    char[] directions = { 'U', 'D', 'L', 'R' };
    char reqDirection = 'P';
    char currentDirection = 'P';
    int speed;
    int roundDelayTime = 140;
    int score = 0;
    int lives = 5;
    boolean gameOver = false;
    boolean mapComplete = false;
    boolean inRoundTransition = false;
    boolean eatGhostState = false;
    PixelButton restartButton;
    PixelButton menuButton;
    int scaredTime = 0;

    public PacMan(App app) {

        this.app = app;
        setPreferredSize(new Dimension(boardWidth, boardHeight));
        setBackground(Color.BLACK);
        MouseHandler handler = new MouseHandler();
        this.addMouseListener(handler);
        this.addMouseMotionListener(handler);

        int buttonWidth = 80;
        int buttonHeight = 30;
        int centerX = (boardWidth - buttonWidth) / 2;
        exitYesButton = new PixelButton("YES", centerX - 50, boardHeight / 2 + 20, buttonWidth, buttonHeight,
                FontLoader.pixelFont.deriveFont(10f));
        exitNoButton = new PixelButton("NO", centerX + 50, boardHeight / 2 + 20, buttonWidth, buttonHeight,
                FontLoader.pixelFont.deriveFont(10f));

        restartButton = new PixelButton("RETRY", centerX - 60, boardHeight / 2 + 20, buttonWidth, buttonHeight,
                FontLoader.pixelFont.deriveFont(10f));
        menuButton = new PixelButton("MENU", centerX + 60, boardHeight / 2 + 20, buttonWidth, buttonHeight,
                FontLoader.pixelFont.deriveFont(10f));
        FontLoader.loadFont();
        setFocusable(true);
        addKeyListener(this);
        wallImage = new ImageIcon(getClass().getResource("./images/wall.png")).getImage();
        cyanGhostImage = new ImageIcon(getClass().getResource("./images/cyanGhostBaseRight1.png")).getImage();
        pinkGhostImage = new ImageIcon(getClass().getResource("./images/pinkGhostBaseRight1.png")).getImage();
        orangeGhostImage = new ImageIcon(getClass().getResource("./images/orangeGhostBaseRight1.png")).getImage();
        redGhostImage = new ImageIcon(getClass().getResource("./images/redGhostBaseRight1.png")).getImage();

        for (int i = 0; i < 6; i++) {
            pacmanRightImages[i] = new ImageIcon(getClass().getResource("./images/pacManBaseRight" + (i + 1) + ".png"))
                    .getImage();
            pacmanLeftImages[i] = new ImageIcon(getClass().getResource("./images/pacManBaseLeft" + (i + 1) + ".png"))
                    .getImage();
            pacmanUpImages[i] = new ImageIcon(getClass().getResource("./images/pacManBaseUp" + (i + 1) + ".png"))
                    .getImage();
            if (i < 4) {
                pacmanDownImages[i] = new ImageIcon(
                        getClass().getResource("./images/pacManBaseDown" + (i + 1) + ".png")).getImage();
                cyanDownImages[i] = new ImageIcon(
                        getClass().getResource("./images/cyanGhostBaseDown" + (i + 1) + ".png")).getImage();
                cyanLeftImages[i] = new ImageIcon(
                        getClass().getResource("./images/cyanGhostBaseLeft" + (i + 1) + ".png")).getImage();
                cyanUpImages[i] = new ImageIcon(getClass().getResource("./images/cyanGhostBaseUp" + (i + 1) + ".png"))
                        .getImage();
                cyanRightImages[i] = new ImageIcon(
                        getClass().getResource("./images/cyanGhostBaseRight" + (i + 1) + ".png")).getImage();
                orangeDownImages[i] = new ImageIcon(
                        getClass().getResource("./images/orangeGhostBaseDown" + (i + 1) + ".png")).getImage();
                orangeLeftImages[i] = new ImageIcon(
                        getClass().getResource("./images/orangeGhostBaseLeft" + (i + 1) + ".png")).getImage();
                orangeUpImages[i] = new ImageIcon(
                        getClass().getResource("./images/orangeGhostBaseUp" + (i + 1) + ".png")).getImage();
                orangeRightImages[i] = new ImageIcon(
                        getClass().getResource("./images/orangeGhostBaseRight" + (i + 1) + ".png")).getImage();
                pinkDownImages[i] = new ImageIcon(
                        getClass().getResource("./images/pinkGhostBaseDown" + (i + 1) + ".png")).getImage();
                pinkLeftImages[i] = new ImageIcon(
                        getClass().getResource("./images/pinkGhostBaseLeft" + (i + 1) + ".png")).getImage();
                pinkUpImages[i] = new ImageIcon(getClass().getResource("./images/pinkGhostBaseUp" + (i + 1) + ".png"))
                        .getImage();
                pinkRightImages[i] = new ImageIcon(
                        getClass().getResource("./images/pinkGhostBaseRight" + (i + 1) + ".png")).getImage();
                redDownImages[i] = new ImageIcon(getClass().getResource("./images/redGhostBaseDown" + (i + 1) + ".png"))
                        .getImage();
                redLeftImages[i] = new ImageIcon(getClass().getResource("./images/redGhostBaseLeft" + (i + 1) + ".png"))
                        .getImage();
                redUpImages[i] = new ImageIcon(getClass().getResource("./images/redGhostBaseUp" + (i + 1) + ".png"))
                        .getImage();
                redRightImages[i] = new ImageIcon(
                        getClass().getResource("./images/redGhostBaseRight" + (i + 1) + ".png")).getImage();
            }
        }

        loadMap();
        for (Block ghost : ghosts) {
            char newDirection = getNewRandomDirection(ghost);
            ghost.direction = newDirection;
        }

        gameLoop = new Timer(50, this);
        gameLoop.start();
        continueToNextRound();
    }

    private char getNewRandomDirection(Block ghost) {
        java.util.List<Character> validMoves = new java.util.ArrayList<>();
        for (char dir : directions) {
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

        return validMoves.get(random.nextInt(validMoves.size()));
    }

    public void loadMap() {
        walls = new HashSet<Block>();
        foods = new HashSet<Block>();
        ghosts = new HashSet<Block>();

        for (int r = 0; r < rowCount; r++) {
            for (int c = 0; c < columnCount; c++) {
                String row = tileMap[r];
                char tileMapChar = row.charAt(c);

                int x = c * tileSize;
                int y = r * tileSize;

                if (tileMapChar == 'X') { // block wall
                    Block wall = new Block("wall", wallImage, x, y, tileSize, tileSize);
                    walls.add(wall);
                } else if (tileMapChar == 'b') { // blue ghost
                    Block ghost = new Block("cyanGhost", cyanGhostImage, x, y, tileSize, tileSize);
                    ghosts.add(ghost);
                } else if (tileMapChar == 'o') { // orange ghost
                    Block ghost = new Block("orangeGhost", orangeGhostImage, x, y, tileSize, tileSize);
                    ghosts.add(ghost);
                } else if (tileMapChar == 'p') { // pink ghost
                    Block ghost = new Block("pinkGhost", pinkGhostImage, x, y, tileSize, tileSize);
                    ghosts.add(ghost);
                } else if (tileMapChar == 'r') { // red ghost
                    Block ghost = new Block("redGhost", redGhostImage, x, y, tileSize, tileSize);
                    ghosts.add(ghost);
                } else if (tileMapChar == 'P') { // pacman
                    pacman = new Block("pacman", pacmanRightImages[0], x, y, tileSize, tileSize);
                } else if (tileMapChar == ' ') { // food
                    Block food = new Block("food", null, x + 14, y + 14, 4, 4);
                    foods.add(food);
                } else if (tileMapChar == 's') { // special pellet
                    Block food = new Block("specialPellet", null, x + 8, y + 8, 16, 16);
                    foods.add(food);
                }
            }
        }
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (FontLoader.pixelFont != null) {
            g.setFont(FontLoader.pixelFont.deriveFont(12f));
        }
        draw(g);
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

        if (mapComplete) {
            int boxWidth = 400;
            int boxHeight = 200;
            int boxX = (boardWidth - boxWidth) / 2;
            int boxY = (boardHeight - boxHeight) / 2;
            drawClassicTextBox(g, "", boxX, boxY, boxWidth, boxHeight);
            String mainText = "Map Complete!";
            g.setColor(Color.YELLOW);
            g.setFont(FontLoader.pixelFont.deriveFont(20f));
            g.drawString(mainText, boxX + (boxWidth - g.getFontMetrics().stringWidth(mainText)) / 2, boxY + 60);
            String scoreText = "Score: " + score;
            g.setColor(Color.WHITE);
            g.setFont(FontLoader.pixelFont.deriveFont(14f));
            g.drawString(scoreText, boxX + (boxWidth - g.getFontMetrics().stringWidth(scoreText)) / 2, boxY + 95);
            String subtext = "Next map unlocked!";
            g.setFont(FontLoader.pixelFont.deriveFont(10f));
            g.drawString(subtext, boxX + (boxWidth - g.getFontMetrics().stringWidth(subtext)) / 2, boxY + 120);
            menuButton.x -= 60;
            menuButton.y += 30;
            menuButton.draw(g);
            menuButton.x += 60;
            menuButton.y -= 30;
        }

        if (gameOver) {
            int boxWidth = 400;
            int boxHeight = 200;
            int boxX = (boardWidth - boxWidth) / 2;
            int boxY = (boardHeight - boxHeight) / 2;

            drawClassicTextBox(g, "", boxX, boxY, boxWidth, boxHeight);

            String mainText = "Game Over: " + score;
            g.setFont(FontLoader.pixelFont.deriveFont(20f));
            g.drawString(mainText, boxX + (boxWidth - g.getFontMetrics().stringWidth(mainText)) / 2, boxY + 70);
            g.setFont(FontLoader.pixelFont.deriveFont(12f));
            String subtext = "Continue?";
            g.drawString(subtext, boxX + (boxWidth - g.getFontMetrics().stringWidth(subtext)) / 2, boxY + 100);
            restartButton.draw(g);
            menuButton.draw(g);
        }
        if (showExitPrompt) {
            int boxWidth = 400;
            int boxHeight = 200;
            int boxX = (boardWidth - boxWidth) / 2;
            int boxY = (boardHeight - boxHeight) / 2;

            drawClassicTextBox(g, "", boxX, boxY, boxWidth, boxHeight);

            String mainText = "Return to map selection?";
            g.setColor(Color.WHITE);
            g.setFont(FontLoader.pixelFont.deriveFont(14f));
            g.drawString(mainText, boxX + (boxWidth - g.getFontMetrics().stringWidth(mainText)) / 2, boxY + 70);

            exitYesButton.draw(g);
            exitNoButton.draw(g);
        }
    }

    public void draw(Graphics g) {

        g.drawImage(pacman.image, pacman.x, pacman.y, pacman.width, pacman.height, null);
        for (Block food : foods) {
            g.setColor(Color.WHITE);
            g.fillOval(food.x, food.y, food.width, food.height);
        }

        for (Block ghost : ghosts) {
            g.drawImage(ghost.image, ghost.x, ghost.y, ghost.width, ghost.height, null);
        }

        for (Block wall : walls) {
            g.drawImage(wall.image, wall.x, wall.y, wall.width, wall.height, null);
        }

    }

    private int frameCount = 0;

    public void continueToNextRound() {
        inRoundTransition = true;
        loadMap();
        if (roundDelayTime > 0) {
            roundDelayTime--;
        }
        if (roundDelayTime == 0) {
            inRoundTransition = false;
            roundDelayTime = 140;
        }
        for (Block ghost : ghosts) {
            char newDirection = getNewRandomDirection(ghost);
            ghost.updateDirection(newDirection);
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
        if (round >= 2)
            AStarInterval--;
        switch (round) {
            case 1 -> {
                if (AStarInterval == -1)
                    AStarInterval = 1200;
            }
            case 2 -> {
                if (AStarInterval == -1)
                    AStarInterval = 600;
            }
            case 3 -> {
                if (AStarInterval == -1)
                    AStarInterval = 400;
            }
            case 4 -> {
                if (AStarInterval == -1)
                    AStarInterval = 200;
            }
            case 5 -> {
                if (AStarInterval == -1)
                    AStarInterval = 100;
            }
        }

        if (inRoundTransition) {
            if (roundDelayTime > 0)
                continueToNextRound();
        }

        if (!gameOver && !inRoundTransition && !mapComplete && !showExitPrompt) {
            if (foods.isEmpty()) {
                score += 1000;
                if (round == 3) {
                    mapComplete = true;
                    app.unlockNextMap(1);
                } else {
                    round++;
                    continueToNextRound();
                }
            }

            int velocityX = 0;
            int velocityY = 0;
            speed = tileSize / 4; // Default speed

            if (scaredTime > 0) {
                scaredTime--;
                if (scaredTime == 0) {
                    eatGhostState = false;
                    System.out.println("Ghosts are normal again!");
                }
            }

            if (reqDirection == 'R')
                velocityX = speed;
            else if (reqDirection == 'L')
                velocityX = -speed;
            else if (reqDirection == 'U')
                velocityY = -speed;
            else if (reqDirection == 'D')
                velocityY = speed;

            boolean insideTunnel = (pacman.x <= 0 || pacman.x >= boardWidth - pacman.width);

            if (insideTunnel) {

                if (reqDirection == 'U' || reqDirection == 'D') {
                    reqDirection = currentDirection;
                    velocityX = (currentDirection == 'R') ? speed : -speed;
                    velocityY = 0;
                }
            }

            if (reqDirection != 'P' && !checkWallCollision(pacman.x + velocityX, pacman.y + velocityY)) {
                currentDirection = reqDirection;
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

                pacman.x += velocityX;
                pacman.y += velocityY;

                if (currentDirection == 'R')
                    pacman.image = pacmanRightImages[frameCount % 6];
                else if (currentDirection == 'L')
                    pacman.image = pacmanLeftImages[frameCount % 6];
                else if (currentDirection == 'U')
                    pacman.image = pacmanUpImages[frameCount % 6];
                else if (currentDirection == 'D')
                    pacman.image = pacmanDownImages[frameCount % 4];
            }

            if (pacman.x <= 0 - pacman.width) {
                pacman.x = boardWidth;
                pacman.y = tileSize * 9;
            } else if (pacman.x >= boardWidth) {
                pacman.x = 0 - pacman.width;
                pacman.y = tileSize * 9;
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

                    lives--;
                    if (lives <= 0) {
                        gameOver = true;
                    }
                    resetPositions();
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
                    if (eatGhostState) {
                        newDirection = getScaredDirection(ghost, pacman);
                    } else if (round == 1 || AStarInterval == 0) {
                        newDirection = getNewRandomDirection(ghost);
                    } else {
                        newDirection = getAStarDirection(ghost, pacman);
                    }
                    ghost.updateDirection(newDirection);
                }

                ghost.x += ghost.speedX;
                ghost.y += ghost.speedY;

                if (ghost.name.equals("cyanGhost")) {
                    ghost.image = switch (ghost.direction) {
                        case 'R' -> cyanRightImages[frameCount % 4];
                        case 'L' -> cyanLeftImages[frameCount % 4];
                        case 'U' -> cyanUpImages[frameCount % 4];
                        case 'D' -> cyanDownImages[frameCount % 4];
                        default -> ghost.image;
                    };
                }

                if (ghost.name.equals("redGhost")) {
                    ghost.image = switch (ghost.direction) {
                        case 'R' -> redRightImages[frameCount % 4];
                        case 'L' -> redLeftImages[frameCount % 4];
                        case 'U' -> redUpImages[frameCount % 4];
                        case 'D' -> redDownImages[frameCount % 4];
                        default -> ghost.image;
                    };
                }

                if (ghost.name.equals("pinkGhost")) {
                    ghost.image = switch (ghost.direction) {
                        case 'R' -> pinkRightImages[frameCount % 4];
                        case 'L' -> pinkLeftImages[frameCount % 4];
                        case 'U' -> pinkUpImages[frameCount % 4];
                        case 'D' -> pinkDownImages[frameCount % 4];
                        default -> ghost.image;
                    };
                }

                if (ghost.name.equals("orangeGhost")) {
                    ghost.image = switch (ghost.direction) {
                        case 'R' -> orangeRightImages[frameCount % 4];
                        case 'L' -> orangeLeftImages[frameCount % 4];
                        case 'U' -> orangeUpImages[frameCount % 4];
                        case 'D' -> orangeDownImages[frameCount % 4];
                        default -> ghost.image;
                    };
                }
            }

            // Check for food collisions
            Block eatenFood = null;
            for (Block food : foods) {
                if (checkCollision(pacman, food)) {
                    eatenFood = food;
                    if (!food.name.equals("food")) {
                        eatGhostState = true;
                        scaredTime = 200;
                        score += 50;
                    } else {
                        score += 10;
                    }
                    break;
                }
            }
            if (eatenFood != null) {
                foods.remove(eatenFood);
            }
        }
    }

    public void activatePowerUp() {
        scaredTime = 200;
        eatGhostState = true;
    }

    public void resetPositions() {
        pacman.reset();
        pacman.speedX = 0;
        pacman.speedY = 0;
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
                continue;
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

    public void drawClassicTextBox(Graphics g, String message, int x, int y, int width, int height) {
        Graphics2D g2d = (Graphics2D) g;

        g2d.setColor(new Color(0, 0, 0, 220)); // Transparent Black

        g2d.fillRect(x + 4, y, width - 8, height);
        g2d.fillRect(x, y + 4, width, height - 8);

        g2d.setColor(new Color(33, 33, 255)); // Classic Maze Blue
        g2d.setStroke(new BasicStroke(4)); // Thick chunky lines

        g2d.drawLine(x + 4, y, x + width - 4, y);
        g2d.drawLine(x + 4, y + height, x + width - 4, y + height);
        g2d.drawLine(x, y + 4, x, y + height - 4);
        g2d.drawLine(x + width, y + 4, x + width, y + height - 4);

        g2d.fillRect(x + 2, y + 2, 2, 2);
        g2d.fillRect(x + width - 4, y + 2, 2, 2);
        g2d.fillRect(x + 2, y + height - 4, 2, 2);
        g2d.fillRect(x + width - 4, y + height - 4, 2, 2);

        g2d.setColor(Color.WHITE);
        if (FontLoader.pixelFont != null) {
            g2d.setFont(FontLoader.pixelFont.deriveFont(20f));
        } else {
            g2d.setFont(new Font("Monospaced", Font.BOLD, 20));
        }

        FontMetrics fm = g2d.getFontMetrics();
        int textX = x + (width - fm.stringWidth(message)) / 2;
        int textY = y + (height - fm.getHeight()) / 2 + fm.getAscent();

        g2d.drawString(message, textX, textY);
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