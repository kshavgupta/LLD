package StackOverflow.strategy;

import java.util.List;
import java.util.stream.Collectors;

import StackOverflow.entity.Question;
import StackOverflow.entity.Tag;

public class TagSearchStrategy implements SearchStrategy {
    private final Tag tag;

    public TagSearchStrategy(Tag tag) {
        this.tag = tag;
    }

    @Override
    public List<Question> filter(List<Question> questions) {
        // contains() works only because Tag overrides equals/hashCode.
        return questions.stream()
                .filter(q -> q.getTags().contains(tag))
                .collect(Collectors.toList());
    }
}
