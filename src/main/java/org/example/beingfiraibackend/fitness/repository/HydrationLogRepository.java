package org.example.beingfiraibackend.fitness.repository;

import org.example.beingfiraibackend.fitness.entity.HydrationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface HydrationLogRepository extends JpaRepository<HydrationLog, Long> {
    List<HydrationLog> findAllByUser_IdAndLoggedAtBetween(
            Long userId,
            LocalDateTime start,
            LocalDateTime end
    );
}
