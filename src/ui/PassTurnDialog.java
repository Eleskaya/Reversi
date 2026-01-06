package ui;

import model.GameSettings;
import javax.swing.*;
import java.awt.*;

public class PassTurnDialog extends JDialog {

    public PassTurnDialog(JFrame parent, String title, String message) {
        super(parent, title, true); // Modal
        setUndecorated(true);
        setBackground(new Color(0,0,0,0)); // Transparent for custom shape

        setContentPane(new PassTurnPanel(title, message));
        pack();
        setLocationRelativeTo(parent);
    }

    private class PassTurnPanel extends JPanel {
        public PassTurnPanel(String title, String message) {
            setPreferredSize(new Dimension(400,220));
            setLayout(new BorderLayout());
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

            // 1. Message area
            JPanel centerPanel = new JPanel(new GridLayout(2, 1));
            centerPanel.setOpaque(false);

            JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
            lblTitle.setFont(UIConstants.FONT_DIALOG_TITLE);
            lblTitle.setForeground(getTextColor());

            // Use HTML for multiline centering
            JLabel lblMsg = new JLabel("<html><center>" + message + "</center></html>", SwingConstants.CENTER);
            lblMsg.setFont(UIConstants.FONT_DIALOG_BODY);
            lblMsg.setForeground(getTextColor());

            centerPanel.add(lblTitle);
            centerPanel.add(lblMsg);
            add(centerPanel, BorderLayout.CENTER);

            // 2. Button area
            JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            btnPanel.setOpaque(false);

            MarbleButton btnOK = new MarbleButton("OK");
            btnOK.setPreferredSize(new Dimension(100,40));
            btnOK.addActionListener(e -> dispose());

            btnPanel.add(btnOK);
            add(btnPanel, BorderLayout.SOUTH);
        }

        private Color getTextColor() {
            // Gold text for wood, silver/white for metal
            if (GameSettings.getInstance().currentStyle == GameSettings.BoardStyle.MODERN_METAL) {
                return UIConstants.METAL_TEXT;
            } else {
                return UIConstants.WOOD_TEXT; // Gold
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w  = getWidth();
            int h = getHeight();

            // Check style setting
            GameSettings.BoardStyle style = GameSettings.getInstance().currentStyle;
            Paint bgPaint;
            Color borderColor;

            if (style == GameSettings.BoardStyle.MODERN_METAL) {
                // --- METAL STYLE ---
                bgPaint = new GradientPaint(0, 0, UIConstants.METAL_LIGHT, w, h, UIConstants.METAL_DARK);
                borderColor = UIConstants.METAL_BORDER;
            } else {
                // --- WOOD STYLE ---
                bgPaint = new GradientPaint(0, 0, UIConstants.WOOD_LIGHT, w, h, UIConstants.WOOD_DARK);
                borderColor = UIConstants.WOOD_BORDER;
            }

            // Draw background
            g2.setPaint(bgPaint);
            g2.fillRoundRect(5,5,w-10,h-10,20,20);

            // Draw border
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(5,5,w-10,h-10,20,20);
        }
    }
}
