package tn.isg.economics.dashboard.util;

import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/** Observer pattern: minimal event bus. */
public class EventBus<T> {
    private final Set<Listener<T>> listeners = new CopyOnWriteArraySet<>();
    public void subscribe(Listener<T> l) { listeners.add(l); }
    public void unsubscribe(Listener<T> l) { listeners.remove(l); }
    public void publish(T event) { for (Listener<T> l : listeners) l.onEvent(event); }
}
