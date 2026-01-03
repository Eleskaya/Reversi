package ui;

import javax.swing.*;
import java.awt.*;

public class GameOverDialog extends JDialog {
    private final int blackScore;
    private final int whiteScore;
    private final Runnable onRematch;

    public GameOverDialog(JFrame parent, int blackScore, int whiteScore, Runnable onRematch) {
        super(parent, "Game ended", true); // true makes it modal (blocks input)
        this.blackScore = blackScore;
        this.whiteScore = whiteScore;
        this.onRematch = onRematch;

        setUndecorated(true); // Removes standard OS window borders
        setBackground(new Color(0,0,0,0)); // Transparent background for custom shape

        // Main content panel
        setContentPane(new AwardPanel());
        pack();
        setLocationRelativeTo(parent); // Center on screen
    }

    private class AwardPanel extends JPanel {
        public AwardPanel() {
            setPreferredSize(new Dimension(450, 300));
            setLayout(new BorderLayout());
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

            // 1. Top section (title)
            JLabel titleLabel = new JLabel(getWinnerTitle(), SwingConstants.CENTER);
            titleLabel.setFont(new Font("Serif", Font.BOLD, 32));
            titleLabel.setForeground(new Color(50,40,30)); // Dark text
            add(titleLabel, BorderLayout.NORTH);

            // 2. Center section (score and icon)
            JPanel centerPanel = new JPanel(new GridBagLayout());
            centerPanel.setOpaque(false);

            // Score text
            String scoreText = String.format("Black  %d  -  %d  White", blackScore, whiteScore);
            JLabel scoreLabel = new JLabel(scoreText);
            scoreLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
            scoreLabel.setForeground(new Color(60,60,60));

            // Winner icon
            JLabel iconLabel = new JLabel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    if (blackScore > whiteScore) g2.setColor(Color.BLACK);
                    else if (whiteScore > blackScore) g2.setColor(Color.WHITE);
                    else g2.setColor(Color.GRAY);

                    g2.fillOval(0,0,40,40);
                    g2.setColor(new Color(0,0,0,50));
                    g2.drawOval(0,0,40,40);
                }
                @Override
                public Dimension getPreferredSize() { return new Dimension(45,45); }
            };

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.insets = new Insets(10,0,10,0);
            centerPanel.add(iconLabel, gbc);

            gbc.gridy = 1;
            centerPanel.add(scoreLabel, gbc);

            add(centerPanel, BorderLayout.CENTER);

            // 3. Bottom section (buttons)
            JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
            btnPanel.setOpaque(false);

            JButton btnRematch = createButton("Rematch");
            btnRematch.addActionListener(e -> {
                dispose(); // Close dialog
                onRematch.run(); // reset game
            });

            JButton btnClose = createButton("Close");
            btnClose.addActionListener(e -> dispose());

            btnPanel.add(btnRematch);
            btnPanel.add(btnClose);
            add(btnPanel, BorderLayout.SOUTH);
        }

        private String getWinnerTitle() {
            if (blackScore > whiteScore) return "BLACK WINS";
            if (whiteScore > blackScore) return "WHITE WINS";
            return "DRAW";
        }

        private JButton createButton(String text) {
            JButton btn = new JButton(text);
            btn.setFont(new Font("SansSerif", Font.BOLD, 14));
            btn.setForeground(Color.WHITE);
            btn.setBackground(new Color(40,40,40));
            btn.setFocusPainted(false);
            btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200,200,200),1),
                    BorderFactory.createEmptyBorder(8,20,8,20)
            ));
            return btn;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // 1. Draw plate background
            Color darkMetal, lightMetal;
            if (blackScore == whiteScore) { // Draw: silver
                darkMetal = new Color(150,150,160);
                lightMetal = new Color(220,220,230);
            } else { // Winner: gold
                darkMetal = new Color(180, 140, 50);
                lightMetal = new Color(255, 230, 150);
            }

            GradientPaint platePaint = new GradientPaint(0, 0, darkMetal, w, h, lightMetal);
            g2.setPaint(platePaint);
            g2.fillRoundRect(5, 5, w-10, h-10, 20, 20);

            // 3. Draw inner bevel to look carved
            g2.setColor(new Color(255,255,255,100)); // highlight
            g2.drawRoundRect(7,7,w-14,h-14,18,18);

            g2.setColor(new Color(0,0,0,50)); // shadow
            g2.drawRoundRect(5,5,w-10,h-10,20,20);
        }
    }
}
