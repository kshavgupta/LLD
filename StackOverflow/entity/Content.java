package StackOverflow.entity;

import java.util.UUID;

// Anything a user authors: Question, Answer, Comment.
public abstract class Content {
    protected final String id;
    protected final String body;
    protected final User author;

    protected Content(String body, User author) {
        this.id = UUID.randomUUID().toString();
        this.body = body;
        this.author = author;
    }

    public String getId() { return id; }
    public String getBody() { return body; }
    public User getAuthor() { return author; }
}
