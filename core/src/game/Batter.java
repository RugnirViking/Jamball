package game;

public class Batter extends Player {
    /**
     * Represents a batter in a baseball game.
     * This class extends the game.Player class and adds specific attributes and methods for batters
     */

    public Batter (String name) {
        super(name);
    }

    public static Batter FromPlayer(Player p) {
        Batter batter = new Batter(p.name);
        batter.number = p.number;
        batter.isNativePitcher = p.isNativePitcher;
        return batter;
    }
}
