package events.eventTypes;

import game.Batter;
import game.Pitcher;

import java.time.Instant;

public record WalkIssued(String gameId, long sequence, Instant occurredAt,
                         Batter batter, Pitcher pitcher) implements GameEvent {}
