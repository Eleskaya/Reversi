package model;

import java.util.Arrays;

/**
 * Represents the 8x8 Reversi game board.
 * <p>
 *     <strong>High cohesion:</strong> this class is strictly responsible for maintaining
 *     the grid state and ensuring data integrity.
 * </p>
 */
public class Board {
    public static final int ROWS = 8;
    public static final int COLS = 8;

    // 0 = empty, 1 = black, 2 = white
    private final int[][] grid;

    public Board() {
        grid = new int[ROWS][COLS];
        initializeBoard();
    }

    private void initializeBoard() {
        // Clear board
        for (int[] row : grid) Arrays.fill(row, 0);

        // Standard Reversi setup
        grid[3][3] = 2; // white
        grid[3][4] = 1; // black
        grid[4][3] = 1; // black
        grid[4][4] = 2; // white
    }

    /**
     * Counts the number of pieces for a specific player.
     * <p>
     *     The stream result is cast to {@code int} because the board size (64) is guaranteed
     *     to fit in an integer.
     * </p>
     */
    public int getPieceCount(int playerID) {
        return (int) Arrays.stream(grid)
                .flatMapToInt(Arrays::stream)
                .filter(cell -> cell == playerID)
                .count();
    }

    public int getPiece(int r, int c) {
        if (!isValidCell(r, c)) {
            return -1; // Return error code for invalid access
        }
        return grid[r][c];
    }

    /**
     * Updates the state of a specific cell.
     * @param r Row index
     * @param c Column index
     * @param playerID The player identifier (0=empty, 1=black, 2=white)
     */
    public void setPiece(int r, int c, int playerID) {
        grid[r][c] = playerID;
    }

    /**
     * Checks if a coordinate is within board boundaries
     */
    public boolean isValidCell(int r, int c) {
        return r >= 0 && r < ROWS && c >= 0 && c < COLS;
    }

    /**
     * Resets the board to the initial state for a new game.
     */
    public void reset() {
        // re-run initialization logic
        initializeBoard();
    }
}
