package ui;

import java.awt.*;


public class DiscRenderer {

    private static final Color DROP_SHADOW_COLOR = new Color(0, 0, 0, 60);
    private static final Color REFLECTION_COLOR  = new Color(255, 255, 255, 50);
    private static final Color OUTLINE_COLOR     = new Color(0, 0, 0, 100);

    public static void drawDisc(Graphics2D g2, int x, int y, int size, Color color) {
        if (size <= 0) return;

        // 1. Drop shadow
        g2.setColor(DROP_SHADOW_COLOR);
        g2.fillOval(x+2, y+3, size, size);

        // 2. Prepare gradient colors
        Point center = new Point(x+size/2, y+size/2);
        Point focus = new Point(x+size/3, y+size/3);
        float[] dist = {0.0f, 0.85f, 1.0f};
        Color[] colors;

        if (color.equals(Color.WHITE)) {
            colors = new Color[]{UIConstants.W_HIGHLIGHT, UIConstants.W_MAIN, UIConstants.W_SHADOW};
        } else {
            colors = new Color[]{UIConstants.B_HIGHLIGHT, UIConstants.B_MAIN, UIConstants.B_SHADOW};
        }

        // 3. Draw sphere
        RadialGradientPaint p = new RadialGradientPaint(center, size / 2, focus, dist, colors, MultipleGradientPaint.CycleMethod.NO_CYCLE);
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
