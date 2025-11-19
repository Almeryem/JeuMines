package mines;

import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.security.SecureRandom;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.image.BufferedImage;

public class Board extends JPanel {
    private static final long serialVersionUID = 6195235521361212179L;
    private static final int NUM_IMAGES = 13;
    private static final int CELL_SIZE = 15;
    private static final int COVER_FOR_CELL = 10;
    private static final int MARK_FOR_CELL = 10;
    private static final int EMPTY_CELL = 0;
    private static final int MINE_CELL = 9;
    private static final int COVERED_MINE_CELL = MINE_CELL + COVER_FOR_CELL;
    private static final int MARKED_MINE_CELL = MINE_CELL + MARK_FOR_CELL * 2;
    private static final int DRAW_MINE = 9;
    private static final int DRAW_COVER = 10;
    private static final int DRAW_MARK = 11;
    private static final int DRAW_WRONG_MARK = 12;
    private static final int TOTAL_MINES = 40;
    private static final int BOARD_ROWS = 16;
    private static final int BOARD_COLS = 16;
    private static final int TOTAL_CELLS = BOARD_ROWS * BOARD_COLS;

    private int[] field;
    private boolean inGame;
    private int minesLeft;
    private transient Image[] img;
    private final JLabel statusbar;

    // Constructeur
    public Board(JLabel statusbar, boolean loadImages) {
        this.statusbar = statusbar;
        this.img = new Image[NUM_IMAGES];

        if (loadImages) {
            for (int i = 0; i < NUM_IMAGES; i++) {
                // Charger l'image depuis resources/images
                java.net.URL imgURL = getClass().getResource("/images/" + i + ".gif");
                if (imgURL != null) {
                    this.img[i] = new ImageIcon(imgURL).getImage();
                } else {
                    System.err.println("Image not found: " + i + ".gif");
                    this.img[i] = new BufferedImage(CELL_SIZE, CELL_SIZE, BufferedImage.TYPE_INT_ARGB);
                }
            }
        } else {
            for (int i = 0; i < NUM_IMAGES; i++) {
                this.img[i] = new BufferedImage(CELL_SIZE, CELL_SIZE, BufferedImage.TYPE_INT_ARGB);
            }
        }

        this.setDoubleBuffered(true);
        this.addMouseListener(new MinesAdapter());
        this.startNewGame();
    }

    public Board(JLabel statusbar) {
        this(statusbar, true);
    }

    public void startNewGame() {
        SecureRandom random = new SecureRandom();
        this.inGame = true;
        this.minesLeft = TOTAL_MINES;
        this.field = new int[TOTAL_CELLS];

        for (int i = 0; i < TOTAL_CELLS; i++) {
            this.field[i] = COVER_FOR_CELL;
        }

        this.statusbar.setText(Integer.toString(this.minesLeft));
        int placedMines = 0;

        while (placedMines < TOTAL_MINES) {
            int position = random.nextInt(TOTAL_CELLS);
            if (this.field[position] != COVERED_MINE_CELL) {
                this.field[position] = COVERED_MINE_CELL;
                placedMines++;
                this.updateNeighbors(position);
            }
        }
    }

    private void updateNeighbors(int position) {
        int col = position % BOARD_COLS;
        for (int dRow = -1; dRow <= 1; dRow++) {
            for (int dCol = -1; dCol <= 1; dCol++) {
                if (dRow != 0 || dCol != 0) {
                    int newPos = position + dRow * BOARD_COLS + dCol;
                    if (isValidNeighbor(newPos, col, dCol)) {
                        this.field[newPos]++;
                    }
                }
            }
        }
    }

    private boolean isValidNeighbor(int newPos, int col, int dCol) {
        return newPos >= 0 && newPos < TOTAL_CELLS
                && (dCol != -1 || col != 0)
                && (dCol != 1 || col != BOARD_COLS - 1)
                && this.field[newPos] != COVERED_MINE_CELL;
    }

    public void revealEmptyNeighbors(int index) {
        int row = index / BOARD_COLS;
        int col = index % BOARD_COLS;
        this.revealCell(row, col);
    }

    public void revealCell(int row, int col) {
        if (isValidCell(row, col)) {
            int pos = row * BOARD_COLS + col;
            if (this.field[pos] > 9) {
                this.field[pos] -= 10;
                if (this.field[pos] == 0) {
                    revealAdjacentCells(row, col);
                }
            }
        }
    }

