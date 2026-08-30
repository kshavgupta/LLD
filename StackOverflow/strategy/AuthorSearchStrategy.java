package StackOverflow.strategy;

import java.util.List;
import java.util.stream.Collectors;

import StackOverflow.entity.Question;
import StackOverflow.entity.User;

public class AuthorSearchStrategy implements SearchStrategy {
    private final User author;

    public AuthorSearchStrategy(User author) {
        this.author = author;
    }

    @Override
    public List<Question> filter(List<Question> questions) {
        return questions.stream()
                .filter(q -> q.getAuthor() == author)
                .collect(Collectors.toList());
    }
}
