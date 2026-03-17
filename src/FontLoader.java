import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.InputStream;

public class FontLoader {

    // 1. Define a static variable to hold your font
    public static Font pixelFont;

    public static void loadFont() {
        try {
            // 2. Load the file as an InputStream (works inside JARs)
            InputStream is = FontLoader.class.getResourceAsStream("./fonts/PressStart2P-Regular.ttf");
            
            // 3. Create the font from the stream
            // TRUETYPE_FONT is for .ttf, TYPE1_FONT is for .pfa/.pfb
            pixelFont = Font.createFont(Font.TRUETYPE_FONT, is);
            
            // 4. Register it with the graphics environment (optional but recommended)
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            ge.registerFont(pixelFont);

        } catch (IOException | FontFormatException e) {
            // If it fails, print why and fallback to a default
            e.printStackTrace();
            pixelFont = new Font("Arial", Font.BOLD, 24); 
        }
    }
}