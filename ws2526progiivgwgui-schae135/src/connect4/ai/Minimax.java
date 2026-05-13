package connect4.ai;

import connect4.model.Board;
import connect4.model.Player;

/**
 * The Minimax class implements the minimax algorithm for the connect4 game and
 * evaluates the game state by using the formula.
 */
public class Minimax {

    private static final int BASE_P = 50;

    /**
     * Evaluates the given groups using the formula.
     *
     * @param groups the groups to evaluate
     * @return the evaluation score
     */
    public int evaluate(Groups groups) {

        int p = BASE_P + groups.machineCounts[2] + 4 * groups.machineCounts[3]
                + 5000 * groups.machineCounts[4] - groups.humanCounts[2] - 4
                * groups.humanCounts[3] - 500000 * groups.humanCounts[4];

        int q = (groups.machineColCount[2] + 2 * groups.machineColCount[3] + 3
                * groups.machineColCount[4] + 2 * groups.machineColCount[5]
                + groups.machineColCount[6]) - (groups.humanColCount[2] + 2
                * groups.humanColCount[3] + 3 * groups.humanColCount[4] + 2
                * groups.humanColCount[5] + groups.humanColCount[6]);

        return p + q;

    }

    /**
     * Implements the minimax algorithm to evaluate the best move for the
     * machine player.
     *
     * @param board  the current game board
     * @param groups the current groups
     * @param depth  the depth of the evaluation
     * @param isMax  true if the current player is the maximizer (machine),
     *               false if the current player is the minimizer (human)
     * @return the evaluation score
     */
    public int minimax(Board board, Groups groups, int depth, boolean isMax) {
        if (depth == 0) {
            Groups fullScan = GroupAnalyzer.calculateInitialGroup(board);
            return evaluate(fullScan);
        }


        int currentEval = evaluate(groups);

        if (isMax) {
            int max = Integer.MIN_VALUE;
            for (int i = 1; i <= Board.COLS; i++) {
                Board next = board.move(i);
                if (next != null) {
                    Groups nextGroups = new Groups(groups);
                    int row = GroupAnalyzer.findRow(board, i);
                    GroupAnalyzer.updateGroup(board, nextGroups, row, i - 1,
                            Player.MACHINE);
                    int eval = minimax(next, nextGroups, depth - 1, false);
                    max = Math.max(max, eval);
                }
            }
            return (max == Integer.MIN_VALUE) ? currentEval : currentEval + max;
        } else {
            int min = Integer.MAX_VALUE;
            for (int i = 1; i <= Board.COLS; i++) {
                Board next = board.move(i);
                if (next != null) {
                    Groups nextGroups = new Groups(groups);
                    int row = GroupAnalyzer.findRow(board, i);

                    GroupAnalyzer.updateGroup(board, nextGroups, row, i - 1,
                            Player.HUMAN);
                    int eval = minimax(next, nextGroups, depth - 1, true);
                    min = Math.min(min, eval);
                }
            }
            return (min == Integer.MAX_VALUE) ? currentEval : currentEval + min;
        }
    }
}
