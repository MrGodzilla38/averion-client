package dev.averion.client;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import javax.imageio.ImageIO;

/** Small artwork baked into colored horizontal runs once, shared by the native canvas adapters. */
final class MenuArtwork {
    static final MenuArtwork WORDMARK = new MenuArtwork("wordmark");
    static final MenuArtwork MODULES = new MenuArtwork("modules");
    static final MenuArtwork LOGO = new MenuArtwork("logo");

    final int width;
    private final int[] runs;
    private final int[] colors;

    private MenuArtwork(String name) {
        String path = "/assets/averion_client/gui/" + name + ".png";
        try (InputStream stream = MenuArtwork.class.getResourceAsStream(path)) {
            BufferedImage mask = ImageIO.read(stream);
            width = mask.getWidth();
            int[] runBuffer = new int[width * mask.getHeight()];
            int[] colorBuffer = new int[width * mask.getHeight()];
            int count = 0;
            for (int y = 0; y < mask.getHeight(); y++) {
                int x = 0;
                while (x < width) {
                    int start = x++;
                    int argb = mask.getRGB(start, y);
                    while (x < width && mask.getRGB(x, y) == argb) {
                        x++;
                    }
                    if ((argb >>> 24) != 0) {
                        runBuffer[count] = (y << 16) | (start << 8) | x;
                        colorBuffer[count] = argb;
                        count++;
                    }
                }
            }
            runs = Arrays.copyOf(runBuffer, count);
            colors = Arrays.copyOf(colorBuffer, count);
        } catch (IOException ex) {
            throw new IllegalStateException(path, ex);
        }
    }

    void draw(GuiCanvas canvas, int x, int y) {
        for (int i = 0; i < runs.length; i++) {
            int run = runs[i];
            int row = y + ((run >>> 16) & 255);
            canvas.fill(x + ((run >>> 8) & 255), row, x + (run & 255), row + 1, colors[i]);
        }
    }

    static void hudIcon(GuiCanvas c, int x, int y, int ink) {
        c.fill(x + 2, y, x + 27, y + 2, ink);
        c.fill(x, y + 2, x + 2, y + 17, ink);
        c.fill(x + 27, y + 2, x + 29, y + 17, ink);
        c.fill(x + 2, y + 17, x + 27, y + 19, ink);
        c.fill(x + 5, y + 5, x + 10, y + 9, ink);
        c.fill(x + 12, y + 5, x + 22, y + 7, ink);
        c.fill(x + 12, y + 9, x + 18, y + 11, ink);
        c.fill(x + 11, y + 21, x + 18, y + 23, ink);
    }

    static void fpsIcon(GuiCanvas c, int x, int y, int ink) {
        c.fill(x, y + 2, x + 2, y + 22, ink);
        c.fill(x + 2, y + 20, x + 29, y + 22, ink);
        c.fill(x + 6, y + 12, x + 10, y + 17, ink);
        c.fill(x + 13, y + 7, x + 17, y + 17, ink);
        c.fill(x + 20, y + 1, x + 24, y + 17, ink);
    }
}
