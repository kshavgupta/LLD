package StackOverflow.entity;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import StackOverflow.enums.VoteType;

// Content that can be voted on and commented on: Question and Answer.
// Comment is NOT a Post - it cannot be voted on, so giving it
// applyVote()/getScore() would be a Liskov violation.
//
// THREAD SAFETY: the collections below are concurrent, so single
// operations are safe on their own. Multi-step operations that must be
// atomic (read the old vote, replace it, publish both events) are
// serialised by the service, which locks on this Post.
public abstract class Post extends Content {

    // Keyed by userId, and the single source of truth for votes.
    // Storing WHO voted (not just a count) is what makes voting
    // idempotent and lets a vote be changed.
    private final Map<String, VoteType> voters = new ConcurrentHashMap<>();

    // Copy-on-write: comments are read far more often than added.
    private final List<Comment> comments = new CopyOnWriteArrayList<>();

    protected Post(String body, User author) {
        super(body, author);
    }

    // Unmodifiable so a caller cannot mutate our state behind our back.
    public List<Comment> getComments() { return Collections.unmodifiableList(comments); }

    public void addComment(Comment comment) { comments.add(comment); }

    public VoteType getVoteBy(User voter) { return voters.get(voter.getId()); }

    public void applyVote(User voter, VoteType type) {
        voters.put(voter.getId(), type);
    }

    // Derived from the voter map, so it can never drift out of sync with
    // the votes behind it. Reading concurrently with a vote gives a
    // weakly-consistent snapshot - never a corrupt or double-counted one.
    public int getScore() {
        int score = 0;
        for (VoteType vote : voters.values()) {
            score += (vote == VoteType.UPVOTE) ? 1 : -1;
        }
        return score;
    }
}
