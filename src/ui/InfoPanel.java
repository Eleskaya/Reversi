package ui;

import javax.swing.*;
import java.awt.*;

public class InfoPanel extends JPanel {
    private final JLabel turnLabel;
    private final JLabel scoreLabel;

    public InfoPanel() {
        setBackground((UIConstants.PANEL_COLOR));
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20)); // padding

        // Turn indicator (left)
        turnLabel = new JLabel("Turn: black");
        turnLabel.setFont(UIConstants.FONT_TITLE);
        turnLabel.setForeground(UIConstants.TEXT_COLOR);
        add(turnLabel, BorderLayout.WEST);

        // Score indicator (right)
        scoreLabel = new JLabel("Black: 2 | White: 2");
        scoreLabel.setFont(UIConstants.FONT_NORMAL);
        scoreLabel.setForeground(UIConstants.TEXT_COLOR);
        add(scoreLabel, BorderLayout.EAST);
    }

    public void updateInfo(int blackScore, int whiteScore, int currentPlayer) {
        String turn = (currentPlayer == 1) ? "Turn: Black" : "Turn: White";
        turnLabel.setText(turn);

        scoreLabel.setText("Black: " + blackScore + " | White: " + whiteScore);
    }
}
