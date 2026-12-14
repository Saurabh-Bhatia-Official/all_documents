package com.complexinnovators.udgms.security;

public record FirebasePrincipal(String uid, String email, String name, boolean emailVerified) {}
