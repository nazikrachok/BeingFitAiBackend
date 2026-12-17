package org.example.beingfiraibackend.fitness.repository;

import org.example.beingfiraibackend.fitness.entity.MealLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MealLogRepository extends JpaRepository<MealLog, Long> {
    List<MealLog> findAllByUser_IdAndLoggedAtBetweenOrderByLoggedAtDesc(
            Long userId,
            LocalDateTime start,
            LocalDateTime end
    );

    List<MealLog> findAllByUser_IdOrderByLoggedAtDesc(Long userId);
}
