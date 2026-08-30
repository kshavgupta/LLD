package StackOverflow;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

import StackOverflow.entity.*;
import StackOverflow.enums.VoteType;
import StackOverflow.observer.ActivityPublisher;
import StackOverflow.strategy.*;

public class Main {

    private static User alice, bob, carol;

    public static void main(String[] args) throws Exception {

        // COMPOSITION ROOT: the only place that knows every concrete class.
        // Adding notifications or badges later = one more register() line,
        // with no change to StackOverflowService.
        ActivityPublisher publisher = new ActivityPublisher();
        publisher.register(new ReputationManager());
        StackOverflowService service = new StackOverflowService(publisher);

        // --- User management ------------------------------------------
        alice = service.createUser("Alice");
        bob = service.createUser("Bob");
        carol = service.createUser("Carol");

        // --- Questions with tags --------------------------------------
        Set<Tag> tags = new HashSet<>(Arrays.asList(new Tag("java"), new Tag("collections")));
        Question q = service.postQuestion(alice.getId(),
                "Why is my HashMap losing entries?",
                "I mutate the key objects after inserting them.", tags);
        System.out.println("Question by " + q.getAuthor().getName() + " tagged " + q.getTags());

        // A second question, so search has something to discriminate between.
        service.postQuestion(bob.getId(),
                "When should I use the Observer pattern?",
                "Trying to decouple reputation updates from voting.",
                new HashSet<>(Arrays.asList(new Tag("java"), new Tag("design-patterns"))));

        // --- Multiple answers -----------------------------------------
        Answer a1 = service.postAnswer(bob.getId(), q.getId(), "Use a different map.");
        Answer a2 = service.postAnswer(carol.getId(), q.getId(),
                "Mutating a key changes its hashCode, so the bucket lookup fails.");
        System.out.println("Answers on the question: " + q.getAnswers().size());

        // --- Comments on a question AND on an answer ------------------
        service.addComment(carol.getId(), q.getId(), "Can you share the key class?");
        service.addComment(alice.getId(), a2.getId(), "That was exactly it, thanks!");
        System.out.printf("Comments -> question=%d  answer=%d%n",
                q.getComments().size(), a2.getComments().size());
        report("after posting (no votes yet)", q, a1, a2);

        // --- Voting ----------------------------------------------------
        service.vote(carol.getId(), q.getId(), VoteType.UPVOTE);
        report("Carol upvotes the question (Alice +10)", q, a1, a2);

        service.vote(carol.getId(), q.getId(), VoteType.UPVOTE);
        report("Carol upvotes AGAIN - idempotent no-op", q, a1, a2);

        service.vote(bob.getId(), a2.getId(), VoteType.UPVOTE);
        service.vote(alice.getId(), a1.getId(), VoteType.DOWNVOTE);
        report("Bob upvotes a2 (Carol +10); Alice downvotes a1 (Bob -2, Alice -1)", q, a1, a2);

        service.vote(carol.getId(), q.getId(), VoteType.DOWNVOTE);
        report("Carol SWITCHES to downvote - revokes the +10, applies -2", q, a1, a2);

        // --- Accepted answer ------------------------------------------
        service.acceptAnswer(alice.getId(), a2.getId());
        report("Alice accepts a2 (Carol +15, Alice +2)", q, a1, a2);
        System.out.println("Accepted answer is a2? " + (q.getAcceptedAnswer() == a2)
                + ", a2.isAccepted()=" + a2.isAccepted());

        // --- Search: composable filter strategies ----------------------
        System.out.println("\nSearch:");
        show("keyword 'observer'", service.searchQuestions(
                Arrays.<SearchStrategy>asList(new KeywordSearchStrategy("observer"))));
        show("tag 'java'", service.searchQuestions(
                Arrays.<SearchStrategy>asList(new TagSearchStrategy(new Tag("java")))));
        show("author Alice", service.searchQuestions(
                Arrays.<SearchStrategy>asList(new AuthorSearchStrategy(alice))));
        show("tag 'java' AND author Bob AND keyword 'pattern'", service.searchQuestions(
                Arrays.asList(
                        new TagSearchStrategy(new Tag("java")),
                        new AuthorSearchStrategy(bob),
                        new KeywordSearchStrategy("pattern"))));

        // --- Invariants ------------------------------------------------
        System.out.println();
        reject("Alice votes on her own question",
                () -> service.vote(alice.getId(), q.getId(), VoteType.UPVOTE));
        reject("Bob accepts an answer on Alice's question",
                () -> service.acceptAnswer(bob.getId(), a1.getId()));
        reject("Alice accepts a second answer",
                () -> service.acceptAnswer(alice.getId(), a1.getId()));
        reject("Unknown user comments",
                () -> service.addComment("nope", q.getId(), "hi"));

        concurrencyCheck();
    }

