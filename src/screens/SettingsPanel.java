package screens;

import javax.swing.*;
import java.awt.*;

import ui.*;
import model.GameSettings;

public class SettingsPanel extends BoardBackgroundPanel{
    private CardLayout cardLayout;
    private JPanel mainContainer;

    // GridBag contraints helper
    private GridBagConstraints gbc;

    public SettingsPanel(CardLayout layout, JPanel container) {
        this.cardLayout = layout;
        this.mainContainer = container;

        setLayout(new GridBagLayout());

        // TITLE
        JLabel title = new JLabel("SETTINGS");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(Color.WHITE);

        // FORM PANEL
        // Inner panel that will hold the aligned grid of settings
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);

        // Initialize constraints
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // --- SECTION 1: VISUALS ---

        // BOARD COLOR (Theme)
        JPanel themePanel = createButtonContainer();
        addThemeToggle("Green", GameSettings.Theme.GREEN_FELT, themePanel);
        addThemeToggle("Red", GameSettings.Theme.RED_VELVET, themePanel);
        addThemeToggle("Blue", GameSettings.Theme.BLUE_BAIZE, themePanel);
        addFormRow(formPanel, "Theme: ", themePanel, 0);

        // PLAYER COLOR
        JPanel colorPanel = createButtonContainer();
        addPlayerToggle("Black", GameSettings.PlayerColor.BLACK, colorPanel);
        addPlayerToggle("White", GameSettings.PlayerColor.WHITE, colorPanel);
        addFormRow(formPanel, "Play as: ", colorPanel, 1);

        // BOARD STYLE
        JPanel stylePanel = createButtonContainer();
        addStyleToggle("Classic", GameSettings.BoardStyle.CLASSIC_WOOD, stylePanel);
        addStyleToggle("Modern", GameSettings.BoardStyle.MODERN_METAL, stylePanel);
        addFormRow(formPanel, "Board Style: ", stylePanel, 2);

        // --- SEPARATOR ---
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(255,255,255,100));
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        formPanel.add(sep, gbc);

        // --- SECTION 2: GAMEPLAY ---

        // Difficulty
        JPanel diffPanel = createButtonContainer();
        addDifficultyToggle("Easy", GameSettings.Difficulty.EASY, diffPanel);
        addDifficultyToggle("Medium", GameSettings.Difficulty.MEDIUM, diffPanel);
        addDifficultyToggle("Hard", GameSettings.Difficulty.HARD, diffPanel);
        addFormRow(formPanel, "Difficulty: ", diffPanel, 4);

        // Game mode
        JPanel modePanel = createButtonContainer();
        addModeToggle("CPU", GameSettings.GameType.PVE, modePanel);
        addModeToggle("Human", GameSettings.GameType.PVP, modePanel);
        addFormRow(formPanel, "Opponent: ", modePanel, 5);

        // --- ASSEMBLE MAIN PANEL ---
        GridBagConstraints mainGbc = new GridBagConstraints();
        mainGbc.gridx = 0;
        mainGbc.gridy = 0;
        mainGbc.insets = new Insets(20, 0, 30, 0);
        add(title, mainGbc);

        mainGbc.gridy = 1;
        add(formPanel, mainGbc);

        // --- BACK BUTTON ---
        MarbleButton btnBack = new MarbleButton("Save & Back");
        btnBack.setPreferredSize(new Dimension(220, 50));
        btnBack.addActionListener(e -> {
            cardLayout.show(mainContainer, "Menu");
            mainContainer.repaint();
        });

        mainGbc.gridy = 2;
        mainGbc.insets = new Insets(40, 0,0,0);
        add(btnBack, mainGbc);
    }

    // --- HELPER METHODS ---
    private void addFormRow(JPanel panel, String labelText, Component buttons, int row) {
        JLabel l = new JLabel(labelText);
        l.setForeground(Color.WHITE);
        l.setFont(new Font("Serif", Font.BOLD, 18));
        l.setHorizontalAlignment(SwingConstants.RIGHT);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(l, gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(buttons, gbc);
    }

    private JPanel createButtonContainer() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        p.setOpaque(false);
        return p;
    }

    // --- TOGGLE HELPERS ---

    private void addThemeToggle(String name, GameSettings.Theme theme, JPanel panel) {
        ToggleMarbleButton btn = new ToggleMarbleButton(name);;
        btn.setPreferredSize(new Dimension(90, 40));
        if (GameSettings.getInstance().currentTheme == theme) btn.setSelected(true);
        btn.addActionListener(e -> {
            clearSelection(panel);
            btn.setSelected(true);
            GameSettings.getInstance().currentTheme = theme;
        });
        panel.add(btn);
    }

    private void addPlayerToggle(String name, GameSettings.PlayerColor color, JPanel panel) {
        ToggleMarbleButton btn = new ToggleMarbleButton(name);
        btn.setPreferredSize(new Dimension(137,40));
        if (GameSettings.getInstance().player1Color == color) btn.setSelected(true);
        btn.addActionListener(e -> {
            clearSelection(panel);
            btn.setSelected(true);
            GameSettings.getInstance().player1Color = color;
        });
        panel.add(btn);
    }

    private void addStyleToggle(String name, GameSettings.BoardStyle style, JPanel panel) {
        ToggleMarbleButton btn = new ToggleMarbleButton(name);
        btn.setPreferredSize(new Dimension(137, 40));
        if (GameSettings.getInstance().currentStyle == style) btn.setSelected(true);
        btn.addActionListener(e -> {
            clearSelection(panel);
            btn.setSelected(true);
            GameSettings.getInstance().currentStyle = style;
        });
        panel.add(btn);
    }

    private void addDifficultyToggle(String name, GameSettings.Difficulty diff, JPanel panel) {
        ToggleMarbleButton btn = new ToggleMarbleButton(name);
        btn.setPreferredSize(new Dimension(90, 40));
        if (GameSettings.getInstance().difficulty == diff) btn.setSelected(true);
        btn.addActionListener(e -> {
            clearSelection(panel);
            btn.setSelected(true);
            GameSettings.getInstance().difficulty = diff;
        });
        panel.add(btn);
    }

    private void addModeToggle(String name, GameSettings.GameType type, JPanel panel) {
        ToggleMarbleButton btn = new ToggleMarbleButton(name);
        btn.setPreferredSize(new Dimension(137, 40));
        if (GameSettings.getInstance().gameType == type) btn.setSelected(true);
        btn.addActionListener(e -> {
            clearSelection(panel);
            btn.setSelected(true);
            GameSettings.getInstance().gameType = type;
        });
        panel.add(btn);
    }

    private void clearSelection(JPanel panel) {
        for (Component c : panel.getComponents()) {
            if (c instanceof ToggleMarbleButton) {
                ((ToggleMarbleButton) c).setSelected(false);
            }
        }
    }
}
