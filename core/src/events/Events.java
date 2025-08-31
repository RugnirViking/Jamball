package events;
import events.eventTypes.*;
import game.Batter;
import game.Pitcher;
import game.Team;

import java.util.function.Function;

public final class Events {
    public static Function<GameEventPublisher, RunScored> RunScored(Batter runnerId, Team teamId, Pitcher pitcher, ScoreCause cause) {
        return c -> new RunScored(c.gameId(), c.nextSequence(), c.now(), runnerId, teamId, pitcher, cause);
    }

    public static Function<GameEventPublisher, GameEvent> OutRecorded(Batter currentBatter, Pitcher currentPitcher, SubjectType subjectType, OutType outType) {
        return c -> new events.eventTypes.OutRecorded(c.gameId(), c.nextSequence(), c.now(), currentBatter, currentPitcher, subjectType, outType);
    }

    public static Function<GameEventPublisher, GameEvent> WalkIssued(Batter currentBatter, Pitcher currentPitcher) {
        return c -> new events.eventTypes.WalkIssued(c.gameId(), c.nextSequence(), c.now(), currentBatter, currentPitcher);
    }

    public static Function<GameEventPublisher, GameEvent> BallInPlay(Batter currentBatter, Pitcher currentPitcher, SubjectType subjectType, HitType hitType, int rbi) {

        return c -> new events.eventTypes.BallInPlay(c.gameId(), c.nextSequence(), c.now(), currentBatter, currentPitcher, hitType, rbi);
    }

    public static Function<GameEventPublisher, GameEvent> AtBatStarted(Batter currentBatter, Pitcher currentPitcher) {
        return c -> new events.eventTypes.AtBatStarted(c.gameId(), c.nextSequence(), c.now(), currentBatter, currentPitcher);
    }
}
