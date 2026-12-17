package org.example.beingfiraibackend.fitness.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.beingfiraibackend.fitness.models.request.TrainerChatRequest;
import org.example.beingfiraibackend.fitness.models.response.TrainerChatResponse;
import org.example.beingfiraibackend.fitness.models.response.TrainerPlanResponse;
import org.example.beingfiraibackend.fitness.service.TrainerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/trainer")
@RequiredArgsConstructor
public class TrainerController {

    private final TrainerService trainerService;

    @GetMapping("/today")
    public ResponseEntity<TrainerPlanResponse> getTodayPlan(Principal principal) {
        return ResponseEntity.ok(trainerService.getTodayPlan(principal.getName()));
    }

    @PostMapping("/today/start")
    public ResponseEntity<TrainerPlanResponse> startTodayPlan(Principal principal) {
        return ResponseEntity.ok(trainerService.startTodayPlan(principal.getName()));
    }

    @PostMapping("/chat")
    public ResponseEntity<TrainerChatResponse> chat(
            Principal principal,
            @Valid @RequestBody TrainerChatRequest request
    ) {
        return ResponseEntity.ok(trainerService.chat(principal.getName(), request));
    }
}
