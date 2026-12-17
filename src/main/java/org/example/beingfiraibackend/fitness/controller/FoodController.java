package org.example.beingfiraibackend.fitness.controller;

import lombok.RequiredArgsConstructor;
import org.example.beingfiraibackend.fitness.models.response.FoodAnalysisResponse;
import org.example.beingfiraibackend.fitness.service.FoodService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;

@RestController
@RequestMapping("/api/food")
@RequiredArgsConstructor
public class FoodController {

    private final FoodService foodService;

    @PostMapping(value = "/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FoodAnalysisResponse> analyzeFood(
            Principal principal,
            @RequestParam("image") MultipartFile image
    ) {
        return ResponseEntity.ok(foodService.analyzeAndLogFood(principal.getName(), image));
    }
}
