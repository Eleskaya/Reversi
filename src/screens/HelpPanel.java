package screens;

import ui.BoardBackgroundPanel;
import ui.MarbleButton;
import ui.UIConstants;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class HelpPanel extends BoardBackgroundPanel {

    private static final String RULES_TEXT = buildRulesText();

    public HelpPanel(ActionListener onBack) {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        // 1. Title
        JLabel title = new JLabel("GAME RULES", SwingConstants.CENTER);
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_COLOR);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        add(title, BorderLayout.NORTH);

        // 2. Scrollable text area
        JScrollPane scrollPane = createRulesScrollPane();
        add(scrollPane, BorderLayout.CENTER);

        // 3. Bottom button panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0,0, 0));

        MarbleButton btnBack = new MarbleButton("Back to menu");
        btnBack.setPreferredSize(new Dimension(200, 45));
        btnBack.addActionListener(onBack);

        buttonPanel.add(btnBack);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    /**
     * Creates the styled text area inside a transparent scroll pane.
     */
    private JScrollPane createRulesScrollPane() {
        JTextArea textArea = new JTextArea(RULES_TEXT);
        textArea.setFont(UIConstants.FONT_NORMAL);
        textArea.setForeground(UIConstants.TEXT_COLOR);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setEditable(false);
        textArea.setOpaque(false); // Transparent to show background
        textArea.setMargin(new Insets(10, 20, 10, 20));
        // Reset caret to top so scrollbar starts at the beginning
        textArea.setCaretPosition(0);

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.WHITE));
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

        // Speed up scrolling slightly for better UX
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        return scrollPane;
    }

    /**
     * Constructs the rules text using a StringBuilder
     */
    private static String buildRulesText() {
        return "Welcome to Reversi!\n\n" +
                "BASICS: \n" +
                "Two players compete, using 64 identical game pieces (disks) that are light on one side " +
                "and dark on the other. Each player chooses one color to use throughout the game. " +
                "Players take turns placing one disk on an empty square, with their assigned color facing up.\n\n" +

                "CAPTURE:\n" +
                "After a play is made, any disks of the opponent's color that lie in a straight " +
                "line bounded by the one just played and another one in the current player's color " +
                "are turned over (flipped).\n\n" +

                "RULES:\n" +
                "The game begins with four disks placed in a square in the middle of the grid, two " +
                " facing light-side up, two dark-side up, so that the same-colored disks are on a diagonal.\n" +

                "The dark player moves first.\n" +

                "Dark must place a piece on the board and so that there exists at least one straight (horizontal, " +
                "vertical, or diagonal) occupied line between the new piece and another dark piece, with one " +
                "or more contiguous light pieces between them.\n" +

                "For move one, dark has four options shown by translucently drawn pieces.\n" +
                "Play always alternates unless one player has no legal move, in which case they pass.\n" +

                "After placing a dark disk, dark turns over (flips to dark, captures) the single disk " +
                "(or chain of light disks) on the line between the new piece and an anchoring dark piece.\n" +

                "Multiple chains of disks may be captured in a single move.\n" +
                "A valid move is one where at least one piece is reversed (flipped over).\n" +

                "Then light plays.\n" +

                "This player operates under the same rules, with the roles reversed.\n" +
                "Possibilities at this time appear thus (indicated by transparent pieces).\n" +
                "Players take alternate turns.\n" +
                "If one player cannot make a valid move, play passes back to the other player.\n\n" +

                "WINNING:\n" +
                "The game ends when the grid has filled up or neither player can make a valid move.\n" +
                "The player with the most pieces on the board at the end of the game wins.\n" +
                "The game is scored by counting the number of discs in each player's color.\n" +
                "If the game ended before the grid was completely filled, any empty squares are scored for the winner.\n\n" +

                "Source: https://en.wikipedia.org/wiki/Reversi";
    }
}
