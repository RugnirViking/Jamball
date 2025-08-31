package game;

public interface OutputService {
    /**
     * Represents a service for outputting game status.
     * This interface defines a method to send the current status of the game.
     */
    void sendStatus(String status);
}
