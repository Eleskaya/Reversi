package model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * A simple computer opponent.
 * <p>
 *     <strong>Strategy:</strong> it evaluates all legal moves and chooses the one
 *     that results in either minimum/median/maximum number of flipped pieces immediately
 *     according to the difficulty chosen.
 * </p>
 */
public class SimpleCpu {

    private final Random random = new Random();

    // Helper class to store a move and its "strength" (flip count)
    private static class MoveOption implements Comparable<MoveOption> {
        final Point point;
        final int flipCount;

        MoveOption(Point p, int count) {
            this.point = p;
            this.flipCount = count;
        }

        // Allows to sort list automatically by flipCount
        @Override
        public int compareTo(MoveOption other) {
            return Integer.compare(this.flipCount, other.flipCount);
        }
    }

    /**
     * Calculates the best move for the Computer.
     * @return A Point containing (row, col), or null if no moves are possible.
     */
    public Point getBestMove(Board board, int playerColor) {
        // 1. Find all valid moves and calculate their flip counts
        List<MoveOption> options = new ArrayList<>();

        for (int r = 0; r < Board.ROWS; r++) {
            for (int c = 0; c < Board.COLS; c++) {
                if (GameRules.isValidMove(board, r, c, playerColor)) {
                    // Calculate how many pieces this move would flip
                    int score = GameRules.countFlips(board, r, c, playerColor);
                    options.add(new MoveOption(new Point(r, c), score));
                }
            }
        }

        // if no moves, pass
        if (options.isEmpty()) return null;

        // 2. Sort moves by strength (low -> high)
        Collections.sort(options);

        // 3. Determine target score based on difficulty
        int targetScore = calculateTargetScore(options);

        // 4. Filter candidates that match the target score
        // if there are multiple moves with the same score, pick randomly among them
        List<Point> bestCandidates = new ArrayList<>();
        for (MoveOption move : options) {
            if (move.flipCount == targetScore) {
                bestCandidates.add(move.point);
            }
        }

        // 5. pick a random move from the best candidates
        return bestCandidates.get(random.nextInt(bestCandidates.size()));
    }

    /**
     * Helper: selects the target flip count based on difficulty level
     */
    private int calculateTargetScore(List<MoveOption> options) {
        GameSettings.Difficulty difficulty = GameSettings.getInstance().difficulty;
        switch (difficulty) {
            case EASY: return options.get(0).flipCount;  // aim for the minimum possible flips
            case HARD: return options.get(options.size() - 1).flipCount; // aim for the maximum possible flips
            case MEDIUM:
            default: return options.get(options.size() / 2).flipCount; // aim for the median possible flips
        }
    }
}
