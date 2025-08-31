package events.eventTypes;

import game.Batter;
import game.Pitcher;

import java.time.Instant;

public record BallInPlay(String gameId, long sequence, Instant occurredAt,
                         Batter batter, Pitcher pitcher, HitType hitType, int rbi) implements GameEvent {}
