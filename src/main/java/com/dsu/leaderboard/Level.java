package com.dsu.leaderboard;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

// parent: the admin manages levels
@Entity
public class Level {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @Column(name = "max_score")
    private int maxScore;
    @Column(name = "is_open")
    private boolean open;    // false = closed, no new runs (rule A)

    // JPA needs an empty constructor
    protected Level() { }

    public Level(String name, int maxScore, boolean open) {
        this.name = name;
        this.maxScore = maxScore;
        this.open = open;
    }

    // no save() needed, dirty checking does the update
    public void update(String name, int maxScore, boolean open) {
        this.name = name;
        this.maxScore = maxScore;
        this.open = open;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public int getMaxScore() { return maxScore; }
    public boolean isOpen() { return open; }
}
