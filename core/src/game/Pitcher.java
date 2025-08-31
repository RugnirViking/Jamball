package game;

public class Pitcher extends Player {
    /**
     * Represents a pitcher in a baseball game.
     * This class extends the game.Player class and adds specific attributes and methods for pitchers.
     * It includes the number of pitches thrown, the number of strikes, and methods to update these values.
     */

    public Pitcher(String name) {
        super(name);
    }

    public static Pitcher FromPlayer(Player p) {
        Pitcher pitcher = new Pitcher(p.name);
        pitcher.number = p.number;
        pitcher.isNativePitcher = p.isNativePitcher;
        return pitcher;
    }
}
