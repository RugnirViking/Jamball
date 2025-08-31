package events.eventTypes;

import game.Batter;
import game.Pitcher;
import game.Team;

import java.time.Instant;

public record RunScored(String gameId, long sequence, Instant occurredAt,
                        Batter runner, Team team, Pitcher pitcher, ScoreCause cause) implements GameEvent {}


