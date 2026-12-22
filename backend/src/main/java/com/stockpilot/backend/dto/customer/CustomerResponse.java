package com.stockpilot.backend.dto.customer;

public record CustomerResponse(
        Long id,
        String name,
        String email,
        String phone,
        String address,
        boolean active

){}

