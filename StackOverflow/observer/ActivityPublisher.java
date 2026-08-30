package StackOverflow.observer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

// THE SEAM. Holds listeners as an INTERFACE type, so this class never
// learns the name of a single concrete listener.
//
// Copy-on-write: registration happens once at startup, publishing happens
// constantly, and iteration must never hit ConcurrentModificationException.
public class ActivityPublisher {
    private final List<ActivityListener> listeners = new CopyOnWriteArrayList<>();

    public void register(ActivityListener listener) {
        listeners.add(listener);
    }

    // Listeners must be thread-safe: this runs on the caller's thread,
    // and several threads can publish at once.
    public void publish(ActivityEvent event) {
        for (ActivityListener listener : listeners) {
            listener.onActivity(event);
        }
    }
}
