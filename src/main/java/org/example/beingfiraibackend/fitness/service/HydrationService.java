package org.example.beingfiraibackend.fitness.service;

import lombok.RequiredArgsConstructor;
import org.example.beingfiraibackend.fitness.entity.HydrationLog;
import org.example.beingfiraibackend.fitness.models.request.HydrationRequest;
import org.example.beingfiraibackend.fitness.models.response.HydrationResponse;
import org.example.beingfiraibackend.fitness.repository.HydrationLogRepository;
import org.example.beingfiraibackend.identity.entity.User;
import org.example.beingfiraibackend.identity.service.UserService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
@RequiredArgsConstructor
public class HydrationService {

    private final HydrationLogRepository hydrationLogRepository;
    private final UserService userService;

    public HydrationResponse logHydration(String email, HydrationRequest request) {
        User user = userService.getByEmail(email);

        HydrationLog log = new HydrationLog();
        log.setUser(user);
        log.setLiters(request.getLiters());
        hydrationLogRepository.save(log);

        double totalToday = getTodayWaterLiters(user.getId());
        return new HydrationResponse(request.getLiters(), totalToday);
    }

    public double getTodayWaterLiters(Long userId) {
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.atTime(LocalTime.MAX);

        double sum = hydrationLogRepository.findAllByUser_IdAndLoggedAtBetween(userId, start, end)
                .stream()
                .mapToDouble(HydrationLog::getLiters)
                .sum();
        return Math.round(sum * 100.0) / 100.0;
    }
}
