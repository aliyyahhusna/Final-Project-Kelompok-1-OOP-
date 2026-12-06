package com.kelompok13.doodlequest.backend.score;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScoreRepository extends JpaRepository<Score, Long> {

    List<Score> findAllByUser_IdOrderByScoreDesc(Long userId);

    List<Score> findTop10ByOrderByScoreDesc();

    List<Score> findAllByOrderByScoreDesc();

    @Query("""
            SELECT s FROM Score s
            WHERE NOT EXISTS (
                SELECT s2 FROM Score s2
                WHERE s2.user.id = s.user.id
                AND (
                    s2.score > s.score
                    OR (s2.score = s.score AND s2.id < s.id)
                )
            )
            ORDER BY s.score DESC, s.id ASC
            """)
    List<Score> findLeaderboard(Pageable pageable);
}