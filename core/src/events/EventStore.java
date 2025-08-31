package events;

import events.eventTypes.GameEvent;

import java.util.List;

public interface EventStore {
    void append(String gameId, List<? extends GameEvent> events);
    List<GameEvent> loadAll(String gameId);
}

