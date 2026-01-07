package ui;

import java.awt.*;
import java.awt.geom.Point2D;

/**
 * Utility class for rendering 3D-style game discs.
 * <p>
 *     <strong>Optimization:</strong> Uses pre-allocated arrays and colors to avoid
 *     creating garbage objects during the render loop.
 * </p>
 */
public class DiscRenderer {

    private static final Color DROP_SHADOW_COLOR = new Color(0, 0, 0, 60);
    private static final Color REFLECTION_COLOR  = new Color(255, 255, 255, 50);
    private static final Color OUTLINE_COLOR     = new Color(0, 0, 0, 100);

    // Gradient fractions (0% -> 85% -> 100%)
    private static final float[] DISTRIBUTIONS = {0.0f, 0.85f, 1.0f};

    // pre-defined 3D palettes
    // White piece: bright white -> main white -> darker shadow
    private static final Color[] COLORS_WHITE = {
            new Color(255,255,255), // highlight
            new Color(230,230,230), // main
            new Color(160,160,160)  // shadow
    };

    // Black piece: grayish highlight -> main black -> pure black
    private static final Color[] COLORS_BLACK = {
            new Color(80,80,80), // highlight
            new Color(30,30,30), // main
            new Color(0,0,0)     // shadow
    };

    public static void drawDisc(
            Graphics2D g2,
            int x,
            int y,
            int size,
            Color color) {

        if (size <= 0) return;

        // 1. Drop shadow
        g2.setColor(DROP_SHADOW_COLOR);
        g2.fillOval(x+2, y+3, size, size);

        // 2. Select palette
        Color[] theme = (color.equals(Color.WHITE) ? COLORS_WHITE : COLORS_BLACK);

        // 3. draw sphere (radial gradient)
        Point2D center  = new Point2D.Float(x+size/2.0f, y+size/2.0f);
        Point2D focus   = new Point2D.Float(x+size/3.0f, y+size/3.0f);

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

        // 4. Specular highlight
        g2.setPaint(REFLECTION_COLOR);
        g2.fillOval(x+size/4, y+size/5, size/3, size/4);

        // 5. Outline
        g2.setColor(OUTLINE_COLOR);
        g2.setStroke(new BasicStroke(1f));
        g2.drawOval(x,y,size,size);
    }
}
