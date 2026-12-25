package com.rahul.fitness.ai_coach;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/coach")
public class CoachController {
    private final ChatClient chat;
    private final ObjectMapper mapper;
    private final Map<Long, String> tips = new ConcurrentHashMap<>();

    public CoachController(ChatClient.Builder builder, ObjectMapper mapper) {
        this.chat = builder.build();
        this.mapper = mapper;
    }

    @KafkaListener(topics = "workout-logged")
    public void onWorkout(String json) {
        long userId = mapper.readTree(json).get("userId").asLong();
        String tip = chat.prompt()
                .user("You are a fitness coach. Give one short tip for this workout: " + json)
                .call()
                .content();
        tips.put(userId, tip);
    }

    @GetMapping("/{userId}")
    public String tip(@PathVariable Long userId) {
        return tips.getOrDefault(userId, "No tip yet. Log a workout.");
    }
}