    private void revealAdjacentCells(int row, int col) {
        for (int r = row - 1; r <= row + 1; r++) {
            for (int c = col - 1; c <= col + 1; c++) {
                if (r != row || c != col) {
                    this.revealCell(r, c);
                }
            }
        }
    }

    public boolean isValidCell(int row, int col) {
        return row >= 0 && row < BOARD_ROWS && col >= 0 && col < BOARD_COLS;
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        int uncovered = countUncoveredCells();
        drawAllCells(g);
        updateStatus(uncovered);
    }

    private int countUncoveredCells() {
        int uncovered = 0;
        for (int i = 0; i < BOARD_ROWS; i++) {
            for (int j = 0; j < BOARD_COLS; j++) {
                if (this.field[i * BOARD_COLS + j] == COVER_FOR_CELL) {
                    uncovered++;
                }
            }
        }
        return uncovered;
    }

    private void drawAllCells(Graphics g) {
        for (int i = 0; i < BOARD_ROWS; i++) {
            for (int j = 0; j < BOARD_COLS; j++) {
                int value = this.field[i * BOARD_COLS + j];
                int imageIndex = getImageIndex(value);
                g.drawImage(this.img[imageIndex], j * CELL_SIZE, i * CELL_SIZE, this);
            }
        }
    }

    private int getImageIndex(int cellValue) {
        return this.inGame ? getInGameImageIndex(cellValue) : getGameOverImageIndex(cellValue);
    }

    private int getInGameImageIndex(int value) {
        if (value > MARKED_MINE_CELL) return DRAW_MARK;
        else if (value > COVER_FOR_CELL) return DRAW_COVER;
        else {
            if (value == MINE_CELL) this.inGame = false;
            return value;
        }
    }

    private int getGameOverImageIndex(int value) {
        if (value == COVERED_MINE_CELL) return DRAW_MINE;
        else if (value == MARKED_MINE_CELL) return DRAW_MARK;
        else if (value > MARKED_MINE_CELL) return DRAW_WRONG_MARK;
        else return value > COVER_FOR_CELL ? DRAW_COVER : value;
    }

    private void updateStatus(int uncovered) {
        if (!this.inGame) this.statusbar.setText("Game lost");
        else if (uncovered == 0) {
            this.inGame = false;
            this.statusbar.setText("Game won");
        } else this.statusbar.setText(Integer.toString(this.minesLeft));
    }

    public boolean isInGame() {
        return inGame;
    }

    public int getMinesLeft() {
        return minesLeft;
    }

    class MinesAdapter extends MouseAdapter {
        @Override
        public void mousePressed(MouseEvent e) {
            int x = e.getX();
            int y = e.getY();
            int cCol = x / CELL_SIZE;
            int cRow = y / CELL_SIZE;

            if (!Board.this.inGame) {
                Board.this.startNewGame();
                Board.this.repaint();
            } else if (isWithinBoardBounds(x, y)) {
                int pos = cRow * BOARD_COLS + cCol;
                if (e.getButton() == MouseEvent.BUTTON3) handleRightClick(pos);
                else if (e.getButton() == MouseEvent.BUTTON1) handleLeftClick(pos);
                Board.this.repaint();
            }
        }

        private boolean isWithinBoardBounds(int x, int y) {
            return x < BOARD_COLS * CELL_SIZE && y < BOARD_ROWS * CELL_SIZE;
        }

        private void handleRightClick(int pos) {
            if (Board.this.field[pos] > COVER_FOR_CELL) {
                if (Board.this.field[pos] <= COVERED_MINE_CELL) placeMark(pos);
                else removeMark(pos);
                Board.this.statusbar.setText(Integer.toString(Board.this.minesLeft));
            }
        }

        private void placeMark(int pos) {
            if (Board.this.minesLeft > 0) {
                Board.this.field[pos] += MARK_FOR_CELL;
                Board.this.minesLeft--;
            } else Board.this.statusbar.setText("No marks left");
        }

        private void removeMark(int pos) {
            Board.this.field[pos] -= MARK_FOR_CELL;
            Board.this.minesLeft++;
        }

        private void handleLeftClick(int pos) {
            if (Board.this.field[pos] <= COVERED_MINE_CELL && Board.this.field[pos] > COVER_FOR_CELL) {
                Board.this.field[pos] -= COVER_FOR_CELL;
                if (Board.this.field[pos] == MINE_CELL) Board.this.inGame = false;
                if (Board.this.field[pos] == EMPTY_CELL) Board.this.revealEmptyNeighbors(pos);
            }
        }
    }
}
