package com.expensetracker.api.dto;

import java.time.Instant;

public class UserResponse {
    private String id;
    private String email;
    private String name;
    private Instant createdAt;
    private Instant updatedAt;

    public UserResponse(String id, String email, String name, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.email = email;
        this.name = name;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getName() {
        return name;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}

