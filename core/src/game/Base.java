package game;

public class Base {
    /**
     * Represents a base in a baseball game.
     * This class holds the status of the base (whether it is occupied or not)
     * and provides methods to update the base's status.
     */
    public boolean isOccupied() {;
        return occupiedBy != null; // returns true if the base is occupied by a batter
    }
    public Batter occupiedBy; // the batter currently occupying this base

}
