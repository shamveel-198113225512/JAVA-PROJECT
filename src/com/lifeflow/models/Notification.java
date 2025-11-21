package com.lifeflow.models;

import java.time.LocalDateTime;
import java.util.UUID;


public record Notification(
    UUID id,
    UUID userId,
    String message,
    boolean readStatus,
    LocalDateTime timestamp
) {}
