package ui;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.util.Random;

public class MarbleButton extends JButton {

    // --- TEXTURE CONFIGURATION ---
    private static final int TEXTURE_BLOB_COUNT = 20;
    private static final int TEXTURE_MAX_SIZE   = 40;
    private static final int TEXTURE_MIN_SIZE   = 20;
    private static final int TEXTURE_ALPHA      = 120;

    private static final Color CLOUD_OVERLAY = new Color(
            UIConstants.CLOUD_COLOR.getRed(),
            UIConstants.CLOUD_COLOR.getGreen(),
            UIConstants.CLOUD_COLOR.getBlue(),
            TEXTURE_ALPHA
    );

    public MarbleButton(String text) {
        super(text);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setForeground(UIConstants.MARBLE_TEXT);
        setFont(UIConstants.FONT_MARBLE_BUTTON_MENU);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Styling the border
        Border outer = BorderFactory.createLineBorder(UIConstants.DARKER_BORDER, 1);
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
        g2.setColor(UIConstants.IVORY_BASE);
        g2.fillRect(0, 0, w, h);


        // --- LAYER 2: Subsurface "Clouding" (Soft blobs) ---
        // Use text hashcode to ensure the pattern is static for each specific button
        Random rand = new Random(getText().hashCode());

        g2.setColor(CLOUD_OVERLAY);

        for (int i = 0; i < TEXTURE_BLOB_COUNT; i++) {
            int blobSize = rand.nextInt(TEXTURE_MAX_SIZE) + TEXTURE_MIN_SIZE;
            int x = rand.nextInt(w + 20) - 10;
            int y = rand.nextInt(h + 20) - 10;
            g2.fill(new Ellipse2D.Double(x - blobSize / 2.0, y - blobSize / 2.0, blobSize, blobSize));
        }

        // --- LAYER 3: Interactive effects ---
        if (getModel().isPressed()) {
            // Darken when clicked
            g2.setColor(UIConstants.MARBLE_DARK);
            g2.fillRect(0, 0, w, h);
        }
        else if (getModel().isRollover()) {
            // Subtle lighten on hover to make it look polished
            g2.setColor(UIConstants.MARBLE_LIGHT);
            g2.fillRect(0, 0, w, h);
        }
        g2.dispose();

        // Paint text on top of everything
        super.paintComponent(g);
    }
}
