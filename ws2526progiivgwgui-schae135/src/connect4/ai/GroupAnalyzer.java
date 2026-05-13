package connect4.ai;

import connect4.model.Board;
import connect4.model.Player;

/**
 * The GroupAnalyzer class analyzes the board and updates the Groups with the
 * counts of connected pieces for both players.
 */
public class GroupAnalyzer {

    /**
     * Updates the Groups object based on the latest move, by checking all
     * directions from the placed piece.
     *
     * @param prevBoard the board before the latest move
     * @param groups    the Groups object to update
     * @param row       the row of the latest move
     * @param col       the column of the latest move
     * @param player    the player who made the latest move
     */
    public static void updateGroup(Board prevBoard, Groups groups, int row,
                                   int col, Player player) {
        if (player == Player.MACHINE) {
            groups.machineColCount[col + 1]++;
        } else {
            groups.humanColCount[col + 1]++;
        }
        int[][] directions = {{0, 1}, {1, 0}, {1, 1}, {-1, 1}};
        for (int[] d : directions) {
            int dr = d[0], dc = d[1];

            int left = count(prevBoard, row, col, -dr, -dc, player);
            int right = count(prevBoard, row, col, dr, dc, player);

            if (left >= 2) {
                change(groups, player, Math.min(left, Board.CONNECT), -1);
            }
            if (right >= 2) {
                change(groups, player, Math.min(right, Board.CONNECT), -1);
            }
            int newLength = left + 1 + right;
            if (newLength >= 2) {
                change(groups, player, Math.min(newLength, Board.CONNECT), 1);
            }
        }
    }

    /**
     * Calculates the initial Groups object for the given board by scanning all
     * slots and counting connections for both players.
     *
     * @param board the game board
     * @return the calculated Groups object
     */
    public static Groups calculateInitialGroup(Board board) {
        Groups groups = new Groups();
        for (int i = 0; i < Board.COLS; i++) {
            for (int j = 0; j < Board.ROWS; j++) {
                Player player = board.getSlot(j, i);
                if (player == Player.MACHINE) {
                    groups.machineColCount[i + 1]++;
                } else if (player == Player.HUMAN) {
                    groups.humanColCount[i + 1]++;
                }
            }
        }

        int[][] directions = {{0, 1}, {1, 0}, {1, 1}, {-1, 1}};
        for (int i = 0; i < Board.ROWS; i++) {
            for (int j = 0; j < Board.COLS; j++) {
                Player player = board.getSlot(i, j);
                if (player == null) {
                    continue;
                }
                for (int[] d : directions) {
                    int prevRow = i - d[0];
                    int prevCol = j - d[1];
                    if (prevRow < 0 || prevRow >= Board.ROWS || prevCol < 0
                            || prevCol >= Board.COLS || board.getSlot(prevRow,
                            prevCol) != player) {
                        int length = 1;
                        int nr = i + d[0];
                        int nc = j + d[1];
                        while (nr >= 0 && nr < Board.ROWS && nc >= 0 && nc
                                < Board.COLS && board.getSlot(nr, nc)
                                == player) {
                            length++;
                            nr += d[0];
                            nc += d[1];
                        }
                        if (length >= 2) {
                            change(groups, player, Math.min(length,
                                    Board.CONNECT), 1);
                        }
                    }
                }
            }
        }
        return groups;
    }

    /**
     * Counts the number of connected pieces in a direction.
     *
     * @param board  the game board
     * @param r      the starting row
     * @param c      the starting column
     * @param dr     the row direction
     * @param dc     the column direction
     * @param player the player for whom to count
     * @return the count of connected pieces
     */
    private static int count(Board board, int r, int c, int dr, int dc,
                             Player player) {
        int count = 0;
        int row = r + dr;
        int col = c + dc;
        while (row >= 0 && row < Board.ROWS && col >= 0 && col < Board.COLS) {
            if (board.getSlot(row, col) == player) {
                count++;
                row += dr;
                col += dc;
            } else {
                break;
            }
        }
        return count;
    }

    /**
     * Changes the count of connected pieces in the Groups object.
     *
     * @param groups  the Groups object
     * @param player the player whose count to change
     * @param length the length of the connection
     * @param delta  the change amount
     */
    private static void change(Groups groups, Player player, int length,
                               int delta) {
        if (player == Player.MACHINE) {
            groups.machineCounts[length] += delta;
        } else {
            groups.humanCounts[length] += delta;
        }
    }

    /**
     * Finds the row where the next piece would land in the given column.
     *
     * @param board the game board
     * @param col   the column number
     * @return the row, or -1 if the column is full
     */
    public static int findRow(Board board, int col) {
        int internalCol = col - 1;
        for (int i = 0; i < Board.ROWS; i++) {
            if (board.getSlot(i, internalCol) == null) {
                return i;
            }
        }
        return -1;
    }
}
