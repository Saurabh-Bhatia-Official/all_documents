package com.complexinnovators.udgms.auth.dto;

public record LoginResponse(String accessToken, long expiresIn, String refreshToken,
                            String tokenType, RegisterResponse user) {}
