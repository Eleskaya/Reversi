package model;

import java.util.Arrays;

/**
 * Represents the 8x8 Reversi game board.
 * <p>
 * <strong>High cohesion:</strong> this class is strictly responsible for maintaining
 * the grid state and ensuring data integrity.
 * </p>
 */
public class Board {

    // --- Constants ---
    public static final int ROWS = 8;
    public static final int COLS = 8;

    //Cell states
    public static final int EMPTY = 0;
    public static final int BLACK = 1;
    public static final int WHITE = 2;

    private final int[][] grid;

    public Board() {
        grid = new int[ROWS][COLS];
        initializeBoard();
    }

    private void initializeBoard() {
        // 1. Clear board
        for (int[] row : grid) Arrays.fill(row, EMPTY);

        // 2. Standard Reversi setup (center 4 squares)
        int midRow = ROWS / 2;
        int midCol = COLS / 2;

        grid[midRow - 1][midCol - 1] = WHITE; // 3,3
        grid[midRow - 1][midCol]     = BLACK; // 3,4
        grid[midRow][midCol - 1]     = BLACK; // 4,3
        grid[midRow][midCol]         = WHITE; // 4,4
    }

    /**
     * Counts the number of pieces for a specific player.
     * <p>
     * The stream result is cast to {@code int} because the board size (64) is guaranteed
     * to fit in an integer.
     * </p>
     */
    public int getPieceCount(int playerID) {
        return (int) Arrays.stream(grid)
                .flatMapToInt(Arrays::stream)
                .filter(cell -> cell == playerID)
                .count();
    }

    /**
     * Retrieves the piece at the specified coordinates.
     * @param r Row index
     * @param c Column index
     * @return The player id (0, 1 or 2), or -1 if the coordinates are invalid.
     */
    public int getPiece(int r, int c) {
        if (!isValidCell(r, c)) {
            return -1;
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
     * Checks if a coordinate is within board boundaries.
     * @return {@code true} if the row and column are inside the board
     */
    public boolean isValidCell(int r, int c) {
        return r >= 0 && r < ROWS && c >= 0 && c < COLS;
    }

    /**
     * Resets the board to the initial state for a new game.
     */
    public void reset() {
        initializeBoard();
    }
}
