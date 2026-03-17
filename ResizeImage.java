import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;

public class ResizeImage {
    public static void main(String[] args) {
        try {
            File input = new File("images/stoneWall.png");
            if (!input.exists()) input = new File("src/images/stoneWall.png");
            if (!input.exists()) input = new File("bin/images/stoneWall.png");

            BufferedImage original = ImageIO.read(input);
            int newSize = 64; // Plenty of detail for a 32x32 game tile
            BufferedImage resized = new BufferedImage(newSize, newSize, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = resized.createGraphics();
            g2d.drawImage(original.getScaledInstance(newSize, newSize, Image.SCALE_SMOOTH), 0, 0, null);
            g2d.dispose();

            File outSrc = new File("src/images/stoneWall.png");
            ImageIO.write(resized, "png", outSrc);
            System.out.println("Rewrote src/images/stoneWall.png to 64x64.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
