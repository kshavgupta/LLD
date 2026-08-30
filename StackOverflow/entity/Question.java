package StackOverflow.entity;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

public class Question extends Post {
    private final String title;
    private final Set<Tag> tags;
    private final List<Answer> answers = new CopyOnWriteArrayList<>();

    // volatile so readers outside the lock always see the latest value.
    // The check-then-set that assigns it is serialised by the service.
    private volatile Answer acceptedAnswer;

    public Question(String title, String body, User author, Set<Tag> tags) {
        super(body, author);
        this.title = title;
        // Defensive copy: the caller's set can change after construction.
        this.tags = Collections.unmodifiableSet(new LinkedHashSet<>(tags));
    }

    public String getTitle() { return title; }
    public Set<Tag> getTags() { return tags; }
    public List<Answer> getAnswers() { return Collections.unmodifiableList(answers); }
    public Answer getAcceptedAnswer() { return acceptedAnswer; }

    public void addAnswer(Answer answer) { answers.add(answer); }

    public void setAcceptedAnswer(Answer answer) { this.acceptedAnswer = answer; }
}
