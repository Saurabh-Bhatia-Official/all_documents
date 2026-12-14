package com.complexinnovators.udgms.user.repository;

import com.complexinnovators.udgms.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, UUID> {
    boolean existsByEmailNormalized(String emailNormalized);
    Optional<User> findByEmailNormalized(String emailNormalized);
    Optional<User> findByFirebaseUid(String firebaseUid);
}
