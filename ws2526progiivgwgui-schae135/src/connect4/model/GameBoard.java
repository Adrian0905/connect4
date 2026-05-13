package connect4.model;

import connect4.ai.GroupAnalyzer;
import connect4.ai.Groups;
import connect4.ai.Minimax;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Represents the state of a connect4 game board.
 */
public class GameBoard implements Board {

    private final Player[][] board;
    private final Player firstPlayer;
    private final Player currentPlayer;
    private final boolean gameOver;
    private final Player winner;
    private int level;
    private List<Coordinates2D> witness = new ArrayList<>();
    private static final int MAX_LEVEL = 7;

    /**
     * Constructs a new GameBoard with the specified starting player.
     *
     * @param starter the player who starts the game
     */
    public GameBoard(Player starter) {
        this.board = new Player[ROWS][COLS];
        this.firstPlayer = starter;
        this.currentPlayer = starter;
        this.gameOver = false;
        this.winner = null;
        this.level = 4;
    }

    /**
     * Constructs a new GameBoard with the specified starting player and
     * the skill level for the machine.
     *
     * @param starter the player who starts the game
     * @param level   the skill level for the machine
     */
    public GameBoard(Player starter, int level) {
        this.board = new Player[ROWS][COLS];
        this.firstPlayer = starter;
        this.currentPlayer = starter;
        this.gameOver = false;
        this.winner = null;
        this.level = level;
    }

    /**
     * Constructor used for cloning the GameBoard.
     *
     * @param board         the game board
     * @param firstPlayer   the starting player
     * @param currentPlayer the current player
     * @param gameOver      indicates if the game is over
     * @param winner        the winner of the game
     * @param level         the skill level for the machine
     */
    private GameBoard(Player[][] board, Player firstPlayer,
                      Player currentPlayer, boolean gameOver, Player winner,
                      int level) {
        this.board = board;
        this.firstPlayer = firstPlayer;
        this.currentPlayer = currentPlayer;
        this.gameOver = gameOver;
        this.winner = winner;
        this.level = level;
    }

    /**
     * Creates and returns a deep copy of this GameBoard.
     *
     * @return A clone of this GameBoard.
     */
    @Override
    public GameBoard clone() {
        Player[][] cloneBoard = new Player[ROWS][COLS];
        for (int i = 0; i < ROWS; i++) {
            System.arraycopy(this.board[i], 0, cloneBoard[i], 0, COLS);
        }
        GameBoard copy = new GameBoard(cloneBoard, this.firstPlayer,
                this.currentPlayer, this.gameOver, this.winner, this.level);
        copy.witness = new ArrayList<>(this.witness);
        return copy;
    }

    /**
     * Returns the first player of the game.
     *
     * @return The first player.
     */
    @Override
    public Player getFirstPlayer() {
        return firstPlayer;
    }

    /**
     * Makes a move by placing a tile in the specified column.
     *
     * @param col The column where the tile has to be placed.
     * @return The new board state after the move.
     */
    @Override
    public Board move(int col) {
        if (col < 1 || col > COLS) {
            throw new IllegalArgumentException("Error! Invalid column: " + col);
        }
        int column = col - 1;
        int row = -1;
        for (int i = 0; i < ROWS; i++) {
            if (this.board[i][column] == null) {
                row = i;
                break;
            }
        }
        if (row == -1) {
            return null;
        }
        Player[][] newBoard = new Player[ROWS][COLS];
        for (int i = 0; i < ROWS; i++) {
            System.arraycopy(this.board[i], 0, newBoard[i], 0, COLS);
        }
        newBoard[row][column] = this.currentPlayer;
        Player newCurrent = otherPlayer(this.currentPlayer);

        List<Coordinates2D> newWitness = checkLine(newBoard, row, column,
                this.currentPlayer);
        Player newWinner = newWitness.isEmpty() ? null : this.currentPlayer;

        boolean newGameOver = (newWinner != null) || tie(newBoard);

        GameBoard result = new GameBoard(newBoard, this.firstPlayer, newCurrent,
                newGameOver, newWinner, this.level);
        result.witness = new ArrayList<>(newWitness);
        return result;
    }

