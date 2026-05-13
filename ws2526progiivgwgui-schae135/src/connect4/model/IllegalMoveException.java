package connect4.model;

/**
 * Exception thrown when it is not the player's turn or the game is over.
 */
public class IllegalMoveException extends RuntimeException {

    /**
     * Constructs a new IllegalMoveException with the specified message.
     *
     * @param message the message.
     */
    public IllegalMoveException(String message) {
        super(message);
    }
}
