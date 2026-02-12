package screens;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;
import java.util.function.Supplier;

import ui.MarbleButton;
import ui.ToggleMarbleButton;
import ui.BoardBackgroundPanel;
import ui.UIConstants;
import model.GameSettings;

public class SettingsPanel extends BoardBackgroundPanel {

    // --- CONSTANTS ---
    private static final Dimension DIM_BTN_SMALL = new Dimension(90, 40);  // rows with 3 buttons
    private static final Dimension DIM_BTN_LARGE = new Dimension(137, 40); // rows with 2 buttons
    private static final Dimension DIM_BTN_BACK  = new Dimension(220, 50); // back button

    private static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 18);

    // --- FIELDS ---
    private CardLayout cardLayout;
    private JPanel mainContainer;
    private GridBagConstraints gbc; // Reused for form rows

    private final Supplier<Boolean> gameActiveCheck;

    public SettingsPanel(CardLayout layout, JPanel container, Supplier<Boolean> gameActiveCheck) {
        this.cardLayout = layout;
        this.mainContainer = container;
        this.gameActiveCheck = gameActiveCheck;

        setLayout(new GridBagLayout());
        GameSettings settings = GameSettings.getInstance();

        // 1. TITLE
        JLabel title = new JLabel("SETTINGS");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_COLOR);

        // 2. FORM PANEL SETUP
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);

        gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // ==========================================
        // SECTION 1: VISUALS (always allowed)
        // ==========================================

        // -- Board color (theme) --
        JPanel themePanel = createButtonContainer();

        addOption(themePanel, "Green", GameSettings.Theme.GREEN_FELT, settings.currentTheme, DIM_BTN_SMALL, false,
                val -> settings.currentTheme = val);
        addOption(themePanel, "Red", GameSettings.Theme.RED_VELVET, settings.currentTheme, DIM_BTN_SMALL, false,
                val -> settings.currentTheme = val);
        addOption(themePanel, "Blue", GameSettings.Theme.BLUE_BAIZE, settings.currentTheme, DIM_BTN_SMALL, false,
                val -> settings.currentTheme = val);

        addFormRow(formPanel, "Theme: ", themePanel, 0);

        // -- Board style --
        JPanel stylePanel = createButtonContainer();

        addOption(stylePanel, "Classic", GameSettings.BoardStyle.CLASSIC_WOOD, settings.currentStyle, DIM_BTN_LARGE, false,
                val -> settings.currentStyle = val);
        addOption(stylePanel, "Modern", GameSettings.BoardStyle.MODERN_METAL, settings.currentStyle, DIM_BTN_LARGE, false,
                val -> settings.currentStyle = val);

        addFormRow(formPanel, "Board Style: ", stylePanel, 1);

        // ==========================================
        // SEPARATOR
        // ==========================================
        JSeparator sep = new JSeparator();
        sep.setForeground(UIConstants.SETTINGS_SEPARATOR);

        GridBagConstraints sepGbc = new GridBagConstraints();
        sepGbc.gridx = 0;
        sepGbc.gridy = 2;
        sepGbc.gridwidth = 2;
        sepGbc.fill = GridBagConstraints.HORIZONTAL;
        sepGbc.insets = new Insets(10, 10, 10, 10);
        formPanel.add(sep, sepGbc);

        // ==========================================
        // SECTION 2: GAMEPLAY (blocked if game active)
        // ==========================================

        // -- Player color --
        JPanel colorPanel = createButtonContainer();

        addOption(colorPanel, "Black", GameSettings.PlayerColor.BLACK, settings.player1Color, DIM_BTN_LARGE, true,
                val -> settings.player1Color = val);
        addOption(colorPanel, "White", GameSettings.PlayerColor.WHITE, settings.player1Color, DIM_BTN_LARGE, true,
                val -> settings.player1Color = val);

        addFormRow(formPanel, "Play as: ", colorPanel, 3);

        // -- Difficulty --
        JPanel diffPanel = createButtonContainer();

        addOption(diffPanel, "Easy", GameSettings.Difficulty.EASY, settings.difficulty, DIM_BTN_SMALL, true,
                val -> settings.difficulty = val);
        addOption(diffPanel, "Medium", GameSettings.Difficulty.MEDIUM, settings.difficulty, DIM_BTN_SMALL, true,
                val -> settings.difficulty = val);
        addOption(diffPanel, "Hard", GameSettings.Difficulty.HARD, settings.difficulty, DIM_BTN_SMALL, true,
                val -> settings.difficulty = val);

        addFormRow(formPanel, "Difficulty: ", diffPanel, 4);

        // -- Game mode --
        JPanel modePanel = createButtonContainer();

        addOption(modePanel, "CPU", GameSettings.GameType.PVE, settings.gameType, DIM_BTN_LARGE, true,
                val -> settings.gameType = val);
        addOption(modePanel, "Human", GameSettings.GameType.PVP, settings.gameType, DIM_BTN_LARGE, true,
                val -> settings.gameType = val);

        addFormRow(formPanel, "Opponent: ", modePanel, 5);

        // 3. FINAL ASSEMBLY
        GridBagConstraints mainGbc = new GridBagConstraints();
        mainGbc.gridx = 0;
        mainGbc.gridy = 0;
        mainGbc.insets = new Insets(20, 0, 30, 0);
        add(title, mainGbc);

        mainGbc.gridy = 1;
        add(formPanel, mainGbc);

        // 4. BACK BUTTON
        MarbleButton btnBack = new MarbleButton("Save & Back");
        btnBack.setPreferredSize(DIM_BTN_BACK);
        btnBack.addActionListener(e -> {
            cardLayout.show(mainContainer, "Menu");
            mainContainer.repaint();
        });

        mainGbc.gridy = 2;
        mainGbc.insets = new Insets(40, 0,0,0);
        add(btnBack, mainGbc);
    }

    // --- HELPER METHODS ---

    /**
     * Generic method to add a toggle button for any setting type.
     * @param panel The container panel
     * @param label Text for the button
     * @param value The value this button represents (e.g. Theme.RED)
     * @param currentSetting The currently active setting (to check if selected)
     * @param size Preferred size of the button
     * @param isCritical If TRUE, this setting cannot be changed while a game is active
     * @param onSelect Lambda to execute when clicked
     */
    private <T> void addOption(
            JPanel panel,
            String label,
            T value,
            T currentSetting,
            Dimension size,
            boolean isCritical,
            Consumer<T> onSelect) {

        ToggleMarbleButton btn = new ToggleMarbleButton(label);
        btn.setPreferredSize(size);

        // Set initial state
        if (currentSetting == value) {
            btn.setSelected(true);
        }

        btn.addActionListener(e -> {

            // 1. CHECK RESTRICTION
            if (isCritical && gameActiveCheck.get()) {
                // Show warning
                JOptionPane.showMessageDialog(this,
                        "You cannot change gameplay settings while a game is in progress.\n"+
                        "Please finish the current game or start a new game to apply changes.",
                        "Game in progress", JOptionPane.WARNING_MESSAGE);
                return; // stop execution
            }

            // 2. NORMAL EXECUTION
            clearSelection(panel);
            btn.setSelected(true);
            onSelect.accept(value); // update the model
        });

        panel.add(btn);
    }
    private void addFormRow(JPanel panel, String labelText, Component buttons, int row) {
        JLabel l = new JLabel(labelText);
        l.setForeground(UIConstants.TEXT_COLOR);
        l.setFont(FONT_LABEL);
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

    private void clearSelection(JPanel panel) {
        for (Component c : panel.getComponents()) {
            if (c instanceof ToggleMarbleButton) {
                ((ToggleMarbleButton) c).setSelected(false);
            }
        }
    }
}
