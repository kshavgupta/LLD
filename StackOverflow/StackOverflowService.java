package StackOverflow;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import StackOverflow.entity.*;
import StackOverflow.enums.ActivityType;
import StackOverflow.enums.VoteType;
import StackOverflow.observer.ActivityEvent;
import StackOverflow.observer.ActivityPublisher;
import StackOverflow.strategy.SearchStrategy;

// Orchestrates the use cases. It announces what happened and never does
// reputation arithmetic, so it has no idea ReputationManager exists.
public class StackOverflowService {

    private final Map<String, User> users = new ConcurrentHashMap<>();
    private final Map<String, Question> questions = new ConcurrentHashMap<>();
    private final Map<String, Answer> answers = new ConcurrentHashMap<>();

    private final ActivityPublisher publisher;

    public StackOverflowService(ActivityPublisher publisher) {
        this.publisher = publisher;
    }

    public User createUser(String name) {
        User user = new User(name);
        users.put(user.getId(), user);
        return user;
    }

    public Question postQuestion(String authorId, String title, String body, Set<Tag> tags) {
        Question question = new Question(title, body, requireUser(authorId), tags);
        questions.put(question.getId(), question);
        return question;
    }

    public Answer postAnswer(String authorId, String questionId, String body) {
        Question question = questions.get(questionId);
        if (question == null) {
            throw new IllegalArgumentException("Unknown question: " + questionId);
        }
        Answer answer = new Answer(body, question, requireUser(authorId));
        question.addAnswer(answer);
        answers.put(answer.getId(), answer);
        return answer;
    }

    // One method serves comments on questions AND answers, because both
    // are Posts - no QuestionComment / AnswerComment split needed.
    public Comment addComment(String authorId, String postId, String body) {
        Comment comment = new Comment(body, requireUser(authorId));
        requirePost(postId).addComment(comment);
        return comment;
    }

    public void vote(String voterId, String postId, VoteType newVote) {
        User voter = requireUser(voterId);
        Post post = requirePost(postId);

        if (post.getAuthor() == voter) {
            throw new IllegalArgumentException("Cannot vote on your own post");
        }

        // Read-modify-write plus the events it emits must be one atomic
        // step for THIS post. Two threads flipping the same user's vote
        // could otherwise both read the old value and double-count it.
        // The lock is per-post, so votes on different posts never contend.
        synchronized (post) {
            VoteType previous = post.getVoteBy(voter);
            if (previous == newVote) {
                return; // voting the same way twice changes nothing
            }
            post.applyVote(voter, newVote);

            // Changing a vote is TWO things happening: the old vote is
            // undone, then the new one applied. Publishing both keeps
            // every reputation number inside ReputationManager.
            if (previous != null) {
                publisher.publish(new ActivityEvent(activityFor(previous), voter, post, true));
            }
            publisher.publish(new ActivityEvent(activityFor(newVote), voter, post));
        }
    }

    public void acceptAnswer(String userId, String answerId) {
        User user = requireUser(userId);
        Answer answer = answers.get(answerId);
        if (answer == null) {
            throw new IllegalArgumentException("Unknown answer: " + answerId);
        }

        Question question = answer.getQuestion();
        if (question.getAuthor() != user) {
            throw new IllegalArgumentException("Only the question's author can accept an answer");
        }
        // Check-then-act: without the lock, two threads could both see
        // "no accepted answer yet" and both award +15.
        synchronized (question) {
            if (question.getAcceptedAnswer() != null) {
                throw new IllegalStateException("This question already has an accepted answer");
            }
            answer.markAccepted();
            question.setAcceptedAnswer(answer);
            publisher.publish(new ActivityEvent(ActivityType.ACCEPTED, user, answer));
        }
    }

    // Each strategy narrows the output of the previous one, so filters
    // combine with AND. Adding a new search dimension needs no change here.
    public List<Question> searchQuestions(List<SearchStrategy> strategies) {
        List<Question> results = new ArrayList<>(questions.values());
        for (SearchStrategy strategy : strategies) {
            results = strategy.filter(results);
        }
        return results;
    }

    private ActivityType activityFor(VoteType vote) {
        return vote == VoteType.UPVOTE ? ActivityType.UPVOTED : ActivityType.DOWNVOTED;
    }

    private User requireUser(String userId) {
        User user = users.get(userId);
        if (user == null) {
            throw new IllegalArgumentException("Unknown user: " + userId);
        }
        return user;
    }

    private Post requirePost(String postId) {
        Post post = questions.containsKey(postId) ? questions.get(postId) : answers.get(postId);
        if (post == null) {
            throw new IllegalArgumentException("Unknown post: " + postId);
        }
        return post;
    }
}
