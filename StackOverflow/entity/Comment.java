package StackOverflow.entity;

// Extends Content, not Post: a comment is authored text but cannot be
// voted on. Inherit for shared behaviour, not merely shared fields.
public class Comment extends Content {
    public Comment(String body, User author) {
        super(body, author);
    }
}
