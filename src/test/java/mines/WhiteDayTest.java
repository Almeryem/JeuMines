package mines;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import javax.swing.JLabel;

class WhiteDayTest {

    @Test
    void testStartNewGameInitializesBoard() {
        JLabel status = new JLabel();
        Board board = new Board(status, false);
        
        assertNotNull(board, "Le plateau ne doit pas être nul");
        assertEquals("40", status.getText(), "Il doit rester 40 mines au départ");
    }

    @Test
    void testNoNullImages() {
        JLabel status = new JLabel();
        Board board = new Board(status, false);
        
        assertNotNull(board, "Board doit être initialisé");
        assertDoesNotThrow(board::startNewGame); 
    }
}