    /**
     * Executes the machine's move using the Minimax algorithm and by adding
     * the immediate win score for the machine.
     *
     * @return The new board state after the machine's move.
     * @throws InterruptedException if the move is interrupted.
     */
    @Override
    public Board machineMove() throws InterruptedException {
        if (isGameOver()) {
            throw new IllegalMoveException("Error! The game is already over.");
        }
        if (this.currentPlayer != Player.MACHINE) {
            throw new IllegalMoveException("Error! It is not the machine's"
                    + "move");
        }
        Minimax minimax = new Minimax();
        Groups currentGroups = GroupAnalyzer.calculateInitialGroup(this);

        int bestValue = Integer.MIN_VALUE;
        int bestCol = -1;

        for (int i = 1; i <= COLS; i++) {
            if (Thread.currentThread().isInterrupted()) {
                throw new InterruptedException();
            }
            Board next = this.move(i);
            if (next != null) {
                Groups nextGroups = new Groups(currentGroups);
                int row = GroupAnalyzer.findRow(this, i);
                GroupAnalyzer.updateGroup(this, nextGroups, row, i - 1,
                        Player.MACHINE);

                int r = (next.getWinner() == Player.MACHINE) ? 5000000 : 0;

                int minEval = minimax.minimax(next, nextGroups, this.level - 1,
                        false);

                int eval = r + minEval;
                if (eval > bestValue) {
                    bestValue = eval;
                    bestCol = i;
                }
            }
        }
        return (bestCol != -1) ? this.move(bestCol) : null;
    }

    /**
     * Returns the other player.
     *
     * @param player the current player
     * @return the other player
     */
    private Player otherPlayer(Player player) {
        if (player == Player.HUMAN) {
            return Player.MACHINE;
        }
        return Player.HUMAN;
    }

    /**
     * Checks for a winning line starting from the given position.
     *
     * @param board  the game board
     * @param row    the starting row
     * @param col    the starting column
     * @param player the player to check for
     * @return a list of coordinates forming the winning line, an empty list if
     * there is no winning line
     */
    private List<Coordinates2D> checkLine(Player[][] board, int row, int col,
                                          Player player) {
        int[][] directions = {{0, 1}, {1, 0}, {1, 1}, {-1, 1}};
        for (int[] dir : directions) {
            List<Coordinates2D> line = new ArrayList<>();
            line.add(new Coordinates2D(row, col));

            int r = row + dir[0];
            int c = col + dir[1];
            while (r >= 0 && r < ROWS && c >= 0 && c < COLS && board[r][c]
                    == player) {
                line.add(new Coordinates2D(r, c));
                r += dir[0];
                c += dir[1];
            }
            r = row - dir[0];
            c = col - dir[1];
            while (r >= 0 && r < ROWS && c >= 0 && c < COLS && board[r][c]
                    == player) {
                line.add(new Coordinates2D(r, c));
                r -= dir[0];
                c -= dir[1];
            }
            if (line.size() >= CONNECT) {
                line.sort(null);
                return line;
            }
        }
        return new ArrayList<>();
    }

    /**
     * Checks if the game is a tie.
     *
     * @param board the game board
     * @return true if the game is a tie, false otherwise
     */
    private boolean tie(Player[][] board) {
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                if (board[i][j] == null) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Sets the skill level of the machine.
     *
     * @param level The skill as an integer between 1 and MAX_LEVEL.
     */
    @Override
    public void setLevel(int level) {
        if (level < 1 || level > MAX_LEVEL) {
            System.out.println("Error! The game level must be between 1 and "
                    + MAX_LEVEL + ".");
        }
        this.level = level;
    }

    /**
     * Returns whether the game is over.
     *
     * @return true if the game is over, false otherwise
     */
    @Override
    public boolean isGameOver() {
        return this.gameOver;
    }

    /**
     * Returns the winner of the game.
     *
     * @return the winner
     */
    @Override
    public Player getWinner() {
        return this.winner;
    }

    /**
     * Returns the skill level of the machine.
     *
     * @return the skill level
     */
    public int getLevel() {
        return this.level;
    }

    /**
     * Returns the coordinates of the winning line.
     *
     * @return the coordinates of the winning line
     */
    @Override
    public Collection<Coordinates2D> getWitness() {
        return new ArrayList<>(this.witness);
    }

    /**
     * Returns the content of the slot at the specified coordinates.
     *
     * @param row The row of the slot in the game grid.
     * @param col The column of the slot in the game grid.
     * @return The slot's content.
     */
    @Override
    public Player getSlot(int row, int col) {
        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) {
            throw new IllegalArgumentException("Error! Invalid coordinates: "
                    + "(" + row + ", " + col + ").");
        }
        return board[row][col];
    }

    /**
     * Returns a string representation of the game board.
     *
     * @return a string representation of the game board
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = ROWS - 1; i >= 0; i--) {
            for (int j = 0; j < COLS; j++) {
                if (board[i][j] == null) {
                    sb.append(".");
                } else if (board[i][j] == Player.HUMAN) {
                    sb.append("X");
                } else {
                    sb.append("O");
                }
                if (j < COLS - 1) {
                    sb.append(" ");
                }
            }
            if (i > 0) {
                sb.append("\n");
            }
        }
        return sb.toString();
    }
}
