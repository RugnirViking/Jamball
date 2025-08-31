package game;

import events.EventListener;
import events.eventTypes.*;

public class GameStatsView implements EventListener {
    public int runsBySingle, runsByDouble, runsByTriple, runsByHomeRun, runsByWalks;
    public int walkouts, strikeouts, contactOuts;

    @Override public void on(GameEvent e) {
        if (e instanceof BallInPlay bip) {
            switch (bip.hitType()) {
                case SINGLE -> runsBySingle += bip.rbi();
                case DOUBLE -> runsByDouble += bip.rbi();
                case TRIPLE -> runsByTriple += bip.rbi();
                case HOME_RUN -> runsByHomeRun += bip.rbi();
            }
        } else if  (e instanceof RunScored rs && rs.cause() == ScoreCause.WALK) {
            runsByWalks++;
        } else if (e instanceof OutRecorded or) {
            if (or.outType() == OutType.STRIKEOUT) strikeouts++;
            else contactOuts++;
        }
    }

    @Override public String toString() {
        return "GameStats{" +
                "runsBySingle=" + runsBySingle +
                ", runsByDouble=" + runsByDouble +
                ", runsByTriple=" + runsByTriple +
                ", runsByHomeRun=" + runsByHomeRun +
                ", runsByWalks=" + runsByWalks +
                ", walkouts=" + walkouts +
                ", strikeouts=" + strikeouts +
                ", contactOuts=" + contactOuts + '}';
    }
}