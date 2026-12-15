package com.complexinnovators.udgms.auth.repository;

import com.complexinnovators.udgms.auth.entity.AuthSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AuthSessionRepository extends JpaRepository<AuthSession, UUID> {
    java.util.List<AuthSession> findAllByUser_Id(UUID userId);
}
