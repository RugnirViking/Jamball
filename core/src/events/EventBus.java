package events;

import events.eventTypes.GameEvent;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class EventBus {
    private final List<EventListener> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(EventListener l) {
        listeners.add(l);
    }

    public void publish(List<? extends GameEvent> events) {
        events.forEach(this::publish);
    }

    public void publish(GameEvent e) {
        // notify all listeners synchronously, in order of subscription
        listeners.forEach(l -> l.on(e));
    }
}
