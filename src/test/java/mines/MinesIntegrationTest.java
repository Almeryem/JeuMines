package mines;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import javax.swing.JLabel;

class MinesIntegrationTest {

    @Test
    void testMultipleBoardInstances() {
        // Test plusieurs instances de Board (pas encore fait)
        JLabel status1 = new JLabel();
        Board board1 = new Board(status1, false);
        
        JLabel status2 = new JLabel();
        Board board2 = new Board(status2, false);
        
        // Vérifier que les deux fonctionnent indépendamment
        assertEquals("40", status1.getText());
        assertEquals("40", status2.getText());
        assertTrue(board1.isInGame());
        assertTrue(board2.isInGame());
    }

    @Test
    void testGameStability() {
        // Test la stabilité sur des actions répétées
        JLabel status = new JLabel();
        Board board = new Board(status, false);
        
        // Faire la même action plusieurs fois
        for (int i = 0; i < 5; i++) {
            board.startNewGame();
            assertEquals("40", status.getText(), "Stable au tour " + i);
        }
    }
}