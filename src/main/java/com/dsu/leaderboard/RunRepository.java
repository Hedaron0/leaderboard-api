package com.dsu.leaderboard;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

// join fetch: level and owner come in the same select (no N+1)
public interface RunRepository extends JpaRepository<Run, Long> {

    // P5
    boolean existsByLevelId(Long levelId);

    // C4, C5, C6
    @Query("select r from Run r join fetch r.level join fetch r.owner where r.id = :id")
    Optional<Run> findWithLevelAndOwner(Long id);

    // C2: highest score first, if same score the faster run first
    @Query("select r from Run r join fetch r.level join fetch r.owner where r.level.id = :levelId "
            + "order by r.score desc, r.timeSeconds asc")
    List<Run> findLeaderboard(Long levelId);

    // C3: newest first
    @Query("select r from Run r join fetch r.level join fetch r.owner o "
            + "where o.username = :username order by r.createdAt desc, r.id desc")
    List<Run> findMine(String username);
}
