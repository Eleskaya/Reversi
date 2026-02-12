package ui;

import java.awt.*;
import java.awt.geom.Point2D;

/**
 * Utility class for rendering 3D-style game discs.
 * <p>
 * <strong>Optimization:</strong> Uses pre-allocated arrays and colors to avoid
 * creating garbage objects during the render loop.
 * </p>
 */
public class DiscRenderer {

    // --- CONSTANTS ---
    private static final Color DROP_SHADOW_COLOR = new Color(0, 0, 0, 60);
    private static final Color REFLECTION_COLOR  = new Color(255, 255, 255, 50);
    private static final Color OUTLINE_COLOR     = new Color(0, 0, 0, 100);

    // Gradient fractions (0% -> 85% -> 100%)
    private static final float[] DISTRIBUTIONS = {0.0f, 0.85f, 1.0f};

    // --- PRE-DEFINED PALETTES ---

    // White piece: bright white -> main white -> darker shadow
    private static final Color[] COLORS_WHITE = {
            new Color(255,255,255), // Highlight
            new Color(230,230,230), // Main
            new Color(160,160,160)  // Shadow
    };

    // Black piece: grayish highlight -> main black -> pure black
    private static final Color[] COLORS_BLACK = {
            new Color(80,80,80), // Highlight
            new Color(30,30,30), // Main
            new Color(0,0,0)     // Shadow
    };

    /**
     * Renders a single game piece with 3D effects
     */
    public static void drawDisc(
            Graphics2D g2,
            int x,
            int y,
            int size,
            Color color) {

        if (size <= 0) return;

        // 1. Drop shadow (offset + 3px)
        g2.setColor(DROP_SHADOW_COLOR);
        g2.fillOval(x+2, y+3, size, size);

        // 2. Select gradient palette
        Color[] theme;
        if (color.equals(Color.WHITE)) {
            theme = COLORS_WHITE;
        } else if (color.equals(Color.BLACK)) {
            theme = COLORS_BLACK;
        } else {
            // Fallback for custom colors (e.g. Red/Blue themes)
            // Generate a simple gradient on the fly based on the input color
            theme = new Color[] {
                    color.brighter().brighter(),
                    color,
                    color.darker()
            };
        }

        // 3. Draw sphere (radial gradient)
        // Focus point is offset to top-left to simulate light source
        Point2D center  = new Point2D.Float(x + size / 2.0f, y + size / 2.0f);
        Point2D focus   = new Point2D.Float(x + size / 3.0f, y + size / 3.0f);

        RadialGradientPaint p = new RadialGradientPaint(
                center,
                size / 2.0f,
                focus,
                DISTRIBUTIONS,
                theme,
                MultipleGradientPaint.CycleMethod.NO_CYCLE
        );

        g2.setPaint(p);
        g2.fillOval(x, y, size, size);

        // 4. Specular highlight (glossy shine)
        g2.setPaint(REFLECTION_COLOR);
        g2.fillOval(x + size / 4, y + size / 5, size / 3, size / 4);

        // 5. Outline (crisp edge)
        g2.setColor(OUTLINE_COLOR);
        g2.setStroke(new BasicStroke(1f));
        g2.drawOval(x, y, size, size);
    }
}
