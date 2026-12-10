package com.dsu.leaderboard;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

// child: one play of a level
@Entity
public class Run {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // many runs -> one level
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "level_id")
    private Level level;

    // set from the token, not from the body
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id")
    private AppUser owner;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
    private int score;
    @Column(name = "time_seconds")
    private int timeSeconds;

    // JPA needs an empty constructor
    protected Run() { }

    // the server sets createdAt, not the client
    public Run(Level level, AppUser owner, int score, int timeSeconds) {
        this.level = level;
        this.owner = owner;
        this.score = score;
        this.timeSeconds = timeSeconds;
        this.createdAt = LocalDateTime.now();
    }

    // used by rule C
    public boolean isOwnedBy(String username) {
        return owner.getUsername().equals(username);
    }

    // C5: level does not change
    public void change(int score, int timeSeconds) {
        this.score = score;
        this.timeSeconds = timeSeconds;
    }

    public Long getId() { return id; }
    public Level getLevel() { return level; }
    public AppUser getOwner() { return owner; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public int getScore() { return score; }
    public int getTimeSeconds() { return timeSeconds; }
}
