package StackOverflow.observer;

// PART 2 of 4: the CONTRACT.
// Anything that wants to react to activity implements this.
public interface ActivityListener {
    void onActivity(ActivityEvent event);
}
