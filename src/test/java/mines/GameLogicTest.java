package mines;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import javax.swing.JLabel;

import static org.junit.jupiter.api.Assertions.*;

class GameLogicTest {

    private Board board;
    private JLabel status;

    @BeforeEach
    void setUp() {
        status = new JLabel();
        board = new Board(status, false);
    }

    @Test
    void testBoardStartsInGame() {
        assertEquals("40", status.getText(), "Doit afficher 40 mines au départ");
        assertTrue(board.isInGame(), "Le jeu doit être en cours au départ");
    }

    @Test
    void testRevealEmptyNeighborsDoesNotCrash() {
        assertDoesNotThrow(() -> board.revealEmptyNeighbors(0),
            "revealEmptyNeighbors ne doit pas planter");
    }

    @Test
    void testStartNewGameResetsMinesLeft() {
        board.startNewGame();
        assertEquals("40", status.getText(), 
            "Après redémarrage, il doit rester 40 mines");
        assertEquals(40, board.getMinesLeft(), 
            "Le compteur interne doit aussi être à 40");
    }
    
    @Test
    void testCellValidation() {
        assertTrue(board.isValidCell(5, 5), "Cellule valide doit retourner true");
        assertFalse(board.isValidCell(-1, 5), "Cellule invalide doit retourner false");
        assertFalse(board.isValidCell(20, 5), "Cellule hors limites doit retourner false");
    }
    
    @Test
    void testGameConstants() {
        assertEquals(40, board.getMinesLeft(), "40 mines au départ");
    }
    
}