package org.example.beingfiraibackend.fitness.service;

import org.example.beingfiraibackend.fitness.entity.AiChatMessage;
import org.example.beingfiraibackend.fitness.entity.WorkoutPlan;
import org.example.beingfiraibackend.fitness.entity.WorkoutStatus;
import org.example.beingfiraibackend.fitness.models.request.TrainerChatRequest;
import org.example.beingfiraibackend.fitness.models.response.TrainerChatResponse;
import org.example.beingfiraibackend.fitness.models.response.TrainerPlanResponse;
import org.example.beingfiraibackend.fitness.repository.AiChatMessageRepository;
import org.example.beingfiraibackend.fitness.repository.WorkoutPlanRepository;
import org.example.beingfiraibackend.identity.entity.User;
import org.example.beingfiraibackend.identity.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainerServiceTest {

    @Mock
    private WorkoutPlanRepository workoutPlanRepository;

    @Mock
    private AiChatMessageRepository aiChatMessageRepository;

    @Mock
    private UserService userService;

    @Mock
    private AiAssistantService aiAssistantService;

    @InjectMocks
    private TrainerService trainerService;

    @Test
    void getTodayPlan_shouldCreateDefaultPlanWhenMissing() {
        User user = new User();
        user.setId(1L);
        user.setEmail("alex@example.com");

        when(userService.getByEmail("alex@example.com")).thenReturn(user);
        when(workoutPlanRepository.findAllByUser_IdAndScheduledDate(eq(1L), any(LocalDate.class)))
                .thenReturn(List.of());
        when(workoutPlanRepository.save(any(WorkoutPlan.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TrainerPlanResponse response = trainerService.getTodayPlan("alex@example.com");

        assertEquals("Upper body", response.type());
        assertEquals(40, response.duration());
        assertEquals("PLANNED", response.status());
        assertEquals(4, response.exercises().size());
        assertNotNull(response.aiTip());
        verify(workoutPlanRepository).save(any(WorkoutPlan.class));
    }

    @Test
    void startTodayPlan_shouldTransitionPlannedToInProgressAndThenCompleted() {
        User user = new User();
        user.setId(1L);
        user.setEmail("alex@example.com");

        WorkoutPlan plan = new WorkoutPlan();
        plan.setUser(user);
        plan.setScheduledDate(LocalDate.now());
        plan.setType("Upper body");
        plan.setDurationMinutes(40);
        plan.setStatus(WorkoutStatus.PLANNED);
        plan.setAiTip("Stay steady");

        when(userService.getByEmail("alex@example.com")).thenReturn(user);
        when(workoutPlanRepository.findAllByUser_IdAndScheduledDate(eq(1L), any(LocalDate.class)))
                .thenReturn(List.of(plan));
        when(workoutPlanRepository.save(any(WorkoutPlan.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TrainerPlanResponse started = trainerService.startTodayPlan("alex@example.com");
        assertEquals("IN_PROGRESS", started.status());

        TrainerPlanResponse completed = trainerService.startTodayPlan("alex@example.com");
        assertEquals("COMPLETED", completed.status());
    }

    @Test
    void chat_shouldSaveUserAndAssistantMessages() {
        User user = new User();
        user.setId(1L);
        user.setEmail("alex@example.com");

        when(userService.getByEmail("alex@example.com")).thenReturn(user);
        when(workoutPlanRepository.findAllByUser_IdAndScheduledDate(eq(1L), any(LocalDate.class)))
                .thenReturn(List.of());
        when(aiAssistantService.generateTrainerReply("How much protein?", user, null))
                .thenReturn("Aim for 30g per meal.");

        TrainerChatResponse response = trainerService.chat(
                "alex@example.com",
                new TrainerChatRequest("  How much protein?  ")
        );

        assertEquals("Aim for 30g per meal.", response.reply());

        ArgumentCaptor<AiChatMessage> captor = ArgumentCaptor.forClass(AiChatMessage.class);
        verify(aiChatMessageRepository, times(2)).save(captor.capture());

        List<AiChatMessage> savedMessages = captor.getAllValues();
        assertEquals("user", savedMessages.get(0).getRole());
        assertEquals("How much protein?", savedMessages.get(0).getContent());
        assertEquals("assistant", savedMessages.get(1).getRole());
        assertEquals("Aim for 30g per meal.", savedMessages.get(1).getContent());
    }
}
