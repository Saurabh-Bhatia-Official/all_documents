package com.complexinnovators.udgms.auth.service;

import com.complexinnovators.udgms.auth.dto.LoginRequest;
import com.complexinnovators.udgms.auth.dto.RegisterRequest;
import com.complexinnovators.udgms.auth.entity.AuthSession;
import com.complexinnovators.udgms.auth.entity.RefreshToken;
import com.complexinnovators.udgms.auth.repository.AuthSessionRepository;
import com.complexinnovators.udgms.auth.repository.RefreshTokenRepository;
import com.complexinnovators.udgms.security.JwtTokenService;
import com.complexinnovators.udgms.user.entity.User;
import com.complexinnovators.udgms.user.entity.UserStatus;
import com.complexinnovators.udgms.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class ManualAuthService {
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final AuthSessionRepository authSessionRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final long refreshExpirationMs;

    public ManualAuthService(UserRepository userRepository,
                             AuthSessionRepository authSessionRepository,
                             RefreshTokenRepository refreshTokenRepository,
                             PasswordEncoder passwordEncoder,
                             JwtTokenService jwtTokenService,
                             @Value("${security.jwt.refresh-expiration-ms}") long refreshExpirationMs) {
        this.userRepository = userRepository;
        this.authSessionRepository = authSessionRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    @Transactional
    public User register(RegisterRequest request) {
        String email = request.email().trim();
        String normalizedEmail = email.toLowerCase(Locale.ROOT);
        String fullName = request.fullName().trim();
        User user = new User(email, normalizedEmail, passwordEncoder.encode(request.password()), fullName);
        try {
            return userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException exception) {
            throw new EmailAlreadyRegisteredException();
        }
    }

    @Transactional
    public LoginResult login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmailNormalized(normalizedEmail)
                .orElseThrow(InvalidCredentialsException::new);

        if (user.getPasswordHash() == null
                || !passwordEncoder.matches(request.password(), user.getPasswordHash())
                || user.getStatus() == UserStatus.DEACTIVATED
                || user.getStatus() == UserStatus.LOCKED) {
            throw new InvalidCredentialsException();
        }

        Instant now = Instant.now();
        AuthSession session = authSessionRepository.save(new AuthSession(
                user, request.deviceName(), now, now.plusMillis(refreshExpirationMs)));
        String refreshToken = createRefreshToken(session, now);
        return issueLoginResult(user, refreshToken);
    }

    @Transactional(noRollbackFor = InvalidRefreshTokenException.class)
    public LoginResult refresh(String rawRefreshToken) {
        RefreshToken current = refreshTokenRepository.findByTokenHashForUpdate(hashToken(rawRefreshToken))
                .orElseThrow(InvalidRefreshTokenException::new);
        AuthSession session = current.getSession();
        Instant now = Instant.now();

        if (session.getRevokedAt() != null || current.getUsedAt() != null || current.getRevokedAt() != null) {
            revokeSessionFamily(session, now);
            throw new InvalidRefreshTokenException();
        }
        if (!current.getExpiresAt().isAfter(now) || !session.getExpiresAt().isAfter(now)) {
            revokeSessionFamily(session, now);
            throw new InvalidRefreshTokenException();
        }

        current.markUsed(now);
        session.markUsed(now);
        String rotatedRefreshToken = createRefreshToken(session, now);
        return issueLoginResult(session.getUser(), rotatedRefreshToken);
    }

    @Transactional(noRollbackFor = InvalidRefreshTokenException.class)
    public void logout(UUID userId, String rawRefreshToken) {
        RefreshToken refreshToken = refreshTokenRepository.findByTokenHashForUpdate(hashToken(rawRefreshToken))
                .orElseThrow(InvalidRefreshTokenException::new);
        AuthSession session = refreshToken.getSession();
        if (!session.getUser().getId().equals(userId)) {
            throw new InvalidRefreshTokenException();
        }

        Instant now = Instant.now();
        if (refreshToken.getUsedAt() != null || refreshToken.getRevokedAt() != null
                || session.getRevokedAt() != null) {
            revokeSessionFamily(session, now);
            throw new InvalidRefreshTokenException();
        }
        revokeSessionFamily(session, now);
    }

    private LoginResult issueLoginResult(User user, String refreshToken) {
        JwtTokenService.IssuedAccessToken accessToken = jwtTokenService.issueAccessToken(user);
        return new LoginResult(user, accessToken.value(), accessToken.expiresInSeconds(), refreshToken);
    }

    private String createRefreshToken(AuthSession session, Instant now) {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        refreshTokenRepository.save(new RefreshToken(session, hashToken(rawToken), now, session.getExpiresAt()));
        return rawToken;
    }

    private String hashToken(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }

    private void revokeSessionFamily(AuthSession session, Instant now) {
        session.revoke(now);
        List<RefreshToken> tokens = refreshTokenRepository.findAllBySession_Id(session.getId());
        tokens.forEach(token -> token.revoke(now));
    }

    public record LoginResult(User user, String accessToken, long expiresInSeconds, String refreshToken) {}
}
