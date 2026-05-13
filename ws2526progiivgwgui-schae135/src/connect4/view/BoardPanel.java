package connect4.view;

import connect4.model.Board;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.util.function.Consumer;
import java.awt.event.MouseEvent;

/**
 * Implements the representation of the connect4 board. It consists of a grid
 * of slots and handles mouse clicks to determine which column was clicked.
 * The view is updated based on the current state of the game board.
 */
public class BoardPanel extends JPanel {
    private final Slot[][] slots = new Slot[Board.ROWS][Board.COLS];

    /**
     * Constructs a new BoardPanel with a mouse click listener.
     *
     * @param onColumnClick the function to call when a column is clicked.
     */
    public BoardPanel(Consumer<Integer> onColumnClick) {
        setLayout(new GridLayout(Board.ROWS, Board.COLS));
        setBackground(Color.BLUE);
        for (int i = Board.ROWS - 1; i >= 0; i--) {
            for (int j = 0; j < Board.COLS; j++) {
                slots[i][j] = new Slot();
                add(slots[i][j]);
            }
        }
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int width = getWidth();
                int col = (e.getX() * Board.COLS / width) + 1;
                onColumnClick.accept(col);
            }
        });
    }

    /**
     * Updates the view based on the current state of the board.
     *
     * @param board the current game board.
     */
    public void updateView(Board board) {
        var witness = board.getWinner() != null ? board.getWitness() : null;
        for (int i = 0; i < Board.ROWS; i++) {
            for (int j = 0; j < Board.COLS; j++) {
                boolean isWin = false;
                if (witness != null) {
                    for (var coordinates : witness) {
                        if (coordinates.getRow() == i
                                && coordinates.getCol() == j) {
                            isWin = true;
                            break;
                        }
                    }
                }
                slots[i][j].setOwner(board.getSlot(i, j), isWin);
            }
        }
        revalidate();
        repaint();
    }
}