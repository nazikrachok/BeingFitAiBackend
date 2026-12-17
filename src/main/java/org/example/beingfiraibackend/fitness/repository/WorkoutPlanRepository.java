package org.example.beingfiraibackend.fitness.repository;

import org.example.beingfiraibackend.fitness.entity.WorkoutPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface WorkoutPlanRepository extends JpaRepository<WorkoutPlan, Long> {
    List<WorkoutPlan> findAllByUser_IdAndScheduledDate(Long userId, LocalDate scheduledDate);

    List<WorkoutPlan> findAllByUser_IdOrderByScheduledDateDesc(Long userId);
}
