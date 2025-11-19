package mines;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JLabel;
import java.awt.event.MouseEvent;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

class BoardMinesAdapterTest {
    
    private Board board;
    private JLabel statusbar;
    private Board.MinesAdapter adapter;
    
    @BeforeEach
    void setUp() {
        statusbar = new JLabel();
        board = new Board(statusbar, false);
        adapter = board.new MinesAdapter();
    }
    
    @Test
    void testAdapterCreation() {
        assertNotNull(adapter);
    }
    
    @Test
    void testMousePressed_GameNotRunning_StartsNewGame() throws Exception {
        setInGameState(false);
        
        MouseEvent event = createMouseEvent(100, 100, MouseEvent.BUTTON1);
        adapter.mousePressed(event);
        
        assertTrue(board.isInGame());
    }
    
    @Test
    void testMousePressed_LeftClickWithinBounds() {
        MouseEvent event = createMouseEvent(30, 30, MouseEvent.BUTTON1);
        assertDoesNotThrow(() -> adapter.mousePressed(event));
    }
    
    @Test
    void testMousePressed_RightClickWithinBounds() {
        MouseEvent event = createMouseEvent(45, 45, MouseEvent.BUTTON3);
        assertDoesNotThrow(() -> adapter.mousePressed(event));
    }
    
    @Test
    void testMousePressed_OutsideBounds_DoesNothing() {
        MouseEvent event = createMouseEvent(300, 300, MouseEvent.BUTTON1);
        
        int initialMinesLeft = board.getMinesLeft();
        boolean initialInGame = board.isInGame();
        
        adapter.mousePressed(event);
        
        assertEquals(initialMinesLeft, board.getMinesLeft());
        assertEquals(initialInGame, board.isInGame());
    }
    
    @Test
    void testHandleRightClick_PlaceAndRemoveMark() throws Exception {
        Method handleRightClick = Board.MinesAdapter.class.getDeclaredMethod("handleRightClick", int.class);
        handleRightClick.setAccessible(true);
        
        int testPos = findCoveredCell();
        int initialMinesLeft = board.getMinesLeft();
        
        // Premier click - place mark
        handleRightClick.invoke(adapter, testPos);
        
        // Deuxième click - remove mark
        handleRightClick.invoke(adapter, testPos);
        int afterSecondClick = board.getMinesLeft();
        
        // Doit revenir au point de départ
        assertEquals(initialMinesLeft, afterSecondClick);
    }
    
    @Test
    void testPlaceMark() throws Exception {
        Method placeMark = Board.MinesAdapter.class.getDeclaredMethod("placeMark", int.class);
        placeMark.setAccessible(true);
        
        int testPos = findCoveredCell();
        int initialMinesLeft = board.getMinesLeft();
        
        placeMark.invoke(adapter, testPos);
        
        assertTrue(board.getMinesLeft() < initialMinesLeft);
    }
    
    @Test
    void testRemoveMark() throws Exception {
        Method removeMark = Board.MinesAdapter.class.getDeclaredMethod("removeMark", int.class);
        removeMark.setAccessible(true);
        
        // D'abord placer un marqueur
        int testPos = findCoveredCell();
        Method placeMark = Board.MinesAdapter.class.getDeclaredMethod("placeMark", int.class);
        placeMark.setAccessible(true);
        placeMark.invoke(adapter, testPos);
        
        int afterPlaceMark = board.getMinesLeft();
        
        removeMark.invoke(adapter, testPos);
        
        assertTrue(board.getMinesLeft() > afterPlaceMark);
    }
    
    @Test
    void testHandleLeftClick_OnCoveredCell() throws Exception {
        Method handleLeftClick = Board.MinesAdapter.class.getDeclaredMethod("handleLeftClick", int.class);
        handleLeftClick.setAccessible(true);
        
        int testPos = findCoveredCell();
        assertDoesNotThrow(() -> handleLeftClick.invoke(adapter, testPos));
    }
    
    @Test
    void testHandleLeftClick_OnMineCell() throws Exception {
        Method handleLeftClick = Board.MinesAdapter.class.getDeclaredMethod("handleLeftClick", int.class);
        handleLeftClick.setAccessible(true);
        
        int minePos = findMineCell();
        
        boolean wasInGame = board.isInGame();
        handleLeftClick.invoke(adapter, minePos);
        
        if (wasInGame) {
            assertFalse(board.isInGame());
        }
    }
    
    @Test
    void testHandleRightClick_OnRevealedCell() throws Exception {
        Method handleRightClick = Board.MinesAdapter.class.getDeclaredMethod("handleRightClick", int.class);
        handleRightClick.setAccessible(true);
        
        int testPos = findCoveredCell();
        
        // Révéler d'abord la cellule
        Method handleLeftClick = Board.MinesAdapter.class.getDeclaredMethod("handleLeftClick", int.class);
        handleLeftClick.setAccessible(true);
        handleLeftClick.invoke(adapter, testPos);
        
        int minesBefore = board.getMinesLeft();
        handleRightClick.invoke(adapter, testPos);
        
        assertEquals(minesBefore, board.getMinesLeft());
    }
    
    // Helper methods
    private MouseEvent createMouseEvent(int x, int y, int button) {
        return new MouseEvent(board, MouseEvent.MOUSE_PRESSED, 
                            System.currentTimeMillis(), 0, x, y, 1, false, button);
    }
    
    private void setInGameState(boolean inGame) throws Exception {
        Field inGameField = Board.class.getDeclaredField("inGame");
        inGameField.setAccessible(true);
        inGameField.set(board, inGame);
    }
    
    private int findCoveredCell() throws Exception {
        Field fieldArray = Board.class.getDeclaredField("field");
        fieldArray.setAccessible(true);
        int[] field = (int[]) fieldArray.get(board);
        
        for (int i = 0; i < field.length; i++) {
            if (field[i] >= 10) {
                return i;
            }
        }
        return 0;
    }
    
    private int findMineCell() throws Exception {
        Field fieldArray = Board.class.getDeclaredField("field");
        fieldArray.setAccessible(true);
        int[] field = (int[]) fieldArray.get(board);
        
        for (int i = 0; i < field.length; i++) {
            if (field[i] == 19) {
                return i;
            }
        }
        return 0;
    }
}