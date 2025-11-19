package mines;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import javax.swing.JLabel;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;

class BoardReflectionTest {
    private Board board;
    private JLabel statusbar;
    
    @BeforeEach
    void setUp() {
        statusbar = new JLabel();
        board = new Board(statusbar, false);
    }
    
    @Test
    void testPrivateUpdateNeighbors() throws Exception {
        // Use reflection to test private method
        Method updateNeighbors = Board.class.getDeclaredMethod("updateNeighbors", int.class);
        updateNeighbors.setAccessible(true);
        
        // Test with different positions
        assertDoesNotThrow(() -> {
            updateNeighbors.invoke(board, 0);    // Corner
            updateNeighbors.invoke(board, 128);  // Center
            updateNeighbors.invoke(board, 255);  // Last cell
        });
    }
    
    @Test
    void testPrivateIsValidNeighbor() throws Exception {
        Method isValidNeighbor = Board.class.getDeclaredMethod("isValidNeighbor", int.class, int.class, int.class);
        isValidNeighbor.setAccessible(true);
        
        // Test various neighbor configurations
        assertDoesNotThrow(() -> {
            // Valid neighbors
            isValidNeighbor.invoke(board, 1, 0, 1);
            isValidNeighbor.invoke(board, 15, 0, -1);
            
            // Invalid neighbors
            isValidNeighbor.invoke(board, -1, 0, -1);
            isValidNeighbor.invoke(board, 300, 15, 1);
        });
    }
    
    @Test
    void testPrivateRevealAdjacentCells() throws Exception {
        Method revealAdjacent = Board.class.getDeclaredMethod("revealAdjacentCells", int.class, int.class);
        revealAdjacent.setAccessible(true);
        
        assertDoesNotThrow(() -> {
            revealAdjacent.invoke(board, 5, 5);   // Center
            revealAdjacent.invoke(board, 0, 0);   // Corner
            revealAdjacent.invoke(board, 15, 15); // Opposite corner
        });
    }
    
    @Test
    void testPrivateImageIndexMethods() throws Exception {
        // Test getImageIndex
        Method getImageIndex = Board.class.getDeclaredMethod("getImageIndex", int.class);
        getImageIndex.setAccessible(true);
        
        // Test various cell values
        for (int i = 0; i <= 30; i++) {
            int result = (Integer) getImageIndex.invoke(board, i);
            assertTrue(result >= 0 && result < 13);
        }
    }
    
    @Test
    void testPrivateCountUncoveredCells() throws Exception {
        Method countUncovered = Board.class.getDeclaredMethod("countUncoveredCells");
        countUncovered.setAccessible(true);
        
        int result = (Integer) countUncovered.invoke(board);
        assertTrue(result >= 0 && result <= 256);
    }
    
    @Test
    void testPrivateDrawAllCells() throws Exception {
        Method drawAllCells = Board.class.getDeclaredMethod("drawAllCells", java.awt.Graphics.class);
        drawAllCells.setAccessible(true);
        
        // Create a mock Graphics object
        java.awt.image.BufferedImage bi = new java.awt.image.BufferedImage(100, 100, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics g = bi.getGraphics();
        
        assertDoesNotThrow(() -> {
            drawAllCells.invoke(board, g);
        });
        
        g.dispose();
    }
    
    @Test
    void testPrivateGetInGameImageIndex() throws Exception {
        Method getInGameImageIndex = Board.class.getDeclaredMethod("getInGameImageIndex", int.class);
        getInGameImageIndex.setAccessible(true);
        
        // Test various values that might occur during game
        for (int value = 0; value <= 30; value++) {
            int result = (Integer) getInGameImageIndex.invoke(board, value);
            assertTrue(result >= 0 && result <= 12);
        }
    }
    
    @Test
    void testPrivateGetGameOverImageIndex() throws Exception {
        Method getGameOverImageIndex = Board.class.getDeclaredMethod("getGameOverImageIndex", int.class);
        getGameOverImageIndex.setAccessible(true);
        
        // Test various values that might occur when game is over
        for (int value = 0; value <= 30; value++) {
            int result = (Integer) getGameOverImageIndex.invoke(board, value);
            assertTrue(result >= 0 && result <= 12);
        }
    }
    
    @Test
    void testPrivateUpdateStatus() throws Exception {
        Method updateStatus = Board.class.getDeclaredMethod("updateStatus", int.class);
        updateStatus.setAccessible(true);
        
        // Test different uncovered counts
        assertDoesNotThrow(() -> {
            updateStatus.invoke(board, 100); // Many cells covered
            updateStatus.invoke(board, 50);  // Half covered
            updateStatus.invoke(board, 0);   // All cells uncovered (win condition)
        });
    }
}