package com.dsu.leaderboard;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

// Spring makes the SQL from the method names
public interface LevelRepository extends JpaRepository<Level, Long> {

    List<Level> findAllByOrderById();

    List<Level> findByOpenOrderById(boolean open);

    boolean existsByName(String name);

    // for P4, its own name is ok
    boolean existsByNameAndIdNot(String name, Long id);
}
