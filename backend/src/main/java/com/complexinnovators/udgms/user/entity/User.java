package com.complexinnovators.udgms.user.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "users")
public class User {
    @Id
    private UUID id;

    @Column(nullable = false, length = 320)
    private String email;

    @Column(name = "email_normalized", nullable = false, unique = true, length = 320)
    private String emailNormalized;

    @Column(name = "password_hash", length = 255)
    private String passwordHash;

    @Column(name = "firebase_uid", length = 128, unique = true)
    private String firebaseUid;

    @Column(name = "full_name", nullable = false, length = 200)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserStatus status = UserStatus.PENDING;

    @Column(name = "email_verified", nullable = false)
    private boolean emailVerified;

    @Column(name = "failed_logins", nullable = false)
    private int failedLogins;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(nullable = false)
    private long version;

    protected User() {}

    public User(String email, String emailNormalized, String passwordHash, String fullName) {
        this.id = UUID.randomUUID();
        this.email = email;
        this.emailNormalized = emailNormalized;
        this.passwordHash = passwordHash;
        this.firebaseUid = null;
        this.fullName = fullName;
        this.status = UserStatus.PENDING;
        this.emailVerified = false;
        this.failedLogins = 0;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public User(String email, String emailNormalized, String firebaseUid, String fullName, boolean emailVerified) {
        this.id = UUID.randomUUID();
        this.email = email;
        this.emailNormalized = emailNormalized;
        this.firebaseUid = firebaseUid;
        this.fullName = fullName;
        this.status = emailVerified ? UserStatus.ACTIVE : UserStatus.PENDING;
        this.emailVerified = emailVerified;
        this.failedLogins = 0;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getFullName() { return fullName; }
    public UserStatus getStatus() { return status; }
    public boolean isEmailVerified() { return emailVerified; }
    public void updateFullName(String fullName) { this.fullName = fullName; this.updatedAt = Instant.now(); }
    public void deactivate() { this.status = UserStatus.DEACTIVATED; this.updatedAt = Instant.now(); }
    public void reactivate() {
        if (this.status != UserStatus.DEACTIVATED) return;
        this.status = this.emailVerified ? UserStatus.ACTIVE : UserStatus.PENDING;
        this.updatedAt = Instant.now();
    }

    public void syncFirebaseProfile(String email, String fullName, boolean emailVerified) {
        this.email = email;
        this.emailNormalized = email.toLowerCase(java.util.Locale.ROOT);
        this.fullName = fullName;
        this.emailVerified = emailVerified;
        if (emailVerified && this.status == UserStatus.PENDING) {
            this.status = UserStatus.ACTIVE;
        }
        this.updatedAt = Instant.now();
    }
}
