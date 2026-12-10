package org.example.beingfiraibackend.fitness.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.beingfiraibackend.fitness.entity.AiChatMessage;
import org.example.beingfiraibackend.fitness.entity.WorkoutExercise;
import org.example.beingfiraibackend.fitness.entity.WorkoutPlan;
import org.example.beingfiraibackend.fitness.entity.WorkoutStatus;
import org.example.beingfiraibackend.fitness.models.request.TrainerChatRequest;
import org.example.beingfiraibackend.fitness.models.response.TrainerChatResponse;
import org.example.beingfiraibackend.fitness.models.response.TrainerPlanResponse;
import org.example.beingfiraibackend.fitness.models.response.WorkoutExerciseResponse;
import org.example.beingfiraibackend.fitness.repository.AiChatMessageRepository;
import org.example.beingfiraibackend.fitness.repository.WorkoutPlanRepository;
import org.example.beingfiraibackend.identity.entity.User;
import org.example.beingfiraibackend.identity.service.UserService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TrainerService {

    private final WorkoutPlanRepository workoutPlanRepository;
    private final AiChatMessageRepository aiChatMessageRepository;
    private final UserService userService;
    private final AiAssistantService aiAssistantService;

    @Transactional
    public TrainerPlanResponse getTodayPlan(String email) {
        User user = userService.getByEmail(email);
        WorkoutPlan plan = findOrCreateTodayPlan(user);
        return toPlanResponse(plan);
    }

    @Transactional
    public TrainerPlanResponse startTodayPlan(String email) {
        User user = userService.getByEmail(email);
        WorkoutPlan plan = findOrCreateTodayPlan(user);

        if (plan.getStatus() == WorkoutStatus.PLANNED) {
            plan.setStatus(WorkoutStatus.IN_PROGRESS);
        } else if (plan.getStatus() == WorkoutStatus.IN_PROGRESS) {
            plan.setStatus(WorkoutStatus.COMPLETED);
        }

        WorkoutPlan saved = workoutPlanRepository.save(plan);
        return toPlanResponse(saved);
    }

    @Transactional
    public TrainerChatResponse chat(String email, TrainerChatRequest request) {
        User user = userService.getByEmail(email);
        String userText = request.message().trim();

        WorkoutPlan todayPlan = workoutPlanRepository
                .findAllByUser_IdAndScheduledDate(user.getId(), LocalDate.now())
                .stream()
                .findFirst()
                .orElse(null);

        AiChatMessage userMsg = new AiChatMessage();
        userMsg.setUser(user);
        userMsg.setRole("user");
        userMsg.setContent(userText);
        aiChatMessageRepository.save(userMsg);

        String reply = aiAssistantService.generateTrainerReply(userText, user, todayPlan);

        AiChatMessage assistantMsg = new AiChatMessage();
        assistantMsg.setUser(user);
        assistantMsg.setRole("assistant");
        assistantMsg.setContent(reply);
        aiChatMessageRepository.save(assistantMsg);

        return new TrainerChatResponse(reply);
    }

    private WorkoutPlan findOrCreateTodayPlan(User user) {
        return workoutPlanRepository.findAllByUser_IdAndScheduledDate(user.getId(), LocalDate.now())
                .stream()
                .findFirst()
                .orElseGet(() -> createDefaultTodayPlan(user));
    }

    private WorkoutPlan createDefaultTodayPlan(User user) {
        WorkoutPlan plan = new WorkoutPlan();
        plan.setUser(user);
        plan.setScheduledDate(LocalDate.now());
        plan.setType("Upper body");
        plan.setDurationMinutes(40);
        plan.setStatus(WorkoutStatus.PLANNED);
        plan.setAiTip("Keep your core engaged and rest 60-90 seconds between sets.");

        plan.getExercises().addAll(List.of(
                createExercise(plan, "Push-ups", "3 x 12", 1),
                createExercise(plan, "Dumbbell Rows", "3 x 10", 2),
                createExercise(plan, "Overhead Shoulder Press", "3 x 10", 3),
                createExercise(plan, "Plank Hold", "3 x 45s", 4)
        ));

        return workoutPlanRepository.save(plan);
    }

    private WorkoutExercise createExercise(WorkoutPlan plan, String name, String reps, int sortOrder) {
        WorkoutExercise exercise = new WorkoutExercise();
        exercise.setWorkoutPlan(plan);
        exercise.setName(name);
        exercise.setReps(reps);
        exercise.setSortOrder(sortOrder);
        return exercise;
    }

    private TrainerPlanResponse toPlanResponse(WorkoutPlan plan) {
        List<WorkoutExerciseResponse> exercises = plan.getExercises().stream()
                .map(exercise -> new WorkoutExerciseResponse(exercise.getName(), exercise.getReps()))
                .toList();

        return new TrainerPlanResponse(
                plan.getType(),
                plan.getDurationMinutes(),
                exercises,
                plan.getAiTip(),
                plan.getStatus().name()
        );
    }
}
