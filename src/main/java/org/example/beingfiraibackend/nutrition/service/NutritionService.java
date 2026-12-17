
package org.example.beingfiraibackend.nutrition.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.beingfiraibackend.identity.entity.User;
import org.example.beingfiraibackend.identity.repository.UserRepository;
import org.example.beingfiraibackend.nutrition.entity.Food;
import org.example.beingfiraibackend.nutrition.entity.Meal;
import org.example.beingfiraibackend.nutrition.entity.MealItem;
import org.example.beingfiraibackend.nutrition.models.request.MealRequest;
import org.example.beingfiraibackend.nutrition.models.response.FoodResponse;
import org.example.beingfiraibackend.nutrition.models.response.MealItemResponse;
import org.example.beingfiraibackend.nutrition.models.response.MealResponse;
import org.example.beingfiraibackend.nutrition.repository.FoodRepository;
import org.example.beingfiraibackend.nutrition.repository.MealItemRepository;
import org.example.beingfiraibackend.nutrition.repository.MealRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class NutritionService {

    private final MealRepository mealRepository;
    private final FoodRepository foodRepository;
    private final MealItemRepository mealItemRepository;
    private final UserRepository userRepository;

    public List<MealResponse> getAllMeals() {
        return mealRepository.findAll()
                .stream()
                .map(meal -> new MealResponse(
                        meal.getId(),
                        meal.getUser().getId(),
                        meal.getMealType(),
                        meal.getMealDate(),
                        meal.getDescription(),
                        meal.getCreatedAt(),
                        meal.getUpdatedAt()
                ))
                .toList();
    }

    public List<FoodResponse> getAllFoods() {
        return foodRepository.findAll()
                .stream()
                .map(food -> new FoodResponse(
                        food.getId(),
                        food.getName(),
                        food.getBrand(),
                        food.getCaloriesPer100g(),
                        food.getProteinPer100g(),
                        food.getFatPer100g(),
                        food.getCarbsPer100g(),
                        food.getCreatedAt()
                ))
                .toList();
    }

    public List<MealItemResponse> getAllMealItems() {
        return mealItemRepository.findAll()
                .stream()
                .map(mealItem -> new MealItemResponse(
                        mealItem.getId(),
                        mealItem.getMeal().getId(),
                        mealItem.getFood().getId(),
                        mealItem.getFood().getName(),
                        mealItem.getQuantityGrams()
                ))
                .toList();
    }

    public MealResponse getMealById(Long mealId, Long userId) {
        Meal meal = mealRepository.findByIdAndUser_Id(mealId, userId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Meal not found with id: " + mealId
                ));

        return new MealResponse(
                meal.getId(),
                meal.getUser().getId(),
                meal.getMealType(),
                meal.getMealDate(),
                meal.getDescription(),
                meal.getCreatedAt(),
                meal.getUpdatedAt()
        );
    }

    public void createMeal(MealRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new NoSuchElementException(
                        "User not found with id: " + request.getUserId()
                ));

        Meal meal = new Meal();
        meal.setUser(user);
        meal.setMealType(request.getMealType());
        meal.setMealDate(request.getMealDate());

        if (request.getDescription() != null
                && !request.getDescription().isBlank()) {
            meal.setDescription(request.getDescription());
        }

        mealRepository.save(meal);
    }

    @Transactional
    public void updateMeal(Long mealId, MealRequest request) {
        Meal meal = mealRepository.findByIdAndUser_Id(
                        mealId,
                        request.getUserId()
                )
                .orElseThrow(() -> new NoSuchElementException(
                        "Meal not found with id: " + mealId
                ));

        if (request.getMealType() != null) {
            meal.setMealType(request.getMealType());
        }

        if (request.getMealDate() != null) {
            meal.setMealDate(request.getMealDate());
        }

        if (request.getDescription() != null) {
            meal.setDescription(request.getDescription().isBlank()
                    ? null
                    : request.getDescription());
        }

        mealRepository.save(meal);
    }

    public void deleteMeal(Long mealId) {
        Meal meal = mealRepository.findById(mealId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Meal not found with id: " + mealId
                ));

        mealRepository.delete(meal);
    }

    public void addFood(
            Long mealId,
            Long foodId,
            BigDecimal quantityGrams
    ) {
        Meal meal = mealRepository.findById(mealId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Meal not found with id: " + mealId
                ));

        Food food = foodRepository.findById(foodId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Food not found with id: " + foodId
                ));

        if (quantityGrams == null
                || quantityGrams.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        MealItem mealItem = new MealItem();
        mealItem.setMeal(meal);
        mealItem.setFood(food);
        mealItem.setQuantityGrams(quantityGrams);

        mealItemRepository.save(mealItem);
    }
}
