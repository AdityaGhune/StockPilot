package com.stockpilot.backend.dto;

public record RegisterResponse( Long userId,
                                String name,
                                String email,
                                String role,
                                String message) {
}
