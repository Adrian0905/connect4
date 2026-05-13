package connect4.view;

import connect4.model.Board;
import connect4.model.GameBoard;
import connect4.model.IllegalMoveException;
import connect4.model.Player;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;

/**
 * Implements the main window of the connect4 game. It contains buttons for
 * starting a new game, switching the starting player and quitting the game,
 * as well as a level selector and the board panel. It handles user input
 * and manages the game state.
 */
public class Window extends JFrame {
    private Board gameBoard = new GameBoard(Player.HUMAN);
    private Thread machineThread;
    private final BoardPanel boardPanel;
    private static final int MIN_WIDTH = 350;
    private static final int MIN_HEIGHT = 350;
    private static final int DEFAULT_WIDTH = 600;
    private static final int DEFAULT_HEIGHT = 600;
    private static final int MIN_LEVEL = 1;
    private static final int MAX_LEVEL = 7;
    private static final int DEFAULT_LEVEL = 4;

    /**
     * Constructs a new Window with buttons for restarting the game, switching
     * the starting player and quitting the game, as well as a level selector
     * and the board panel.
     */
    public Window() {
        setTitle("Connect Four");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout());
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                quitGame();
            }
        });

        JPanel controls = new JPanel();
        JButton buttonNew = new JButton("New");
        JButton buttonSwitch = new JButton("Switch");
        JButton buttonQuit = new JButton("Quit");
        JComboBox<Integer> levelSelector =
                new JComboBox<>();
        for (int i = MIN_LEVEL; i <= MAX_LEVEL; i++) {
            levelSelector.addItem(i);
        }
        levelSelector.setSelectedItem(DEFAULT_LEVEL);

        controls.add(levelSelector);
        controls.add(buttonNew);
        controls.add(buttonSwitch);
        controls.add(buttonQuit);
        add(controls, BorderLayout.SOUTH);

        this.boardPanel = new BoardPanel(this::handleMove);
        add(boardPanel, BorderLayout.CENTER);

        buttonQuit.addActionListener(e -> quitGame());
        buttonNew.addActionListener(e -> resetGame());
        buttonSwitch.addActionListener(e -> switchStarter());
        levelSelector.addActionListener(e -> {
            int level = (int) levelSelector.getSelectedItem();
            gameBoard.setLevel(level);
        });

        pack();
        setMinimumSize(new Dimension(MIN_WIDTH, MIN_HEIGHT));
        setSize(DEFAULT_WIDTH, DEFAULT_HEIGHT);
        setResizable(true);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    /**
     * Handles a move made by the human player. It throws an error message
     * if the move is illegal or the column is full. If the game is not over
     * after the human move, it starts the machine's move.
     *
     * @param col the column where the human player wants to place their piece.
     * @throws IllegalMoveException if it is not the player's turn or the game
     *                              is already over.
     */
    public void handleMove(int col) {
        if (machineThread != null && machineThread.isAlive()) {
            displayErrorMessage("Error! It is not your turn!");
            return;
        }
        if (gameBoard.isGameOver()) {
            displayErrorMessage("Error! The game is alreay over!");
            return;
        }
        try {
            Board next = gameBoard.move(col);
            if (next == null) {
                displayErrorMessage("Error! Column is full!");
                return;
            }
            gameBoard = next;
            boardPanel.updateView(gameBoard);
            if (!gameBoard.isGameOver()) {
                startMachineMove();
            } else {
                checkWinner();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Error! Illegal Move!",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Displays an error message in a dialog box.
     *
     * @param message the error message to display.
     */
    private void displayErrorMessage(String message) {
        JOptionPane.showMessageDialog(null,
                message,
                "Error", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Checks if there is a winner or a tie and displays a message accordingly.
     */
    private void checkWinner() {
        Player winner = gameBoard.getWinner();
        if (winner != null) {
            if (winner == Player.HUMAN) {
                JOptionPane.showMessageDialog(null,
                        "Congratulations! You win!",
                        "Game Over", JOptionPane.INFORMATION_MESSAGE);
            } else if (winner == Player.MACHINE) {
                JOptionPane.showMessageDialog(null,
                        "Sorry! Machine wins!",
                        "Game Over", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null,
                        "It's a tie!",
                        "Game Over", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    /**
     * Starts the machine's move in a separate thread to improve efficiency.
     */
    public void startMachineMove() {
        machineThread = new Thread(() -> {
            try {
                Board next = gameBoard.machineMove();
                SwingUtilities.invokeLater(() -> {
                    gameBoard = next;
                    boardPanel.updateView(gameBoard);
                    if (gameBoard.isGameOver()) {
                        checkWinner();
                    }
                });
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        machineThread.start();
    }

    /**
     * Starts a new game with the same starting player and level as the
     * previous game.
     */
    public void resetGame() {
        if (machineThread != null) {
            machineThread.interrupt();

        }
        int currentLevel = ((GameBoard) gameBoard).getLevel();
        gameBoard = new GameBoard(gameBoard.getFirstPlayer(), currentLevel);
        boardPanel.updateView(gameBoard);
        if (gameBoard.getFirstPlayer() == Player.MACHINE) {
            startMachineMove();
        }
    }

    /**
     * Switches the starting player and starts a new game with the level of
     * the previous game.
     */
    public void switchStarter() {
        if (machineThread != null) {
            machineThread.interrupt();
        }
        int currentLevel = ((GameBoard) gameBoard).getLevel();
        Player newStarter = gameBoard.getFirstPlayer() == Player.HUMAN
                ? Player.MACHINE : Player.HUMAN;
        gameBoard = new GameBoard(newStarter, currentLevel);
        boardPanel.updateView(gameBoard);
        if (newStarter == Player.MACHINE) {
            startMachineMove();
        }
    }

    /**
     * Quits the game by interrupting the machine thread and disposing the
     * window.
     */
    public void quitGame() {
        if (machineThread != null && machineThread.isAlive()) {
            machineThread.interrupt();
        }
        this.dispose();
    }

    /**
     * The main method to start the connect4 game window.
     *
     * @param args the command line arguments (not used).
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Window();
        });
    }
}