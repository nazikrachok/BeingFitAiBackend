package org.example.beingfiraibackend.nutrition.repository;

import org.example.beingfiraibackend.nutrition.entity.MealItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MealItemRepository extends JpaRepository<MealItem,Long> {
}
