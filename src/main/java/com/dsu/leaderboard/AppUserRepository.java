package com.dsu.leaderboard;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

// Spring makes the SQL from the method names
public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);
}
