package com.example.taskboard.model;

import java.time.LocalDateTime;

public record Task(
        Long id,
        String title,
        String description,
        int priority,
        LocalDateTime createdAt,
        Long statusId
) {}
