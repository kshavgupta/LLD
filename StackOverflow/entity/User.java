package StackOverflow.entity;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

// User: id, reputationScore
public class User {
    private final String id;
    private final String name;
    private final AtomicInteger reputation;
    
    public User(String name) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.reputation = new AtomicInteger(0);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getReputation() { return reputation.get(); }

    public void addReputation(int delta) { reputation.addAndGet(delta); }
}
