package com.stockpilot.backend.dto;

public record CustomerResponse(
        Long id,
        String name,
        String email,
        String phone,
        String address,
        boolean active

){}

