package test;
import model.Board;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BoardTest {
    @Test
    void testInitialization() {
        Board board = new Board();

        // Center pieces check
        assertEquals(2, board.getPiece(3, 3), "Center (3,3) should be white (2)");
        assertEquals(1, board.getPiece(3, 4), "Center (3,4) should be black (1)");
        assertEquals(1, board.getPiece(4, 3), "Center (4,3) should be black (1)");
        assertEquals(2, board.getPiece(4, 4), "Center (4,4) should be white (2)");

        // Corner check
        assertEquals(0, board.getPiece(0, 0), "Corner should be empty");
    }

    @Test
    void testPieceCounting(){
        Board board = new Board();

        assertEquals(2, board.getPieceCount(1), "Should start with 2 black pieces");
        assertEquals(2, board.getPieceCount(2), "Should start with 2 white pieces");
    }

    @Test
    void testStateUpdate() {
        Board board = new Board();
        // Modify the state
        board.setPiece(2, 2, 1); // Set (2,2) to black

        // Verify the change
        assertEquals(1, board.getPiece(2, 2), "cell (2,2) should be black after update");
    }

    @Test
    void testBoundaryChecks() {
        Board board = new Board();

        // Expect invalid coordinates to return a distinct value (e.g., -1)
        // or ensure validation logic works
        assertFalse(board.isValidCell(-1, 0), "Negative row should be invalid");
        assertFalse(board.isValidCell(0, 8), "Column 8 should be invalid");
        assertTrue(board.isValidCell(0, 0), "0,0 should be valid");
    }
}
