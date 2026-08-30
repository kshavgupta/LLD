package StackOverflow.entity;

public class Answer extends Post {
    private final Question question;

    // volatile: set under the question's lock, read without it.
    private volatile boolean accepted = false;

    public Answer(String body, Question question, User author) {
        super(body, author);
        this.question = question;
    }

    public Question getQuestion() { return question; }
    public boolean isAccepted() { return accepted; }

    public void markAccepted() { this.accepted = true; }
}
