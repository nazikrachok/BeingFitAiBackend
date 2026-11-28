package org.example.beingfiraibackend.nutrition.repository;

import org.example.beingfiraibackend.nutrition.entity.Food;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FoodRepository extends JpaRepository<Food,Long> {
}
