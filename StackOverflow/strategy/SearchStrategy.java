package StackOverflow.strategy;

import java.util.List;

import StackOverflow.entity.Question;

// ONE filter step. Strategies compose: the service pipes the output of
// each into the next, so "by Bob AND tagged java AND mentioning pattern"
// is just three strategies in a list.
//
// Because every strategy takes and returns List<Question>, adding a new
// search dimension means adding a class here and editing nothing else.
public interface SearchStrategy {
    List<Question> filter(List<Question> questions);
}
