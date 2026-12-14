package com.complexinnovators.udgms.auth.service;

import com.complexinnovators.udgms.auth.dto.RegisterRequest;
import com.complexinnovators.udgms.security.FirebasePrincipal;
import com.complexinnovators.udgms.user.entity.User;
import com.complexinnovators.udgms.user.repository.UserRepository;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.AuthErrorCode;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.UserRecord;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@ConditionalOnProperty(name = "firebase.enabled", havingValue = "true")
public class RegistrationService {
    private final UserRepository userRepository;
    private final FirebaseApp firebaseApp;

    public RegistrationService(UserRepository userRepository, FirebaseApp firebaseApp) {
        this.userRepository = userRepository;
        this.firebaseApp = firebaseApp;
    }

    @Transactional
    public User register(RegisterRequest request) {
        String email = request.email().trim();
        String normalizedEmail = email.toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailNormalized(normalizedEmail)) {
            throw new EmailAlreadyRegisteredException();
        }

        String fullName = request.fullName().trim();
        UserRecord firebaseUser;
        try {
            firebaseUser = FirebaseAuth.getInstance(firebaseApp).createUser(new UserRecord.CreateRequest()
                    .setEmail(normalizedEmail)
                    .setPassword(request.password())
                    .setDisplayName(fullName)
                    .setEmailVerified(false));
        } catch (FirebaseAuthException exception) {
            if (exception.getAuthErrorCode() == AuthErrorCode.EMAIL_ALREADY_EXISTS) {
                throw new EmailAlreadyRegisteredException();
            }
            throw new FirebaseRegistrationUnavailableException();
        }

        return saveUser(email, normalizedEmail, firebaseUser.getUid(), fullName, false, true);
    }

    @Transactional
    public User syncFirebaseUser(FirebasePrincipal principal) {
        if (principal.email() == null || principal.email().isBlank()) {
            throw new FirebaseProfileException();
        }
        String email = principal.email().trim();
        String normalizedEmail = email.toLowerCase(Locale.ROOT);
        String fullName = resolveName(principal.name(), email);
        return userRepository.findByFirebaseUid(principal.uid()).map(existing -> {
            existing.syncFirebaseProfile(email, fullName, principal.emailVerified());
            return existing;
        }).orElseGet(() -> saveUser(email, normalizedEmail, principal.uid(), fullName,
                principal.emailVerified(), false));
    }

    private User saveUser(String email, String normalizedEmail, String uid, String fullName,
                          boolean verified, boolean deleteFirebaseUserOnFailure) {
        User user = new User(email, normalizedEmail, uid, fullName, verified);
        try {
            return userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException exception) {
            if (deleteFirebaseUserOnFailure) {
                try {
                    FirebaseAuth.getInstance(firebaseApp).deleteUser(uid);
                } catch (FirebaseAuthException ignored) {
                    // Keep the database constraint failure as the primary error.
                }
            }
            throw new EmailAlreadyRegisteredException();
        }
    }

    private String resolveName(String firebaseName, String email) {
        String name = firebaseName == null || firebaseName.isBlank()
                ? email.substring(0, email.indexOf('@')) : firebaseName.trim();
        return name.length() > 200 ? name.substring(0, 200) : name;
    }
}
