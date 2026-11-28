package org.example.beingfiraibackend.nutrition.repository;

import org.example.beingfiraibackend.nutrition.entity.Meal;
import org.example.beingfiraibackend.nutrition.models.response.MealResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MealRepository extends JpaRepository<Meal,Long> {
    Optional<Meal> findByIdAndUser_Id(Long mealId, Long userId);

    List<Meal> findAllByUser_Id(Long userId);
}
