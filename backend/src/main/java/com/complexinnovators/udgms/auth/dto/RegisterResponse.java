package com.complexinnovators.udgms.auth.dto;

import com.complexinnovators.udgms.user.entity.User;
import com.complexinnovators.udgms.user.entity.UserStatus;

import java.util.UUID;

public record RegisterResponse(UUID id, String email, String fullName, UserStatus status) {
    public static RegisterResponse from(User user) {
        return new RegisterResponse(user.getId(), user.getEmail(), user.getFullName(), user.getStatus());
    }
}
