package com.sona.user.dto;

public record UserProfileResponse(
        Long id,
        String username,
        String email
) {}
