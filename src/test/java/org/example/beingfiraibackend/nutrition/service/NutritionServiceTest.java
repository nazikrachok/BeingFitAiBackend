
package org.example.beingfiraibackend.nutrition.service;

import org.example.beingfiraibackend.identity.entity.User;
import org.example.beingfiraibackend.identity.repository.UserRepository;
import org.example.beingfiraibackend.nutrition.entity.Food;
import org.example.beingfiraibackend.nutrition.entity.Meal;
import org.example.beingfiraibackend.nutrition.entity.MealItem;
import org.example.beingfiraibackend.nutrition.entity.MealType;
import org.example.beingfiraibackend.nutrition.models.request.MealRequest;
import org.example.beingfiraibackend.nutrition.models.response.MealResponse;
import org.example.beingfiraibackend.nutrition.repository.FoodRepository;
import org.example.beingfiraibackend.nutrition.repository.MealItemRepository;
import org.example.beingfiraibackend.nutrition.repository.MealRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NutritionServiceTest {

    @Mock
    private MealRepository mealRepository;

    @Mock
    private FoodRepository foodRepository;

    @Mock
    private MealItemRepository mealItemRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private NutritionService nutritionService;

    @Test
    void contextLoads() {
    }

    @Test
    void createMeal_shouldSaveMeal() {
        Long userId = 1L;
        User user = new User();
        MealRequest request = new MealRequest();

        request.setUserId(userId);
        request.setMealType(MealType.BREAKFAST);
        request.setMealDate(LocalDateTime.now());
        request.setDescription("Breakfast");

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        nutritionService.createMeal(request);

        ArgumentCaptor<Meal> captor = ArgumentCaptor.forClass(Meal.class);
        verify(mealRepository).save(captor.capture());

        Meal savedMeal = captor.getValue();

        assertSame(user, savedMeal.getUser());
        assertEquals(MealType.BREAKFAST, savedMeal.getMealType());
        assertEquals("Breakfast", savedMeal.getDescription());
    }

    @Test
    void createMeal_shouldThrowWhenUserNotFound() {
        Long userId = 1L;
        MealRequest request = new MealRequest();
        request.setUserId(userId);

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(
                NoSuchElementException.class,
                () -> nutritionService.createMeal(request)
        );

        verify(mealRepository, never()).save(any(Meal.class));
    }

    @Test
    void getAllMeals_shouldReturnMealResponses() {
        User user = new User();
        Meal meal = new Meal();
        meal.setUser(user);
        meal.setMealType(MealType.BREAKFAST);

        when(mealRepository.findAll()).thenReturn(List.of(meal));

        List<MealResponse> result = nutritionService.getAllMeals();

        assertEquals(1, result.size());
        assertEquals(MealType.BREAKFAST, result.get(0).mealType());
    }

    @Test
    void getMealById_shouldReturnMealWhenFound() {
        Long mealId = 1L;
        Long userId = 2L;

        User user = new User();
        Meal meal = new Meal();
        meal.setUser(user);
        meal.setMealType(MealType.BREAKFAST);

        when(mealRepository.findByIdAndUser_Id(mealId, userId))
                .thenReturn(Optional.of(meal));

        MealResponse result = nutritionService.getMealById(mealId, userId);

        assertNotNull(result);
        assertEquals(MealType.BREAKFAST, result.mealType());

        verify(mealRepository).findByIdAndUser_Id(mealId, userId);
    }

    @Test
    void getMealById_shouldThrowWhenMealNotFound() {
        Long mealId = 1L;
        Long userId = 2L;

        when(mealRepository.findByIdAndUser_Id(mealId, userId))
                .thenReturn(Optional.empty());

        assertThrows(
                NoSuchElementException.class,
                () -> nutritionService.getMealById(mealId, userId)
        );
    }

    @Test
    void updateMeal_shouldUpdateExistingMeal() {
        Long mealId = 1L;
        Long userId = 2L;

        Meal meal = new Meal();
        meal.setMealType(MealType.BREAKFAST);
        meal.setDescription("Old description");

        MealRequest request = new MealRequest();
        request.setUserId(userId);
        request.setMealType(MealType.LUNCH);
        request.setDescription("Updated description");

        when(mealRepository.findByIdAndUser_Id(mealId, userId))
                .thenReturn(Optional.of(meal));

        nutritionService.updateMeal(mealId, request);

        assertEquals(MealType.LUNCH, meal.getMealType());
        assertEquals("Updated description", meal.getDescription());

        verify(mealRepository).save(meal);
    }

    @Test
    void updateMeal_shouldThrowWhenMealNotFound() {
        Long mealId = 1L;
        Long userId = 2L;

        MealRequest request = new MealRequest();
        request.setUserId(userId);

        when(mealRepository.findByIdAndUser_Id(mealId, userId))
                .thenReturn(Optional.empty());

        assertThrows(
                NoSuchElementException.class,
                () -> nutritionService.updateMeal(mealId, request)
        );

        verify(mealRepository, never()).save(any(Meal.class));
    }

    @Test
    void deleteMeal_shouldDeleteExistingMeal() {
        Long mealId = 1L;
        Meal meal = new Meal();

        when(mealRepository.findById(mealId)).thenReturn(Optional.of(meal));

        nutritionService.deleteMeal(mealId);

        verify(mealRepository).delete(meal);
    }

    @Test
    void deleteMeal_shouldThrowWhenMealNotFound() {
        Long mealId = 1L;

        when(mealRepository.findById(mealId)).thenReturn(Optional.empty());

        assertThrows(
                NoSuchElementException.class,
                () -> nutritionService.deleteMeal(mealId)
        );

        verify(mealRepository, never()).delete(any(Meal.class));
    }

    @Test
    void addFood_shouldSaveMealItem() {
        Long mealId = 1L;
        Long foodId = 2L;
        BigDecimal quantity = new BigDecimal("150.00");

        Meal meal = new Meal();
        Food food = new Food();

        when(mealRepository.findById(mealId)).thenReturn(Optional.of(meal));
        when(foodRepository.findById(foodId)).thenReturn(Optional.of(food));

        nutritionService.addFood(mealId, foodId, quantity);

        ArgumentCaptor<MealItem> captor = ArgumentCaptor.forClass(MealItem.class);
        verify(mealItemRepository).save(captor.capture());

        MealItem savedItem = captor.getValue();

        assertSame(meal, savedItem.getMeal());
        assertSame(food, savedItem.getFood());
        assertEquals(quantity, savedItem.getQuantityGrams());
    }

    @Test
    void addFood_shouldThrowWhenMealNotFound() {
        Long mealId = 1L;
        Long foodId = 2L;

        when(mealRepository.findById(mealId)).thenReturn(Optional.empty());

        assertThrows(
                NoSuchElementException.class,
                () -> nutritionService.addFood(
                        mealId, foodId, new BigDecimal("100")
                )
        );

        verify(mealItemRepository, never()).save(any(MealItem.class));
    }

    @Test
    void addFood_shouldThrowWhenFoodNotFound() {
        Long mealId = 1L;
        Long foodId = 2L;

        when(mealRepository.findById(mealId))
                .thenReturn(Optional.of(new Meal()));

        when(foodRepository.findById(foodId))
                .thenReturn(Optional.empty());

        assertThrows(
                NoSuchElementException.class,
                () -> nutritionService.addFood(
                        mealId, foodId, new BigDecimal("100")
                )
        );

        verify(mealItemRepository, never()).save(any(MealItem.class));
    }

    @Test
    void addFood_shouldThrowWhenQuantityIsZeroOrNegative() {
        Long mealId = 1L;
        Long foodId = 2L;

        when(mealRepository.findById(mealId))
                .thenReturn(Optional.of(new Meal()));

        when(foodRepository.findById(foodId))
                .thenReturn(Optional.of(new Food()));

        assertThrows(
                IllegalArgumentException.class,
                () -> nutritionService.addFood(
                        mealId, foodId, BigDecimal.ZERO
                )
        );

        verify(mealItemRepository, never()).save(any(MealItem.class));
    }
}
