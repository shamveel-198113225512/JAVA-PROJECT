package com.lifeflow.models;

import java.time.LocalDate;
import java.util.UUID;


public record Donation(
    UUID id,
    UUID userId,
    String hospitalName,
    BloodType bloodType,
    LocalDate date,
    DonationStatus status
) {}
