package ui;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.util.Random;

public class MarbleButton extends JButton {
    private final Color ivoryBase = new Color(235, 233, 220);
    private final Color cloudColor = new Color(200, 198, 190);
    private final Color darkerBorder = new Color(100, 100, 105);

    public MarbleButton(String text) {
        super(text);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setForeground(new Color(40, 40, 45));
        setFont(new Font("Times New Roman", Font.BOLD, 20));

        Border outer = BorderFactory.createLineBorder(darkerBorder, 1);
        Border inner = BorderFactory.createEmptyBorder(8, 15, 8, 15);
        setBorder(BorderFactory.createCompoundBorder(outer, inner));
    }

    @Override
    protected void paintComponent(Graphics g) {
        // Ensure we stay transparent even if a UI refresh happens
        if (isContentAreaFilled()) {
            setContentAreaFilled(false);
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // --- LAYER 1: Solid base ---
        g2.setColor(ivoryBase);
        g2.fillRect(0, 0, w, h);

        // Use text hashcode to ensure the pattern is static for each specific button
        Random rand = new Random(getText().hashCode());

        // --- LAYER 2: Subsurface "Clouding" (Soft blobs) ---
        g2.setColor(new Color(cloudColor.getRed(), cloudColor.getGreen(), cloudColor.getBlue(), 120));
        for (int i = 0; i < 20; i++) {
            int blobSize = rand.nextInt(40) + 20;
            int x = rand.nextInt(w + 20) - 10;
            int y = rand.nextInt(h + 20) - 10;
            g2.fill(new Ellipse2D.Double(x - blobSize / 2.0, y - blobSize / 2.0, blobSize, blobSize));
        }

        // --- LAYER 3: Interactive effects ---
        if (getModel().isPressed()) {
            // Darken when clicked
            g2.setColor(new Color(0, 0, 0, 30));
            g2.fillRect(0, 0, w, h);
        }
        else if (getModel().isRollover()) {
            // Subtle lighten on hover to make it look polished
            g2.setColor(new Color(255, 255, 255, 60));
            g2.fillRect(0, 0, w, h);
        }
        g2.dispose();

        // Paint text on top of everything
        super.paintComponent(g);
    }
}
