package ui;

import java.awt.*;

public class ToggleMarbleButton extends MarbleButton {
    private boolean isSelected = false;
    // A greenish overlay color to indicate selection
    private final Color selectedTint = new Color(40, 100, 40, 100);

    public ToggleMarbleButton(String text) {
        super(text);
        // Make font slightly smaller for settings buttons so they fit in a row
        setFont(new Font("Times New Roman", Font.BOLD, 16));
    }

    public void setSelected(boolean b) {
        this.isSelected = b;
        repaint(); // Force a redraw to show the new color
    }

    public boolean isSelected() {
        return isSelected;
    }

    @Override
    protected void paintComponent(Graphics g) {
        // 1. Let the standard MarbleButton paint the stone texture first
        super.paintComponent(g);

        // 2. If selected, draw a semi-transparent overlay top make it look "active"
        if (isSelected) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Draw an "inner shadow" or Tint to show it is pressed/active
            g2.setColor(selectedTint);
            g2.fillRect(0, 0, getWidth(), getHeight());

            // Add a gold border to highlight selection
            g2.setColor(new Color(255, 215, 0)); // Gold
            g2.setStroke(new BasicStroke(2));
            g2.drawRect(1, 1, getWidth()-3, getHeight()-3);

            g2.dispose();
        }
    }
}
