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

    // --- GENERAL UI ---
    public static final Color BG_COLOR           = new Color(40, 44, 52); // Dark grey
    public static final Color PANEL_COLOR        = new Color(33, 37, 43); // Darker grey
    public static final Color TEXT_COLOR         = Color.WHITE;
    public static final Color ACCENT_COLOR       = new Color(97, 175, 239); // Soft blue
    public static final Color SETTINGS_SEPARATOR = new Color(255,255,255,100);

    // --- SCOREBOARD ---
    public static final Color SCOREBOARD_BG     = new Color(60, 30, 15);
    public static final Color TEXT_GOLD         = new Color(255, 215,0);
    public static final Color SCOREBOARD_BORDER = new Color(200, 160, 50);
    public static final Color TEXT_VS           = new Color(200, 200, 200, 100);

    // --- BOARD THEMES ---
    // 1. Wood style
    public static final Color WOOD_DARK         = new Color(70,40,20);
    public static final Color WOOD_LIGHT        = new Color(110,65,35);
    public static final Color WOOD_BORDER       = new Color(255,255,255,50);
    public static final Color WOOD_INNER_SHADOW = new Color(0,0,0,100);
    public static final Color WOOD_TEXT         = new Color(220,180,50); // Gold-ish text for wood

    // 2. Metal style
    public static final Color METAL_DARK         = new Color(40,40,45);
    public static final Color METAL_LIGHT        = new Color(140,140,150);
    public static final Color METAL_BORDER       = new Color(100,200,255,50);// Cyan-ish glow
    public static final Color METAL_INNER_SHADOW = new Color(0,0,0,150);
    public static final Color METAL_TEXT         = new Color(220,220,230);  // Silver text

    // 3. Gameplay highlights
    public static final Color HIGHLIGHT_LAST_MOVE = new Color(255,0,0,40);
    public static final Color HIGHLIGHT_BORDER    = new Color(200,50,50,150);
    public static final Color GRID_LINE           = new Color(0,0,0,50);

    // 4. Decorations
    public static final Color STAR_POINTS       = new Color(0,0,0,90);

    // --- AWARDS / DIALOGS
    // Gold (winner)
    public static final Color GOLD_DARK         = new Color(180,140,50);
    public static final Color GOLD_LIGHT        = new Color(255,230,150);
    // Silver (tie/metal)
    public static final Color SILVER_DARK       = new Color(150,150,160);
    public static final Color SILVER_LIGHT      = new Color(220,220,230);
    // Plate bevel
    public static final Color PLATE_HIGHLIGHT   = new Color(255,255,255,100);
    public static final Color PLATE_SHADOW      = new Color(0,0,0,50);
    // Text
    public static final Color DIALOG_TEXT_DARK  = new Color(50,40,30);
    public static final Color DIALOG_TEXT_BODY  = new Color(60,60,60);

    // --- MARBLE BUTTON ---
    public static final Color IVORY_BASE        = new Color(235, 233, 220);
    public static final Color CLOUD_COLOR       = new Color(200, 198, 190);
    public static final Color DARKER_BORDER     = new Color(100, 100, 105);
    public static final Color MARBLE_DARK       = new Color(0,0,0,30);
    public static final Color MARBLE_LIGHT      = new Color(255,255,255,60);
    public static final Color MARBLE_TEXT       = new Color(30,30,30);
    public static final Color MARBLE_FOREGROUND = new Color(40,40,45);

    // --- TOGGLE BUTTONS ---
    public static final Color TOGGLE_TINT       = new Color(40, 100, 40, 100);
    public  static final Color TOGGLE_BORDER    = new Color(255, 215, 0);

    // --- FONTS ---
    public static final Font FONT_TITLE                  = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_NORMAL                 = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SCORE                  = new Font("Monospaced", Font.BOLD, 28);
    public static final Font FONT_MARBLE_BUTTON_MENU     = new Font("Times New Roman", Font.BOLD, 20);
    public static final Font FONT_MARBLE_BUTTON_SETTINGS = new Font("Times New Roman", Font.BOLD, 16);
    public static final Font COORDINATES_FONT            = new Font("SansSerif", Font.BOLD, 12);
    public static final Font FONT_MAIN_MENU              = new Font("Serif", Font.BOLD, 64);
    public static final Font FONT_DIALOG_TITLE           = new Font("Serif", Font.BOLD, 32);
    public static final Font FONT_DIALOG_BODY            = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_VS                     = new Font("Serif", Font.BOLD, 24);
    public static final Font FONT_PLAYER_NAME            = new Font("SansSerif", Font.BOLD, 16);

    // --- WINDOW DIMENSIONS ---
    public static final int WINDOW_WIDTH  = 900;
    public static final int WINDOW_HEIGHT = 700;
}
