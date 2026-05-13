package connect4.model;

import java.util.Objects;

/**
 * The Coordinates2D class represents a pair of 2D coordinates.
 */
public class Coordinates2D implements Comparable<Coordinates2D> {

    private final int row;
    private final int col;

    /**
     * Constructs a Coordinates2D object with the given row and column.
     *
     * @param row the row
     * @param col the column
     */
    public Coordinates2D(int row, int col) {
        this.row = row;
        this.col = col;
    }

    /**
     * Returns the row coordinate.
     *
     * @return the row
     */
    public int getRow() {
        return row;
    }

    /**
     * Returns the column coordinate.
     *
     * @return the column
     */
    public int getCol() {
        return col;
    }

    /**
     * Compares two Coordinates2D objects first by row, then by column.
     *
     * @param o the object to be compared.
     * @return a negative integer, zero, or a positive integer as this object
     * is less than, equal to, or greater than the specified object.
     */
    @Override
    public int compareTo(Coordinates2D o) {
        if (row != o.row) {
            return Integer.compare(row, o.row);
        }
        return Integer.compare(col, o.col);
    }

    /**
     * Indicates whether some other object is equal to this one.
     *
     * @param o the object to be compared.
     * @return true if the object is identical, false otherwise.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Coordinates2D that)) {
            return false;
        }
        return this.row == that.row && this.col == that.col;
    }

    /**
     * Returns a hash code value for the object.
     *
     * @return the hash code value for this object.
     */
    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }
}
