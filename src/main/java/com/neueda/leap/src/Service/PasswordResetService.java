package com.neueda.leap.src.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.neueda.leap.src.Exception.ResourceNotFoundException;

@Service
public class PasswordResetService {
    private static final Logger logger = LoggerFactory.getLogger(PasswordResetService.class);
    private static final Duration CODE_LIFETIME = Duration.ofMinutes(10);
    private static final int MAX_ATTEMPTS = 5;

    private final JdbcTemplate jdbcTemplate;
    private final JavaMailSender mailSender;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom secureRandom = new SecureRandom();
    private final ConcurrentHashMap<String, ResetCode> codes = new ConcurrentHashMap<>();

    @Value("${app.mail.from:${spring.mail.username:}}")
    private String fromAddress;

    public PasswordResetService(JdbcTemplate jdbcTemplate, JavaMailSender mailSender, PasswordEncoder passwordEncoder) {
        this.jdbcTemplate = jdbcTemplate;
        this.mailSender = mailSender;
        this.passwordEncoder = passwordEncoder;
    }

    public void requestCode(String email) {
        String normalizedEmail = normalize(email);
        if (normalizedEmail.isBlank()) {
            throw new ResourceNotFoundException("No user with that email");
        }

        Integer accountCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE LOWER(email) = ?",
                Integer.class,
                normalizedEmail);
        if (accountCount == null || accountCount == 0) {
            throw new ResourceNotFoundException("No user with that email");
        }

        String code = String.format("%06d", secureRandom.nextInt(1_000_000));
        codes.put(normalizedEmail, new ResetCode(hash(normalizedEmail, code), Instant.now().plus(CODE_LIFETIME), 0));

        SimpleMailMessage message = new SimpleMailMessage();
        if (fromAddress != null && !fromAddress.isBlank()) message.setFrom(fromAddress);
        message.setTo(normalizedEmail);
        message.setSubject("Golden Goo$e password reset code");
        message.setText("Your password reset code is " + code + ". It expires in 10 minutes. If you did not request this, you can ignore this email.");
        try {
            mailSender.send(message);
        } catch (RuntimeException exception) {
            codes.remove(normalizedEmail);
            logger.error("Password reset email delivery failed for recipient domain {}", emailDomain(normalizedEmail), exception);
            throw new IllegalStateException("Password reset email could not be sent.", exception);
        }
    }

    public boolean confirmCode(String email, String code, String newPassword) {
        String normalizedEmail = normalize(email);
        if (normalizedEmail.isBlank() || code == null || newPassword == null || newPassword.length() < 8) {
            return false;
        }

        ResetCode resetCode = codes.get(normalizedEmail);
        if (resetCode == null || Instant.now().isAfter(resetCode.expiresAt())) {
            codes.remove(normalizedEmail);
            return false;
        }

        if (resetCode.attempts() >= MAX_ATTEMPTS) {
            codes.remove(normalizedEmail);
            return false;
        }

        if (!MessageDigest.isEqual(resetCode.hash().getBytes(StandardCharsets.UTF_8), hash(normalizedEmail, code.trim()).getBytes(StandardCharsets.UTF_8))) {
            codes.computeIfPresent(normalizedEmail, (key, current) -> current.withAttempt());
            return false;
        }

        int updated = jdbcTemplate.update(
                "UPDATE users SET user_password = ? WHERE LOWER(email) = ?",
                passwordEncoder.encode(newPassword),
                normalizedEmail);
        codes.remove(normalizedEmail);
        return updated == 1;
    }

    private String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase(java.util.Locale.ROOT);
    }

    private String emailDomain(String email) {
        int separator = email.lastIndexOf('@');
        return separator >= 0 ? email.substring(separator + 1) : "unknown";
    }

    private String hash(String email, String code) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest((email + ":" + code).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable.", exception);
        }
    }

    private record ResetCode(String hash, Instant expiresAt, int attempts) {
        private ResetCode withAttempt() {
            return new ResetCode(hash, expiresAt, attempts + 1);
        }
    }
}
