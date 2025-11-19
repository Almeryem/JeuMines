package mines;

import org.junit.jupiter.api.Test;
import javax.swing.JLabel;
import javax.swing.WindowConstants;

import static org.junit.jupiter.api.Assertions.*;

class MinesTest {

    @Test
    void testMinesCreation() {
       
        assertDoesNotThrow(() -> new Mines(false));
    }

    @Test
    void testMinesTitle() {
        // Test le titre de la fenêtre
        Mines mines = new Mines(false);
        assertEquals("Minesweeper", mines.getTitle());
    }

    @Test
    void testMinesNotResizable() {
       
        Mines mines = new Mines(false);
        assertFalse(mines.isResizable());
    }

    @Test
    void testMinesCloseOperation() {
        // Test l'opération de fermeture
        Mines mines = new Mines(false);
        assertEquals(WindowConstants.EXIT_ON_CLOSE, mines.getDefaultCloseOperation());
    }

    @Test
    void testMinesStatusbar() {
        // Test que le statusbar est initialisé avec "40" (mines)
        Mines mines = new Mines(false);
        JLabel statusbar = mines.getStatusbar();
        assertNotNull(statusbar, "Le statusbar doit être initialisé");
        assertEquals("40", statusbar.getText(), "Le statusbar doit afficher '40' (nombre de mines)");
    }

    @Test
    void testMinesVisibility() {
        // Test que la fenêtre est visible
        Mines mines = new Mines(false);
        assertTrue(mines.isVisible(), "La fenêtre doit être visible");
    }

    @Test
    void testMinesSize() {
       
        Mines mines = new Mines(false);
        assertEquals(250, mines.getWidth(), "Largeur doit être 250");
        assertEquals(290, mines.getHeight(), "Hauteur doit être 290");
    }
}