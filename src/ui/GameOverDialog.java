package ui;

import model.GameSettings;
import javax.swing.*;
import java.awt.*;

public class GameOverDialog extends JDialog {

    // Store player data
    private final String p1Name;
    private final String p2Name;
    private final int p1Score;
    private final int p2Score;
    private final boolean p1IsBlack; // To know which icon to draw

    private final Runnable onRematch;

    public GameOverDialog(
            JFrame parent,
            int blackScore,
            int whiteScore,
            String p1Name,
            String p2Name,
            Runnable onRematch) {

        super(parent, "Game ended", true); // true makes it modal (blocks input)
        this.p1Name = p1Name;
        this.p2Name = p2Name;
        this.onRematch = onRematch;

        // Map colors to players
        GameSettings s = GameSettings.getInstance();
        this.p1IsBlack = (s.player1Color == GameSettings.PlayerColor.BLACK);

        this.p1Score = (p1IsBlack) ? blackScore : whiteScore;
        this.p2Score = (p1IsBlack) ? whiteScore : blackScore;

        setUndecorated(true); // Removes standard OS window borders
        setBackground(new Color(0,0,0,0)); // Transparent background for custom shape

        // Main content panel
        setContentPane(new AwardPanel());
        pack();
        setLocationRelativeTo(parent); // Center on screen
    }

    private class AwardPanel extends JPanel {

        // Layout constants
        private static final Dimension DIALOG_SIZE  = new Dimension(500, 300);
        private static final Dimension ICON_SIZE    = new Dimension(45, 45);

        // Buttons size
        private static final Dimension BTN_REMATCH_SIZE = new Dimension(130,45);
        private static final Dimension BTN_CLOSE_SIZE   = new Dimension(110,45);

        public AwardPanel() {
            setPreferredSize(DIALOG_SIZE);
            setLayout(new BorderLayout());
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

            // 1. Top section (title)
            JLabel titleLabel = new JLabel(getWinnerTitle(), SwingConstants.CENTER);
            titleLabel.setFont(UIConstants.FONT_DIALOG_TITLE);
            titleLabel.setForeground(UIConstants.DIALOG_TEXT_DARK);
            add(titleLabel, BorderLayout.NORTH);

            // 2. Center section (score and icon)
            JPanel centerPanel = new JPanel(new GridBagLayout());
            centerPanel.setOpaque(false);

            // Winner icon
            JLabel iconLabel = new JLabel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    int d = Math.min(getWidth(), getHeight());
                    int size = d - 8; // makes disc icon fit the panel

                    int x = (getWidth() - size) / 2;
                    int y = (getHeight() - size) / 2;

                    Color winnerColor;
                    if (p1Score > p2Score) {
                        winnerColor = p1IsBlack ? Color.BLACK : Color.WHITE;
                    } else if (p2Score > p1Score) {
                        winnerColor = p1IsBlack ? Color.WHITE : Color.BLACK;
                    } else {
                        winnerColor = Color.GRAY;
                    }

                    if (winnerColor ==  Color.GRAY) {
                        g2.setColor(Color.GRAY);
                        g2.fillOval(x, y, size, size);
                        g2.setColor(new Color(0,0,0,50));
                        g2.drawOval(x, y, size, size);
                    }
                    else {
                        DiscRenderer.drawDisc(g2, x, y, size, winnerColor);
                    }
                }
                @Override
                public Dimension getPreferredSize() {
                    return ICON_SIZE;
                }
            };

            String scoreText = String.format("%s (%d)  -  (%d) %s", p1Name, p1Score, p2Score, p2Name);

            JLabel scoreLabel = new JLabel(scoreText, SwingConstants.CENTER);
            scoreLabel.setFont(UIConstants.FONT_DIALOG_BODY);
            scoreLabel.setForeground(UIConstants.DIALOG_TEXT_BODY);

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

            MarbleButton btnRematch = new MarbleButton("Rematch");
            btnRematch.setPreferredSize(BTN_REMATCH_SIZE);
            btnRematch.addActionListener(e -> {
                dispose(); // Close dialog
                onRematch.run(); // reset game
            });

            MarbleButton btnClose = new MarbleButton("Close");
            btnClose.setPreferredSize(BTN_CLOSE_SIZE);
            btnClose.addActionListener(e -> dispose());

            btnPanel.add(btnRematch);
            btnPanel.add(btnClose);
            add(btnPanel, BorderLayout.SOUTH);
        }

        private String getWinnerTitle() {
            if (p1Score > p2Score) return p1Name.toUpperCase() + " WINS";
            if (p2Score > p1Score) return p2Name.toUpperCase() + " WINS";
            return "DRAW";
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // 1. Draw plate background
            Color darkMetal, lightMetal;
            if (p1Score == p2Score) { // Draw: silver
                darkMetal = UIConstants.SILVER_DARK;
                lightMetal = UIConstants.SILVER_LIGHT;
            } else { // Winner: gold
                darkMetal = UIConstants.GOLD_DARK;
                lightMetal = UIConstants.GOLD_LIGHT;
            }

            GradientPaint platePaint = new GradientPaint(0, 0, darkMetal, w, h, lightMetal);
            g2.setPaint(platePaint);
            g2.fillRoundRect(5, 5, w-10, h-10, 20, 20);

            // 3. Draw inner bevel to look carved
            g2.setColor(UIConstants.PLATE_HIGHLIGHT); // highlight
            g2.drawRoundRect(7,7,w-14,h-14,18,18);

            g2.setColor(UIConstants.PLATE_SHADOW); // shadow
            g2.drawRoundRect(5,5,w-10,h-10,20,20);
        }
    }
}
