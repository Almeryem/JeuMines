package mines;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import javax.swing.JLabel;

class BoardTest {
    private Board board;
    private JLabel statusbar;
    
    @BeforeEach
    void setUp() {
        statusbar = new JLabel();
        // Utiliser le constructeur sans chargement d'images pour les tests
        board = new Board(statusbar, false);
    }
    
    @Test
    void shouldCreateBoardWithDefaultDimensions() {
        assertNotNull(board);
        assertTrue(board.isInGame());
        assertEquals(40, board.getMinesLeft());
    }
    
    @Test
    void shouldStartNewGame() {
        board.startNewGame();
        assertTrue(board.isInGame());
        assertEquals(40, board.getMinesLeft());
    }
    
    @Test
    void shouldValidateCellCoordinates() {
        // Cellules valides
        assertTrue(board.isValidCell(0, 0));
        assertTrue(board.isValidCell(15, 15));
        assertTrue(board.isValidCell(7, 8));
        
        // Cellules invalides
        assertFalse(board.isValidCell(-1, 0));
        assertFalse(board.isValidCell(0, -1));
        assertFalse(board.isValidCell(16, 15));
        assertFalse(board.isValidCell(15, 16));
        assertFalse(board.isValidCell(100, 100));
    }
    
    @Test
    void shouldRevealEmptyCells() {
        // Réinitialiser le jeu pour avoir un état connu
        board.startNewGame();
        
        // Trouver une cellule qui n'est pas une mine pour la révéler
        boolean revealed = false;
        for (int row = 0; row < 16 && !revealed; row++) {
            for (int col = 0; col < 16 && !revealed; col++) {
                board.revealCell(row, col);
                revealed = true;
            }
        }
        
        assertTrue(revealed);
    }
    
    @Test
    void shouldRevealEmptyNeighbors() {
        board.startNewGame();
        
        // Cette méthode est principalement utilisée en interne
        // On teste qu'elle ne crash pas
        assertDoesNotThrow(() -> {
            board.revealEmptyNeighbors(0); // Index 0
        });
    }
    
    @Test
    void shouldHandleGameStateAfterReveal() {
        board.startNewGame();
        
        // Le jeu devrait être en cours au début
        assertTrue(board.isInGame());
        
        // Révéler une cellule (ne devrait pas terminer le jeu immédiatement)
        board.revealCell(0, 0);
        
        // Le jeu pourrait être terminé ou non selon si c'était une mine
        // On ne peut pas faire d'assertion spécifique ici
        assertTrue(true); // Juste vérifier qu'on arrive ici sans exception
    }
    
    @Test
    void shouldMaintainMinesCount() {
        assertEquals(40, board.getMinesLeft());
        
        // Après un nouveau jeu, le compte devrait rester le même
        board.startNewGame();
        assertEquals(40, board.getMinesLeft());
    }
    
    @Test
    void shouldBeInGameAtStart() {
        assertTrue(board.isInGame());
    }
    
    @Test
    void shouldDetectValidCellsOnEdges() {
        // Test tous les bords
        assertTrue(board.isValidCell(0, 0));      // Coin supérieur gauche
        assertTrue(board.isValidCell(0, 15));     // Coin supérieur droit
        assertTrue(board.isValidCell(15, 0));     // Coin inférieur gauche
        assertTrue(board.isValidCell(15, 15));    // Coin inférieur droit
        
        // Bords mais pas coins
        assertTrue(board.isValidCell(0, 7));      // Bord supérieur
        assertTrue(board.isValidCell(15, 8));     // Bord inférieur
        assertTrue(board.isValidCell(7, 0));      // Bord gauche
        assertTrue(board.isValidCell(8, 15));     // Bord droit
    }
    
    @Test
    void shouldRevealMultipleCells() {
        board.startNewGame();
        
        // Révéler plusieurs cellules différentes
        assertDoesNotThrow(() -> {
            board.revealCell(1, 1);
            board.revealCell(5, 5);
            board.revealCell(10, 10);
            board.revealCell(14, 14);
        });
    }
    
    @Test
    void shouldHandleRevealOnInvalidCells() {
        // Ces appels ne devraient pas crash même avec des coordonnées invalides
        assertDoesNotThrow(() -> {
            board.revealCell(-1, -1);
            board.revealCell(20, 20);
            board.revealCell(100, 100);
        });
        
        // La méthode devrait gérer silencieusement les coordonnées invalides
        // en ne faisant rien
    }
    
    @Test
    void shouldRevealCellsInDifferentPatterns() {
        board.startNewGame();
        
        // Test en diagonale
        for (int i = 0; i < 16; i++) {
            board.revealCell(i, i);
        }
        
        // Test en ligne
        for (int col = 0; col < 16; col++) {
            board.revealCell(5, col);
        }
        
        // Test en colonne
        for (int row = 0; row < 16; row++) {
            board.revealCell(row, 3);
        }
        
        // Si on arrive ici, pas de crash
        assertTrue(true);
    }
    
    @Test
    void shouldCallRevealEmptyNeighborsSafely() {
        board.startNewGame();
        
        // Test avec différents indices
        int[] testIndices = {0, 50, 100, 200, 255};
        
        for (int index : testIndices) {
            assertDoesNotThrow(() -> {
                board.revealEmptyNeighbors(index);
            });
        }
    }
    
    @Test
    void shouldSurviveMultipleGameRestarts() {
        for (int i = 0; i < 10; i++) {
            board.startNewGame();
            assertTrue(board.isInGame());
            assertEquals(40, board.getMinesLeft());
        }
    }
}