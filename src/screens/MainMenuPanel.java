package screens;

import ui.MarbleButton;
import ui.BoardBackgroundPanel;
import ui.UIConstants;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class MainMenuPanel extends BoardBackgroundPanel {

    private static final Dimension BUTTON_SIZE = new Dimension(250, 50);
    private static final int BUTTON_SPACING = 15;

    public MainMenuPanel(
            ActionListener onNewGame,
            ActionListener onLoadGame,
            ActionListener onSettings,
            ActionListener onHelp,
            ActionListener onExit) {

        setLayout(new GridBagLayout()); // Centers elements

        // 1. Title section
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("REVERSI", SwingConstants.CENTER);
        title.setFont(UIConstants.FONT_MAIN_MENU);
        title.setForeground(UIConstants.TEXT_COLOR);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(10));

        // 2. Button section
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));

        addButton(buttonPanel, "New game", onNewGame);
        buttonPanel.add(Box.createVerticalStrut(BUTTON_SPACING)); // Spacing

        addButton(buttonPanel, "Load game", onLoadGame);
        buttonPanel.add(Box.createVerticalStrut(BUTTON_SPACING));

        addButton(buttonPanel, "Settings", onSettings);
        buttonPanel.add(Box.createVerticalStrut(BUTTON_SPACING));

        addButton(buttonPanel, "Help", onHelp);
        buttonPanel.add(Box.createVerticalStrut(BUTTON_SPACING));

        addButton(buttonPanel, "Exit", onExit);

        // 3. Final assembly with constraints
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 50, 0); // Bottom padding for title
        add(titlePanel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        add(buttonPanel, gbc);
    }

    private void addButton(JPanel panel, String text, ActionListener action) {
        MarbleButton btn = new MarbleButton(text);
        btn.setPreferredSize(BUTTON_SIZE);
        btn.setMaximumSize(BUTTON_SIZE); // enforce size in BoxLayout
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.addActionListener(action);

        panel.add(btn);
    }
}
