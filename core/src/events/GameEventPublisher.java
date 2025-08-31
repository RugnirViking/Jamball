package events;

import events.eventTypes.GameEvent;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;

public class GameEventPublisher {
    private final String gameId;
    private final EventStore store;
    private final EventBus bus;
    private final Clock clock;          // testable time source
    private final AtomicLong seq = new AtomicLong(0); // monotonic per game

    public GameEventPublisher(String gameId, EventStore store, EventBus bus) {
        this(gameId, store, bus, Clock.systemUTC());
    }

    public GameEventPublisher(String gameId, EventStore store, EventBus bus, Clock clock) {
        this.gameId = gameId;
        this.store  = store;
        this.bus    = bus;
        this.clock  = clock;
    }

    public String gameId() { return gameId; }
    public long nextSequence() { return seq.incrementAndGet(); }
    public Instant now() { return clock.instant(); }

    /** Generic emitter where the caller only provides domain fields via a factory. */
    public <E extends GameEvent> E emit(Function<GameEventPublisher, E> eventFactory) {
        E e = eventFactory.apply(this);              // factory uses gameId(), nextSequence(), now()
        store.append(gameId, List.of(e));
        bus.publish(e);
        return e;
    }

    /** Convenience to emit a batch in order, each with its own fresh sequence/instant. */
    public <E extends GameEvent> List<E> emitAll(List<Function<GameEventPublisher, E>> factories) {
        var events = factories.stream().map(f -> f.apply(this)).toList();
        store.append(gameId, events);
        bus.publish(events);
        return events;
    }
}
