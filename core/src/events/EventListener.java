package events;

import events.eventTypes.GameEvent;

public interface EventListener {
    void on(GameEvent e);
}