    // ---- concurrency ---------------------------------------------------

    private static final int VOTERS = 50;

    private static void concurrencyCheck() throws Exception {
        System.out.println("\nConcurrency (" + VOTERS + " threads hammering one post):");

        ActivityPublisher publisher = new ActivityPublisher();
        publisher.register(new ReputationManager());
        StackOverflowService service = new StackOverflowService(publisher);

        User author = service.createUser("Author");
        Question q = service.postQuestion(author.getId(), "Contended", "body",
                new HashSet<>(Arrays.asList(new Tag("java"))));

        List<User> voters = new ArrayList<>();
        for (int i = 0; i < VOTERS; i++) {
            voters.add(service.createUser("voter" + i));
        }

        // All upvote at once.
        inParallel(voters, 1, u -> service.vote(u.getId(), q.getId(), VoteType.UPVOTE));
        check("all upvote once -> score", q.getScore(), VOTERS);
        check("                -> author reputation", author.getReputation(), VOTERS * 10);

        // Each voter re-sends the SAME vote 20 more times, concurrently.
        // Idempotency must hold even when threads race on one voter's entry.
        inParallel(voters, 20, u -> service.vote(u.getId(), q.getId(), VoteType.UPVOTE));
        check("+1000 duplicate upvotes -> score", q.getScore(), VOTERS);
        check("                        -> author reputation", author.getReputation(), VOTERS * 10);

        // Everyone flips to a downvote at once: revoke +10, then apply -2.
        inParallel(voters, 1, u -> service.vote(u.getId(), q.getId(), VoteType.DOWNVOTE));
        check("all switch to downvote -> score", q.getScore(), -VOTERS);
        check("                       -> author reputation", author.getReputation(), VOTERS * -2);
        check("                       -> each voter reputation", voters.get(0).getReputation(), -1);

        // Ten threads race to accept a different answer. Exactly one wins.
        List<Answer> candidates = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            candidates.add(service.postAnswer(voters.get(i).getId(), q.getId(), "answer " + i));
        }
        AtomicInteger won = new AtomicInteger();
        inParallel(candidates, 1, ans -> {
            try {
                service.acceptAnswer(author.getId(), ans.getId());
                won.incrementAndGet();
            } catch (IllegalStateException ignored) {
                // another thread accepted first
            }
        });
        check("10 threads race to accept -> winners", won.get(), 1);
    }

    // Fires every task simultaneously via a start latch, to maximise contention.
    private static <T> void inParallel(List<T> items, int repeat, Consumer<T> action) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(16);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        for (T item : items) {
            for (int i = 0; i < repeat; i++) {
                futures.add(pool.submit(() -> {
                    start.await();
                    action.accept(item);
                    return null;
                }));
            }
        }
        start.countDown();
        for (Future<?> f : futures) {
            f.get();
        }
        pool.shutdown();
    }

    private static void check(String label, int actual, int expected) {
        System.out.printf("  %-42s %6d  expected %6d   %s%n",
                label, actual, expected, actual == expected ? "OK" : "*** MISMATCH ***");
    }

    private static void report(String step, Question q, Answer a1, Answer a2) {
        System.out.printf("%n%s%n  scores     q=%d a1=%d a2=%d%n  reputation Alice=%d Bob=%d Carol=%d%n",
                step, q.getScore(), a1.getScore(), a2.getScore(),
                alice.getReputation(), bob.getReputation(), carol.getReputation());
    }

    private static void show(String label, List<Question> results) {
        System.out.println("  " + label + ":");
        for (Question q : results) {
            System.out.println("     - " + q.getTitle());
        }
    }

    private static void reject(String label, Runnable action) {
        try {
            action.run();
            System.out.println("  " + label + " -> NOT REJECTED (bug!)");
        } catch (RuntimeException e) {
            System.out.println("  " + label + " -> rejected: " + e.getMessage());
        }
    }
}
