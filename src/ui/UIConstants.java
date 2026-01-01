package ui;

import java.awt.Color;
import java.awt.Font;

/**
 * Centralized design system for the application.
 * <p>
 *     <strong>Design choice:</strong>
 *     Defining colors, fonts, and dimensions in a single static class allows for
 *     consistent theming and easy modifications without hunting through code.
 * </p>
 */
public class UIConstants {

    // --- Window dimensions ---
    public static final int WINDOW_WIDTH = 900;
    public static final int WINDOW_HEIGHT = 700;

    // --- Color palette ---
    public static final Color BG_COLOR = new Color(40, 44, 52); // Dark grey
    public static final Color PANEL_COLOR = new Color(33, 37, 43); // Darker grey
    public static final Color TEXT_COLOR = new Color(171, 178, 191); // Soft white
    public static final Color ACCENT_COLOR = new Color(97, 175, 239); // Soft blue

    // --- ScoreBoard color palette ---
    public static final Color SCOREBOARD_BG = new Color(60, 30, 15);

    // --- Text color palette ---
    public static final Color TEXT_GOLD = new Color(255, 215,0);

    // --- Fonts ---
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SCORE = new Font("Monospaced", Font.BOLD, 28);
}
