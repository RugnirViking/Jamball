package events;

import events.eventTypes.GameEvent;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryEventStore implements EventStore {
    private final Map<String, List<GameEvent>> byGame = new ConcurrentHashMap<>();

    @Override
    public void append(String gameId, List<? extends GameEvent> events) {
        byGame.computeIfAbsent(gameId, k -> new ArrayList<>()).addAll(events);
    }

    @Override
    public List<GameEvent> loadAll(String gameId) {
        // Return a defensive copy in insertion order
        return List.copyOf(byGame.getOrDefault(gameId, List.of()));
    }
}
