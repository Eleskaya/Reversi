package ui;

import javax.swing.*;
import java.awt.*;
import ui.DiscRenderer;
import model.GameSettings;
import ui.UIConstants;

public class ScoreBoardPanel extends JPanel {
    private JLabel lblP1Name;
    private JLabel lblP2Name;
    private JLabel lblP1Score;
    private JLabel lblP2Score;

    public ScoreBoardPanel(String p1Name, String p2Name) {
        setBackground(UIConstants.SCOREBOARD_BG);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0,0,2,0, new Color(200,160,50)),
                BorderFactory.createEmptyBorder(10,20,10,20)
        ));
        setLayout(new BorderLayout());

        // Player 1 section (pass true to indicate this is player 1)
        JPanel p1 = createPlayerSection(p1Name, true);

        // Center VS label
        JLabel vsLabel = new JLabel("VS");
        vsLabel.setForeground(new Color(200,200,200,100));
        vsLabel.setFont(new Font("Serif", Font.BOLD, 24));
        JPanel centerWrapper = new JPanel();
        centerWrapper.setOpaque(false);
        centerWrapper.add(vsLabel);

        // Player 2 section (pass false to indicate this is player 2)
        JPanel p2 = createPlayerSection(p2Name, false);

        add(p1, BorderLayout.WEST);
        add(centerWrapper, BorderLayout.CENTER);
        add(p2, BorderLayout.EAST);

    }

    public void updateNames(String name1, String name2) {
        lblP1Name.setText(name1);
        lblP2Name.setText(name2);
        revalidate();
        repaint();
    }

    // REMOVED 'Color discColor' parameter
    // ADDED logic to fetch color dynamically
    private JPanel createPlayerSection(String name, boolean isPlayer1) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        p.setOpaque(false);

        // The icon component
        JComponent discIcon = new JComponent() {
            @Override
            public Dimension getPreferredSize() { return new Dimension(40, 40); }

            @Override
            protected void paintComponent(Graphics g) {
                // 1. DYNAMICALLY CHECK SETTINGS EVERY TIME WE PAINT
                GameSettings s = GameSettings.getInstance();

                // Determine player 1's color preference
                Color p1Color = (s.player1Color == GameSettings.PlayerColor.BLACK) ? Color.BLACK : Color.WHITE;

                // Determine player 2's color (always the opposite)
                Color p2Color = (p1Color == Color.BLACK) ? Color.WHITE : Color.BLACK;

                // Select the color for THIS icon
                Color myColor = isPlayer1 ? p1Color : p2Color;

                // 2. Draw using the renderer
                DiscRenderer.drawDisc((Graphics2D)g, 0, 0, 36, myColor);
            }
        };

        JLabel lblName = new JLabel(name);
        lblName.setForeground(Color.WHITE);
        lblName.setFont(new Font("SansSerif", Font.BOLD, 16));
        if (isPlayer1) lblP1Name = lblName; else lblP2Name = lblName;

        JLabel lblScore = new JLabel("2");
        lblScore.setForeground(UIConstants.TEXT_GOLD);
        lblScore.setFont(UIConstants.FONT_SCORE);
        if (isPlayer1) lblP1Score = lblScore; else lblP2Score = lblScore;

        p.add(discIcon);
        JPanel textStack = new JPanel(new GridLayout(2, 1));
        textStack.setOpaque(false);
        textStack.add(lblName);
        textStack.add(lblScore);
        p.add(textStack);

        return p;
    }

    /**
     * Updates the displayed scores.
     * @param p1 Score for player 1 (black)
     * @param p2 Score for player 2 (white)
     */
    public void updateScores(int p1, int p2) {
        // Update text
        lblP1Score.setText(String.valueOf(p1));
        lblP2Score.setText(String.valueOf(p2));

        // Highlight the leader
        if (p1 > p2) {
            lblP1Score.setForeground(UIConstants.ACCENT_COLOR);
            lblP2Score.setForeground(Color.WHITE);
        } else if (p2 > p1) {
            lblP1Score.setForeground(Color.WHITE);
            lblP2Score.setForeground(UIConstants.ACCENT_COLOR);
        } else {
            lblP1Score.setForeground(UIConstants.ACCENT_COLOR);
            lblP2Score.setForeground(UIConstants.ACCENT_COLOR);
        }
    }
}
