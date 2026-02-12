package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Random;
import model.GameSettings;

/**
 * A specialized JPanel that renders a procedural "felt" texture background.
 * <p>
 * <strong>Optimization:</strong> instead of loading a large image file, it generates a small
 * 64x64 noise texture in memory and tile it over a gradient.
 * This allows for dynamic color changing (theming) without needing multiple image assets.
 * </p>
 */
public class BoardBackgroundPanel extends JPanel {

    // --- CONSTANTS FOR TEXTURE GENERATION ---
    private static final int TEXTURE_SIZE       = 64;
    private static final int NOISE_BASE_ALPHA   = 10;
    private static final int NOISE_VARIANCE     = 20;

    private BufferedImage feltTexture;

    public BoardBackgroundPanel() {
        setLayout(new GridBagLayout()); // Keeps added components centered
        createFeltTexture();
    }

    /**
     * Generates a semi-transparent noise pattern.
     */
    private void createFeltTexture() {
        feltTexture = new BufferedImage(TEXTURE_SIZE, TEXTURE_SIZE, BufferedImage.TYPE_INT_ARGB);
        Random rand = new Random();

        for (int y = 0; y < TEXTURE_SIZE; y++) {
            for (int x = 0; x < TEXTURE_SIZE; x++) {

                // 1. Generate a random alpha (transparency) for the noise
                int alpha = NOISE_BASE_ALPHA + rand.nextInt(NOISE_VARIANCE);

                // 2. Randomly choose black or white noise
                int colVal = (rand.nextBoolean()) ? 255 : 0;

                // 3. Pack into ARGB integer
                // Structure: [AA] [RR] [GG] [BB]
                int color = (alpha  << 24) |
                            (colVal << 16) |
                            (colVal << 8)  |
                            colVal;

                feltTexture.setRGB(x, y, color);
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();

        // 1. Get dynamic colors from settings
        Color[] themeColors = GameSettings.getInstance().getThemeColors();
        Color light = themeColors[0];
        Color dark  = themeColors[1];

        // 2. Paint gradient background (the base)
        GradientPaint gradient = new GradientPaint(0, 0, light, 0, getHeight(), dark);
        g2.setPaint(gradient);
        g2.fillRect(0, 0, getWidth(), getHeight());

        // 3. Apply texture overlay (the detail)
        // Use pre-generated image to create a repeating pattern
        TexturePaint tp = new TexturePaint(feltTexture, new Rectangle(0, 0, 64, 64));
        g2.setPaint(tp);
        g2.fillRect(0, 0, getWidth(), getHeight());

        g2.dispose();
    }
}
