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
            lblTitle.setFont(new Font("Serif", Font.BOLD, 28));
            lblTitle.setForeground(getTextColor());

            JLabel lblMsg = new JLabel("<html><center>" + message + "</center></html>", SwingConstants.CENTER);
            lblMsg.setFont(new Font("SansSerif", Font.PLAIN, 16));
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
                return new Color(220,220,230);
            } else {
                return new Color(255,215,0); // Gold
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

            if (style == GameSettings.BoardStyle.MODERN_METAL) {
                // --- METAL STYLE ---
                Color metalDark = new Color(40,40,45);
                Color metalLight = new Color(100,100,110);
                GradientPaint gp = new GradientPaint(0, 0, metalLight, w, h, metalDark);
                g2.setPaint(gp);
                g2.fillRoundRect(5,5,w-10,h-10,20,20);

                // Blue/cyan border
                g2.setColor(new Color(100,200,255,100));
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(5,5,w-10,h-10,20,20);
            } else {
                // --- WOOD STYLE ---
                Color woodDark = new Color(70,40,20);
                Color woodLight = new Color(110,65,35);
                GradientPaint gp = new GradientPaint(0, 0, woodLight, w, h, woodLight);
                g2.setPaint(gp);
                g2.fillRoundRect(5,5,w-10,h-10,20,20);

                // Gold border
                g2.setColor(new Color(255,215,0,100));
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(5,5,w-10,h-10,20,20);
            }
        }
    }
}
