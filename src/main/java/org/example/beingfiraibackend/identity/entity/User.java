package org.example.beingfiraibackend.identity.entity;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor(access = AccessLevel.PUBLIC)
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true,nullable = false)
    private String email;

    @Column(name = "password_hash",nullable = false)
    private String password;

    @Column(name = "first_name")
    private String firstname;

    @Column(name = "last_name")
    private String lastname;

    private boolean enabled;

    @Column(name = "calories_goal", nullable = false)
    private Integer caloriesGoal = 2200;

    @Column(name = "water_goal_liters", nullable = false)
    private Double waterGoalLiters = 2.5;

}
