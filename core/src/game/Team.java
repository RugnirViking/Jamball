package game;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Team {
    /**
     * Represents a team in a baseball game.
     * This class holds the name of the team, the players on the team, and their current score.
     * It provides methods to update the team's score, add players, and retrieve the team's information.
     *
     * a team usually has
     */
    public String name;
    public List<Batter> batterPlayers;
    public List<Pitcher> pitcherPlayers;
    public int currentBatterIndex;

    public List<Player> getAllPlayers() {
        List<Player> allPlayers = new ArrayList<>();
        allPlayers.addAll(batterPlayers);
        allPlayers.addAll(pitcherPlayers);
        return allPlayers;
    }

    public String getName() {;
        return name;
    }

    public Team(String name) {
        this.name = name;
        this.batterPlayers = new ArrayList<>();
        this.pitcherPlayers = new ArrayList<>();
        this.currentBatterIndex = 0;
    }

    public void NumberPlayers() {
        // we're going to remove any duplicate nonzero numbers by setting all except the first to zero
        // then we'll renumber all players sequentially starting from 1, skipping any existing nonzero number

        List<Player> all = getAllPlayers();

        // ---- Pass 1: remove duplicate non-zero numbers (keep the first) ----
        Set<Integer> seen = new HashSet<>();
        for (int i = 0; i < all.size(); i++) {
            int n = all.get(i).number;
            if (n != 0) {
                if (seen.contains(n)) {
                    all.get(i).number = 0; // duplicate, set to zero
                } else {
                    seen.add(n);
                }
            }
        }
        // ---- Pass 2: collect used numbers; assign the rest sequentially, skipping used ----
        Set<Integer> used = new HashSet<>(seen);
        int next = 1;

        for (int i = 0; i < all.size(); i++) {
            int n = all.get(i).number;
            if (n == 0) {
                // find next unused positive number
                while (used.contains(next)) next++;
                all.get(i).number = next;
                used.add(next);
                next++;
            }
        }
    }

    public void addBatter(Batter batter) {
        if (batter != null) {
            batterPlayers.add(batter);
        }
    }

    public void addPitcher(Pitcher pitcher) {
        if (pitcher != null) {
            pitcherPlayers.add(pitcher);
        }
    }

    public String describeTeam() {

        StringBuilder sb = new StringBuilder();
        sb.append("game.Team Name: ").append(name).append("\n");
        sb.append("Batters: \n");
        for (Batter batter : batterPlayers) {
            sb.append("- #").append(batter.number).append(" ").append(batter.name).append("\n");
        }
        sb.append("Pitchers: \n");
        for (Pitcher pitcher : pitcherPlayers) {
            sb.append("- #").append(pitcher.number).append(" ").append(pitcher.name).append("\n");
        }

        return sb.toString();
    }
}
