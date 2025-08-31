package events.eventTypes;

import game.Batter;
import game.Pitcher;

import java.time.Instant;

public record AtBatStarted(String gameId, long sequence, Instant occurredAt,
                           Batter batter, Pitcher pitcher) implements GameEvent {}


