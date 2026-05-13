package connect4.ai;

import connect4.model.Board;

/**
 * The Groups class saves the counts of connected pieces for the human and
 * machine.
 */
public class Groups {

    public final int[] machineCounts = new int[Board.CONNECT + 1];
    public final int[] humanCounts = new int[Board.CONNECT + 1];

    public final int[] machineColCount = new int[Board.COLS + 1];
    public final int[] humanColCount = new int[Board.COLS + 1];

    /**
     * Constructs a new empty Groups object.
     */
    public Groups() {
    }

    /**
     * Constructs a new Groups object by copying another Groups object.
     *
     * @param other the Groups object to copy
     */
    public Groups(Groups other) {
        System.arraycopy(other.machineCounts, 0, this.machineCounts,
                0, Board.CONNECT + 1);
        System.arraycopy(other.humanCounts, 0, this.humanCounts,
                0, Board.CONNECT + 1);
        System.arraycopy(other.machineColCount, 0, this.machineColCount,
                0, Board.COLS + 1);
        System.arraycopy(other.humanColCount, 0, this.humanColCount,
                0, Board.COLS + 1);
    }
}
