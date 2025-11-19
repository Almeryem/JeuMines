package mines;

import org.junit.jupiter.api.Test;
import javax.swing.JLabel;

import static org.junit.jupiter.api.Assertions.*;

class GameSequenceTest {

    @Test
    void testCompleteGameCycle() {
        // Test une séquence complète différente
        JLabel status = new JLabel();
        Board board = new Board(status, false);
        
        // Séquence : Création → Action → Reset → Action
        assertEquals("40", status.getText(), "Étape 1: Initialisation");
        
        board.revealEmptyNeighbors(75); // Étape 2: Action différente
        assertTrue(board.isInGame(), "Étape 3: Jeu toujours actif");
        
        board.startNewGame(); // Étape 4: Reset
        assertEquals("40", status.getText(), "Étape 5: Retour à l'initial");
        
        board.revealEmptyNeighbors(200); // Étape 6: Nouvelle action
    }

    @Test
    void testExtremePositions() {
        // Test des positions extrêmes non testées
        JLabel status = new JLabel();
        Board board = new Board(status, false);
        
        // Test positions qu'on n'a pas encore utilisées
        assertDoesNotThrow(() -> board.revealEmptyNeighbors(2));
        assertDoesNotThrow(() -> board.revealEmptyNeighbors(253));
        assertDoesNotThrow(() -> board.revealEmptyNeighbors(16));
        assertDoesNotThrow(() -> board.revealEmptyNeighbors(239));
    }
}