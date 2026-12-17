package org.example.beingfiraibackend.fitness.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.beingfiraibackend.identity.entity.User;

import java.time.LocalDateTime;

@Setter
@Getter
@NoArgsConstructor
@Entity
@Table(name = "meal_logs")
public class MealLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String name;

    @Column(name = "portion_grams", nullable = false)
    private Double portionGrams;

    @Column(nullable = false)
    private Double calories;

    @Column(name = "protein_grams", nullable = false)
    private Double proteinGrams;

    @Column(name = "carbs_grams", nullable = false)
    private Double carbsGrams;

    @Column(name = "fat_grams", nullable = false)
    private Double fatGrams;

    @Column(name = "logged_at", nullable = false)
    private LocalDateTime loggedAt;

    @PrePersist
    protected void onCreate() {
        if (loggedAt == null) {
            loggedAt = LocalDateTime.now();
        }
    }
}
