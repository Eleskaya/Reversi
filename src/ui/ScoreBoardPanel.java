package ui;

import javax.swing.*;
import java.awt.*;
import model.GameSettings;

public class ScoreBoardPanel extends JPanel {
    private JLabel lblP1Name;
    private JLabel lblP2Name;
    private JLabel lblP1Score;
    private JLabel lblP2Score;

    public ScoreBoardPanel(String p1Name, String p2Name) {
        setBackground(UIConstants.SCOREBOARD_BG);

        // Compound border: matte (gold line at bottom) + empty (padding)
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0,0,2,0, UIConstants.SCOREBOARD_BORDER),
                BorderFactory.createEmptyBorder(10,20,10,20)
        ));
        setLayout(new BorderLayout());

        // Player 1 section (pass true to indicate this is player 1)
        JPanel p1 = createPlayerSection(p1Name, true);

        // Center "VS" label
        JLabel vsLabel = new JLabel("VS");
        vsLabel.setForeground(UIConstants.TEXT_VS);
        vsLabel.setFont(UIConstants.FONT_VS);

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

    private JPanel createPlayerSection(String name, boolean isPlayer1) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        p.setOpaque(false);

        // Dynamic disc icon component
        JComponent discIcon = new JComponent() {
            @Override
            public Dimension getPreferredSize() { return new Dimension(40, 40); }

            @Override
            protected void paintComponent(Graphics g) {
                // 1. Dynamically check settings every at every repaint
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
        lblName.setForeground(UIConstants.TEXT_COLOR);
        lblName.setFont(UIConstants.FONT_PLAYER_NAME);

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
     * Updates the displayed scores and maps counts to the player based on settings.
     * @param blackCount Score for player with black discs
     * @param whiteCount Score for player with white discs
     */
    public void updateScores(int blackCount, int whiteCount) {
        GameSettings s = GameSettings.getInstance();

        // 1. Map counts to players
        int p1Score = (s.player1Color == GameSettings.PlayerColor.BLACK) ? blackCount : whiteCount;
        int p2Score = (s.player1Color == GameSettings.PlayerColor.BLACK) ? whiteCount : blackCount;

        // 2. Update text
        lblP1Score.setText(String.valueOf(p1Score));
        lblP2Score.setText(String.valueOf(p2Score));

        // 3. Highlight the leader if they are winning or both if tied
        lblP1Score.setForeground(p1Score >= p2Score ? UIConstants.ACCENT_COLOR : UIConstants.TEXT_COLOR);
        lblP2Score.setForeground(p2Score >= p1Score ? UIConstants.ACCENT_COLOR : UIConstants.TEXT_COLOR);

        // Force repaint to update the disc icons if colors changed
        repaint();
    }
}
