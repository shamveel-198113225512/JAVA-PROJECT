package com.lifeflow.models;

import java.time.LocalDateTime;
import java.util.UUID;


public record Appointment(
    UUID id,
    UUID userId,
    LocalDateTime appointmentDate,
    String location,
    String status
) {}
