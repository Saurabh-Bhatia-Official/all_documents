package com.complexinnovators.udgms.security;

import java.util.UUID;

public record UdgmsPrincipal(UUID id, String email, String fullName) {}
