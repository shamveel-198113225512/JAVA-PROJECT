package com.lifeflow.models;

import java.util.UUID;


public record User(
    UUID id,
    String name,
    String email,
    String password,
    BloodType bloodType,
    Role role,
    String contactInfo
) {
    public boolean isAdmin() {
        return this.role == Role.HOSPITAL_ADMIN;
    }
}
