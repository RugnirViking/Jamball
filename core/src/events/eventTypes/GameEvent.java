package events.eventTypes;

import java.time.Instant;

public interface GameEvent {
    String gameId();
    long sequence();           // monotonic within a single baseball game
    Instant occurredAt();
}
