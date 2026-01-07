package screens;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

import ui.MarbleButton;
import ui.ToggleMarbleButton;
import ui.BoardBackgroundPanel;
import ui.UIConstants;
import model.GameSettings;

public class SettingsPanel extends BoardBackgroundPanel {

    private CardLayout cardLayout;
    private JPanel mainContainer;
    private GridBagConstraints gbc;

    // Dimensions for layout consistency
    private static final Dimension DIM_BTN_SMALL         = new Dimension(90, 40);  // rows with 3 buttons
    private static final Dimension DIM_BTN_LARGE         = new Dimension(137, 40); // rows with 2 buttons
    private static final Dimension DIM_BTN_BACK_SETTINGS = new Dimension(220, 50); // back button
    // Local font for section headers
    private static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 18);

    public SettingsPanel(CardLayout layout, JPanel container) {
        this.cardLayout = layout;
        this.mainContainer = container;

        setLayout(new GridBagLayout());

        // Helper reference
        GameSettings settings = GameSettings.getInstance();

        // TITLE
        JLabel title = new JLabel("SETTINGS");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_COLOR);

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

        addOption(themePanel,
                "Green",
                GameSettings.Theme.GREEN_FELT,
                settings.currentTheme,
                DIM_BTN_SMALL,
                val -> settings.currentTheme = val);

        addOption(themePanel,
                "Red",
                GameSettings.Theme.RED_VELVET,
                settings.currentTheme,
                DIM_BTN_SMALL,
                val -> settings.currentTheme = val);

        addOption(themePanel,
                "Blue",
                GameSettings.Theme.BLUE_BAIZE,
                settings.currentTheme,
                DIM_BTN_SMALL,
                val -> settings.currentTheme = val);

        addFormRow(formPanel, "Theme: ", themePanel, 0);

        // PLAYER COLOR
        JPanel colorPanel = createButtonContainer();

        addOption(colorPanel,
                "Black",
                GameSettings.PlayerColor.BLACK,
                settings.player1Color,
                DIM_BTN_LARGE,
                val -> settings.player1Color = val);

        addOption(colorPanel,
                "White",
                GameSettings.PlayerColor.WHITE,
                settings.player1Color,
                DIM_BTN_LARGE,
                val -> settings.player1Color = val);

        addFormRow(formPanel, "Play as: ", colorPanel, 1);

        // BOARD STYLE
        JPanel stylePanel = createButtonContainer();

        addOption(stylePanel,
                "Classic",
                GameSettings.BoardStyle.CLASSIC_WOOD,
                settings.currentStyle,
                DIM_BTN_LARGE,
                val -> settings.currentStyle = val);

        addOption(stylePanel,
                "Modern",
                GameSettings.BoardStyle.MODERN_METAL,
                settings.currentStyle,
                DIM_BTN_LARGE,
                val -> settings.currentStyle = val);

        addFormRow(formPanel, "Board Style: ", stylePanel, 2);

        // --- SEPARATOR ---
        JSeparator sep = new JSeparator();
        sep.setForeground(UIConstants.SETTINGS_SEPARATOR);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        formPanel.add(sep, gbc);

        // --- SECTION 2: GAMEPLAY ---

        // Difficulty
        JPanel diffPanel = createButtonContainer();

        addOption(diffPanel,
                "Easy",
                GameSettings.Difficulty.EASY,
                settings.difficulty,
                DIM_BTN_SMALL,
                val -> settings.difficulty = val);

        addOption(diffPanel,
                "Medium",
                GameSettings.Difficulty.MEDIUM,
                settings.difficulty,
                DIM_BTN_SMALL,
                val -> settings.difficulty = val);

        addOption(diffPanel,
                "Hard",
                GameSettings.Difficulty.HARD,
                settings.difficulty,
                DIM_BTN_SMALL,
                val -> settings.difficulty = val);

        addFormRow(formPanel, "Difficulty: ", diffPanel, 4);

        // Game mode
        JPanel modePanel = createButtonContainer();

        addOption(modePanel,
                "CPU",
                GameSettings.GameType.PVE,
                settings.gameType,
                DIM_BTN_LARGE,
                val -> settings.gameType = val);

        addOption(modePanel,
                "Human",
                GameSettings.GameType.PVP,
                settings.gameType,
                DIM_BTN_LARGE,
                val -> settings.gameType = val);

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
        btnBack.setPreferredSize(DIM_BTN_BACK_SETTINGS);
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
     * @param onSelect Lambda to execute when clicked
     * @param <T> The type of setting (Enum)
     */
    private <T> void addOption(
            JPanel panel,
            String label,
            T value,
            T currentSetting,
            Dimension size,
            Consumer<T> onSelect) {

        ToggleMarbleButton btn = new ToggleMarbleButton(label);
        btn.setPreferredSize(size);

        // Set initial state
        if (currentSetting == value) {
            btn.setSelected(true);
        }

        btn.addActionListener(e -> {
            clearSelection(panel);
            btn.setSelected(true);
            onSelect.accept(value); // update the model
        });

        panel.add(btn);
    }
    private void addFormRow(
            JPanel panel,
            String labelText,
            Component buttons,
            int row) {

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
