package org.example.beingfiraibackend.fitness.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.beingfiraibackend.fitness.models.request.HydrationRequest;
import org.example.beingfiraibackend.fitness.models.response.HydrationResponse;
import org.example.beingfiraibackend.fitness.service.HydrationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/hydration")
@RequiredArgsConstructor
public class HydrationController {

    private final HydrationService hydrationService;

    @PostMapping
    public ResponseEntity<HydrationResponse> logHydration(
            Principal principal,
            @Valid @RequestBody HydrationRequest request
    ) {
        HydrationResponse response = hydrationService.logHydration(principal.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
