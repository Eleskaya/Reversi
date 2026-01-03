package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Random;
import model.GameSettings;

public class BoardBackgroundPanel extends JPanel {
    private BufferedImage feltTexture;

    public BoardBackgroundPanel() {
        setLayout(new GridBagLayout()); // Keeps buttons centered
        createFeltTexture();
    }

    private void createFeltTexture() {
        // We use a small tile size; TexturePaint repeats it.
        int size = 64;
        feltTexture = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Random rand = new Random();

        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int alpha = 10 + rand.nextInt(20);
                int colVal = (rand.nextBoolean()) ? 255 : 0;
                int color = (alpha << 24) | (colVal << 16) | (colVal << 8) | colVal;
                feltTexture.setRGB(x, y, color);
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        // 1. GET DYMANIC COLORS FROM SETTINGS
        Color[] themeColors = GameSettings.getInstance().getThemeColors();
        Color light = themeColors[0];
        Color dark = themeColors[1];

        // 2. Paint gradient
        GradientPaint gradient = new GradientPaint(0, 0, light, 0, getHeight(), dark);
        g2.setPaint(gradient);
        g2.fillRect(0, 0, getWidth(), getHeight());

        // 3. APPLY TEXTURE
        TexturePaint tp = new TexturePaint(feltTexture, new Rectangle(0, 0, 64, 64));
        g2.setPaint(tp);
        g2.fillRect(0, 0, getWidth(), getHeight());

        g2.dispose();
    }
}
