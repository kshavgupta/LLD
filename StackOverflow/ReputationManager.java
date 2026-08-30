package StackOverflow;

import java.util.EnumMap;
import java.util.Map;

import StackOverflow.entity.User;
import StackOverflow.enums.ActivityType;
import StackOverflow.observer.ActivityEvent;
import StackOverflow.observer.ActivityListener;

// The ONLY place that knows what any activity is worth. The service
// publishes what happened; this decides what it earns or costs.
// Adding a rule = one line below, nothing else changes.
public class ReputationManager implements ActivityListener {

    // One action can pay the content's author and the actor differently.
    private static final class Rule {
        final int authorDelta;
        final int actorDelta;

        Rule(int authorDelta, int actorDelta) {
            this.authorDelta = authorDelta;
            this.actorDelta = actorDelta;
        }
    }

    private final Map<ActivityType, Rule> rules = new EnumMap<>(ActivityType.class);

    public ReputationManager() {
        //                                        author, actor
        rules.put(ActivityType.UPVOTED,   new Rule( 10,0));
        rules.put(ActivityType.DOWNVOTED, new Rule(-2,-1));
        rules.put(ActivityType.ACCEPTED,  new Rule( 15,2)); // the accepter earns
    }

    @Override
    public void onActivity(ActivityEvent event) {
        Rule rule = rules.get(event.getType());
        if (rule == null) {
            return;
        }

        // Undoing an action is worth exactly the negative of doing it.
        // Computing the inverse means it can never drift from the rule
        // it undoes.
        int sign = event.isRevoked() ? -1 : 1;

        award(event.getAuthor(), sign * rule.authorDelta);
        if (event.getActor() != event.getAuthor()) {
            award(event.getActor(), sign * rule.actorDelta);
        }
    }

    private void award(User user, int delta) {
        if (delta != 0) {
            user.addReputation(delta);
        }
    }
}
