package model;

/**
 * Static utility class responsible for enforcing Reversi rules.
 * <p>
 * <strong>Design choice (pure functions):</strong>
 * The methods here are static and stateless. They take the board state as input
 * and return a result without modifying the board.
 * This makes testing easier and reduces side effects.
 * </p>
 */
public class GameRules {

    // Direction vectors: {row_delta, col_delta}
    //  .   .   .   .   .   .   .   .
    //  .   .  N/W  N  N/E  .   .   .
    //  .   .   W  [x]  E   .   .   .
    //  .   .  S/W  S  S/E  .   .   .
    //  .   .   .   .   .   .   .   .

    // [x] is the central piece
    // its neighbors are the cells reachable by making ONE step from [x] following
    // any of the 8 directions (named as cardinal points of a compass for clarity)
    // e.g. the NORTH-WEST (N/W) neighbor is the one reachable by moving:
    // one row upwards (-1)
    // one column backwards (-1)

    private static final int[][] DIRECTIONS = {
            // Directions are listed below starting from NW and proceeding clockwise
            {-1, -1},   // N/W
            {-1, 0},    // N
            {-1, 1},    // N/E
            {0, 1},     // E
            {1, 1},     // S/E
            {1, 0},     // S
            {1, -1},    // S/W
            {0, -1}     // W
    };

    /**
     * Determines if a move is valid for the given player.
     * <p>
     * A move is valid if:
     * 1. The cell is empty.
     * 2. It "sandwiches" opponent pieces in at least one direction.
     * </p>
     */
    public static boolean isValidMove(Board board, int r, int c, int player) {
        // 1. Check basic constraints: must be a valid cell and EMPTY
        if (!board.isValidCell(r, c) || board.getPiece(r, c) != Board.EMPTY) {
            return false;
        }

        // 2. Determine opponent
        int opponent = getOpponent(player);

        // 3. Check all 8 directions
        for (int[] dir : DIRECTIONS) {
            if (checkDirection(board, r, c, dir[0], dir[1], player, opponent)) {
                return true; // As soon as one direction is valid, the move is valid
            }
        }
        return false;
    }

    /**
     * Helper: scans a specific direction for a "sandwich"
     * Logic: must find at least one opponent piece, followed by self piece.
     */
    private static boolean checkDirection(
            Board board,
            int r,
            int c,
            int dRow,
            int dCol,
            int player,
            int opponent) {

        int rCurr = r + dRow;
        int cCurr = c + dCol;
        boolean foundOpponent = false;

        while (board.isValidCell(rCurr, cCurr)) {
            int piece = board.getPiece(rCurr, cCurr);

            if (piece == opponent) {
                foundOpponent = true;
            } else if (piece == player) {
                // Found own piece. Valid ONLY if at least one opponent was found before own piece.
                return foundOpponent;
            } else {
                // Empty cell (Board.EMPTY). Break sequence.
                return false;
            }

            // Move further in direction
            rCurr += dRow;
            cCurr += dCol;
        }

        return false; // Hit wall
    }

    /**
     * Executes the move: places the piece and flips captured opponent pieces.
     * <p>
     * <strong>Reusability:</strong> reused direction vectors to find and flip the pieces.
     * </p>
     */
    public static void processMove(Board board, int r, int c, int player) {
        // 1. Place the piece
        board.setPiece(r, c, player);

        // 2. Capture pieces
        int opponent = getOpponent(player);

        // Check all 8 directions again to find pieces to flip
        for (int[] dir : DIRECTIONS) {
            if (checkDirection(board, r, c, dir[0], dir[1], player, opponent)) {
                // If this direction is valid, capture the opponent pieces!
                flipDirection(board, r, c, dir[0], dir[1], player);
            }
        }
    }

    /**
     * Helper: walks down a direction and flips pieces until it hits the player's own piece.
     * This is safe because checkDirection returned true.
     */
    private static void flipDirection(
            Board board,
            int r,
            int c,
            int dRow,
            int dCol,
            int player) {

        int rCurr = r + dRow;
        int cCurr = c + dCol;

        while (board.getPiece(rCurr, cCurr) != player) {
            board.setPiece(rCurr, cCurr, player); // Flip piece

            // Advance
            rCurr += dRow;
            cCurr += dCol;
        }
    }

    /**
     * Checks if the specified player has at least one legal move on the board.
     * This is crucial for detecting Game Over or "Pass" situations.
     */
    public static boolean hasValidMoves(Board board, int player) {
        for (int r = 0; r < Board.ROWS; r++) {
            for (int c = 0; c < Board.COLS; c++) {
                if (isValidMove(board, r, c, player)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Counts how many opponent pieces would be flipped by a move at (r, c).
     * Returns 0 if the move is invalid
     */
    public static int countFlips(Board board, int r, int c, int player) {
        // 1. Basic validation
        if (!board.isValidCell(r, c) || board.getPiece(r, c) != Board.EMPTY) {
            return 0;
        }

        int totalFlips = 0;
        int opponent = getOpponent(player);

        // 2. Check all directions
        for (int[] dir : DIRECTIONS) {
            // Reuse the logic, but need to count manually here since
            // checkDirection just returns boolean.
            int flippable = countDirection(board, r, c, dir[0], dir[1], player, opponent);
            totalFlips += flippable;
        }
        return totalFlips;
    }

    private static int countDirection(
            Board board,
            int r,
            int c,
            int dRow,
            int dCol,
            int player,
            int opponent) {

        int rCurr = r + dRow;
        int cCurr = c + dCol;
        int count = 0;

        while (board.isValidCell(rCurr, cCurr)) {
            int piece = board.getPiece(rCurr, cCurr);

            if (piece == opponent) {
                count++;
            } else if (piece == player) {
                return count; // Valid sandwich found, return the count
            } else {
                return 0; // Empty cell, invalid sandwich
            }

            // Advance
            rCurr += dRow;
            cCurr += dCol;
        }
        return 0; // Hit wall
    }

    /**
     * Helper to determine the opponent's ID
     */
    private static int getOpponent(int player) {
        return (player == Board.BLACK) ? Board.WHITE : Board.BLACK;
    }
}
