package events.eventTypes;

import java.time.Instant;

public record InningAdvanced(String gameId, long sequence, Instant occurredAt,
                             int inningNumber, boolean isTop) implements GameEvent {}
