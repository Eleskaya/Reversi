package model;

import java.awt.Color;

/**
 * Manages the global configuration of the application.
 * <p>
 * <strong>Design pattern: Singleton</strong><br>
 * Used the Singleton pattern to ensure a single, consistent source of truth
 * for game settings (difficulty, colors, theme) across all UI components and logic.
 * This prevents the need to pass a Settings object through every constructor.
 * </p>
 */
public class GameSettings {

    // Singleton instance
    private static GameSettings instance;

    // --- ENUMS ---
    public enum Theme       { GREEN_FELT, RED_VELVET, BLUE_BAIZE }
    public enum BoardStyle  { CLASSIC_WOOD, MODERN_METAL }
    public enum PlayerColor { BLACK, WHITE }
    public enum Difficulty  { EASY, MEDIUM, HARD }
    public enum GameType    { PVP, PVE }

    // --- STATE VARIABLES WITH DEFAULTS ---
    public Theme       currentTheme = Theme.GREEN_FELT;
    public BoardStyle  currentStyle = BoardStyle.CLASSIC_WOOD;
    public PlayerColor player1Color = PlayerColor.BLACK;
    public Difficulty  difficulty   = Difficulty.MEDIUM;
    public GameType    gameType     = GameType.PVE;

    private GameSettings () {}

    /**
     * @return The global instance of GameSettings
     */
    public static GameSettings getInstance() {
        if (instance == null) {
            instance = new GameSettings();
        }
        return instance;
    }

    /**
     * Maps the current theme to specific colors.
     * <p>
     * <strong>Design choice:</strong> separating the Enum (data) from the colors (view)
     * maintains loose coupling.
     * </p>
     * @return An array where index 0 is the main color and index 1 is the shadow/darker color
     */
    public Color[] getThemeColors() {
        switch (currentTheme) {
            case RED_VELVET:
                return new Color[] {
                        new Color(100, 20, 20),
                        new Color(60,  10, 10)
                };

            case BLUE_BAIZE:
                return new Color[] {
                        new Color(20, 40, 100),
                        new Color(10, 20, 60)
                };

            default: // GREEN_FELT
                return new Color[] {
                        new Color(40, 160, 60),
                        new Color(20, 100, 40)
                };
        }
    }
}
