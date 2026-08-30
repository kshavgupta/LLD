package StackOverflow.observer;

import StackOverflow.entity.Post;
import StackOverflow.entity.User;
import StackOverflow.enums.ActivityType;

// Describes WHAT HAPPENED and WHO TOOK PART - never what should result.
// Keeping consequences out of the event is what lets another listener
// (notifications, badges) reuse it unchanged.
public class ActivityEvent {
    private final ActivityType type;
    private final User actor;      // who performed the action
    private final Post targetPost; // the post acted upon
    private final boolean revoked; // true when the action is being taken back

    public ActivityEvent(ActivityType type, User actor, Post targetPost) {
        this(type, actor, targetPost, false);
    }

    public ActivityEvent(ActivityType type, User actor, Post targetPost, boolean revoked) {
        this.type = type;
        this.actor = actor;
        this.targetPost = targetPost;
        this.revoked = revoked;
    }

    public ActivityType getType() { return type; }
    public User getActor() { return actor; }
    public boolean isRevoked() { return revoked; }

    // The person whose content was acted upon.
    public User getAuthor() { return targetPost.getAuthor(); }
}
