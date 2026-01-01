package model;

import java.awt.Point;

/**
 * A simple computer opponent using a "Greedy" strategy.
 * <p>
 *     <strong>Strategy:</strong> it evaluates all legal moves and chooses the one
 *     that results in the highest number of flipped pieces immediately.
 * </p>
 */
public class SimpleCpu {

    /**
     * Calculates the best move for the Computer.
     * @return A Point containing (row, col), or null if no moves are possible.
     */
    public Point getBestMove(Board board, int cpuPlayerID) {
        int bestScore = -1;
        Point bestMove = null;

        // Iterate through every cell
        for (int r = 0; r < Board.ROWS; r++) {
            for (int c = 0; c < Board.COLS; c++) {

                // Check how many pieces this move would flip
                int score = GameRules.countFlips(board, r, c, cpuPlayerID);

                if (score > bestScore) {
                    bestScore = score;
                    bestMove = new Point(r, c);
                }
            }
        }
        return bestMove;
    }
}
