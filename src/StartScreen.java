import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;

public class StartScreen extends JPanel {

    private Image bg;
    PixelButton startBtn;
    App app;

    public StartScreen(App app) {
        this.app = app;
        bg = new ImageIcon(getClass().getResource("./images/PacmanStartScreen.png")).getImage();

        setLayout(new GridBagLayout());  // layout directly on StartScreen

        startBtn = new PixelButton("START", 1920/2 - 100, 1080/2 - 40, 200, 80, FontLoader.pixelFont.deriveFont(36f));
        MouseHandler handler = new MouseHandler();
        addMouseListener(handler);
        addMouseMotionListener(handler);
    }

    class MouseHandler extends MouseAdapter {
        
        @Override
        public void mouseMoved(MouseEvent e) {
            
            startBtn.setHovered(startBtn.contains(e.getX(), e.getY()));
            repaint(); // Redraw to show the hover color change
        }

        @Override
        public void mousePressed(MouseEvent e) {
            if (startBtn.contains(e.getX(), e.getY())) {
                startBtn.setPressed(true);
            }
            repaint(); // Redraw to show the "pressed" down state
        }

        @Override
        public void mouseReleased(MouseEvent e) {

            startBtn.setPressed(false);
            
            // ACTUAL CLICK LOGIC
            if (startBtn.contains(e.getX(), e.getY())) {
                System.out.println("Start Clicked!");
                app.returnToMenu();
            }
            repaint();
        }
    }

    

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);  // fills full panel
        startBtn.setPosition(getWidth()/2 - startBtn.width/2, getHeight()/2 - startBtn.height/2);
        startBtn.draw(g);
    }

    private ImageIcon resizeIcon(String path, int width, int height) {
        ImageIcon icon = new ImageIcon(getClass().getResource(path));
        Image img = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }
}