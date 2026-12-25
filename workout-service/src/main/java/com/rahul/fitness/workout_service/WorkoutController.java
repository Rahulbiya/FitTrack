package com.rahul.fitness.workout_service;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api/workouts")
public class WorkoutController {
    private final WorkoutRepository repo;
    private final KafkaTemplate<Object, Object> kafka;
    private final RestClient users = RestClient.create("http://localhost:8081");

    public WorkoutController(WorkoutRepository repo,
                             KafkaTemplate<Object, Object> kafka) {
        this.repo = repo;
        this.kafka = kafka;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Workout create(@Valid @RequestBody WorkoutRequest r) {
        try {
            users.get().uri("/api/users/{id}", r.userId())
                    .retrieve().toBodilessEntity();
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
        Workout saved = repo.save(
                new Workout(r.userId(), r.type(), r.minutes()));
        kafka.send("workout-logged", saved);
        return saved;
    }

    @GetMapping("/user/{userId}")
    public List<Workout> byUser(@PathVariable Long userId) {
        return repo.findByUserId(userId);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        repo.deleteById(id);
    }
}