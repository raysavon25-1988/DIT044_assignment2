package View;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class ImageManager {
    private final Map<String, BufferedImage> images = new HashMap<>();

    public void registerImage(String type, String resourcePath) {
        try (InputStream input = ImageManager.class.getResourceAsStream(resourcePath)) {
            if (input == null) throw new IOException("Resource not found: " + resourcePath);
            BufferedImage image = ImageIO.read(input);
            if (image == null) throw new IOException("Unsupported image: " + resourcePath);
            images.put(type, image);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not load vehicle image", ex);
        }
    }

    public BufferedImage getImage(String type) {
        BufferedImage image = images.get(type);
        if (image == null) throw new IllegalArgumentException("Unknown vehicle image: " + type);
        return image;
    }

    public int getWidth(String type) { return getImage(type).getWidth(); }
    public int getHeight(String type) { return getImage(type).getHeight(); }
}
