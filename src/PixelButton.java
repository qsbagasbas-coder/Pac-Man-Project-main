import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Rectangle;

public class PixelButton {
    
    // Position and Size
    private Rectangle bounds;
    private String text;
    private Font font;
    
    // State
    private boolean isHovered = false;
    private boolean isPressed = false;
    
    // Colors (Matched to your Waffle theme)
    private Color bodyColor = new Color(245, 222, 179); // Wheat/Waffle color
    private Color shadowColor = new Color(139, 69, 19); // Chocolate brown
    private Color highlightColor = new Color(255, 248, 220); // Cornsilk (light frosting)
    private Color textColor = new Color(101, 67, 33); // Dark Brown text

    int x, y, width, height;

    public PixelButton(String text, int x, int y, int width, int height, Font font) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.bounds = new Rectangle(x, y, width, height);
        this.text = text;
        this.font = font;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
        this.bounds = new Rectangle(x, y, width, height);  // update bounds too!
    }

    public void draw(Graphics g) {
        int x = this.x;
        int y = this.y;
        
        // If pressed, we shift the button down to look like it's being pushed
        int offset = isPressed ? 2 : 0; 
        
        // 1. Draw Drop Shadow (The dark part underneath)
        // We don't move this when pressed, so the button moves "into" the shadow
        if (!isPressed) {
            g.setColor(new Color(0, 0, 0, 100)); // Semi-transparent black
            g.fillRect(x + 4, y + 4, bounds.width, bounds.height);
        }

        // 2. Draw Main Body (The Wafer)
        g.setColor(bodyColor);
        if (isHovered) {
            g.setColor(bodyColor.brighter()); // Light up when hovered
        }
        g.fillRect(x + offset, y + offset, bounds.width, bounds.height);

        // 3. Draw 3D Highlights (Top and Left edges)
        g.setColor(highlightColor);
        g.fillRect(x + offset, y + offset, bounds.width, 4); // Top edge
        g.fillRect(x + offset, y + offset, 4, bounds.height); // Left edge

        // 4. Draw 3D Lowlights/Borders (Bottom and Right edges)
        g.setColor(shadowColor);
        g.fillRect(x + offset, y + bounds.height - 4 + offset, bounds.width, 4); // Bottom
        g.fillRect(x + bounds.width - 4 + offset, y + offset, 4, bounds.height); // Right
        g.drawRect(x + offset, y + offset, bounds.width, bounds.height); // Outline

        // 5. Draw Text (Centered)
        g.setFont(font);
        g.setColor(textColor);
        
        // Math to center the text exactly
        FontMetrics metrics = g.getFontMetrics(font);
        int textX = x + offset + (bounds.width - metrics.stringWidth(text)) / 2;
        int textY = y + offset + ((bounds.height - metrics.getHeight()) / 2) + metrics.getAscent();
        
        g.drawString(text, textX, textY);
    }
    
    // Helper to check if mouse is over the button
    public boolean contains(int x, int y) {
        return bounds.contains(x, y);
    }
    
    // Setters for state
    public void setHovered(boolean hovered) { this.isHovered = hovered; }
    public void setPressed(boolean pressed) { this.isPressed = pressed; }
}