package com.rahul.fitness.workout_service;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Workout {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private String type;
    private int minutes;
    private LocalDate date = LocalDate.now();

    protected Workout() {}
    public Workout(Long userId, String type, int minutes) {
        this.userId = userId;
        this.type = type;
        this.minutes = minutes;
    }
    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getType() { return type; }
    public int getMinutes() { return minutes; }
    public LocalDate getDate() { return date; }
}