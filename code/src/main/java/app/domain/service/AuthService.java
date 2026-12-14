package app.domain.service;

import app.data.repository.LocationRepository;
import app.data.repository.UserRepository;
import app.domain.model.User;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Base64;

public class AuthService {

    public record AuthResult(boolean success, String message) {
        public static AuthResult success(String message) {
            return new AuthResult(true, message);
        }

        public static AuthResult failure(String message) {
            return new AuthResult(false, message);
        }
    }

    private static final String EMAIL_REGEX =
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    private static final int MIN_PASSWORD_LENGTH = 8;

    private final UserRepository userRepository;
    private final LocationRepository locationRepository;

    public AuthService(
        UserRepository userRepository,
        LocationRepository locationRepository
    ) {
        this.userRepository = userRepository;
        this.locationRepository = locationRepository;
    }

    public User getUserByEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }

        try {
            return userRepository.findByEmail(email.trim());
        } catch (SQLException exception) {
            exception.printStackTrace();
            return null;
        }
    }

    public AuthResult signIn(String email, String password) {
        email = email == null ? "" : email.trim();
        password = password == null ? "" : password;

        if (email.isEmpty()) {
            return AuthResult.failure("Email is required!");
        }

        if (!email.matches(EMAIL_REGEX)) {
            return AuthResult.failure("Please enter a valid email address!");
        }

        if (password.isBlank()) {
            return AuthResult.failure("Password is required!");
        }

        if (password.length() < MIN_PASSWORD_LENGTH) {
            return AuthResult.failure(
                "Password must be at least 8 characters!"
            );
        }

        try {
            User user = userRepository.findByEmail(email);

            if (
                user == null || !verifyPassword(password, user.passwordHash())
            ) {
                return AuthResult.failure("Invalid email or password!");
            }

            if (!"ACTIVE".equalsIgnoreCase(user.status())) {
                return AuthResult.failure(
                    "Your account is not active. Please contact an administrator."
                );
            }

            return AuthResult.success("Signed in successfully!");
        } catch (SQLException exception) {
            exception.printStackTrace();
            return AuthResult.failure(
                "Unable to sign in right now. Please try again."
            );
        }
    }

    public AuthResult signUp(
        String fullName,
        String email,
        String location,
        String password,
        String repeatPassword
    ) {
        fullName = fullName == null ? "" : fullName.trim();
        email = email == null ? "" : email.trim();
        location = location == null ? "" : location.trim();
        password = password == null ? "" : password;
        repeatPassword = repeatPassword == null ? "" : repeatPassword;

        if (fullName.isEmpty()) {
            return AuthResult.failure("Full name is required!");
        }

        if (email.isEmpty()) {
            return AuthResult.failure("Email is required!");
        }

        if (!email.matches(EMAIL_REGEX)) {
            return AuthResult.failure("Please enter a valid email address!");
        }

        if (location.isEmpty()) {
            return AuthResult.failure("Location is required!");
        }

        if (password.isBlank()) {
            return AuthResult.failure("Password is required!");
        }

        if (password.length() < MIN_PASSWORD_LENGTH) {
            return AuthResult.failure(
                "Password must be at least 8 characters!"
            );
        }

        if (repeatPassword.isBlank()) {
            return AuthResult.failure("Please repeat your password!");
        }

        if (!password.equals(repeatPassword)) {
            return AuthResult.failure("Passwords do not match!");
        }

        try {
            if (userRepository.findByEmail(email) != null) {
                return AuthResult.failure(
                    "An account with this email already exists!"
                );
            }

            int locationId = locationRepository.create(location);
            User user = new User(
                null,
                locationId,
                fullName,
                email,
                hashPassword(password),
                null,
                false,
                "ACTIVE",
                LocalDateTime.now()
            );

            userRepository.save(user);

            return AuthResult.success("Account created successfully!");
        } catch (SQLException exception) {
            exception.printStackTrace();
            return AuthResult.failure(
                "Unable to create your account right now. Please try again."
            );
        }
    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(
                password.getBytes(StandardCharsets.UTF_8)
            );

            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                "Password hashing is unavailable.",
                exception
            );
        }
    }

    private boolean verifyPassword(String password, String storedHash) {
        return (
            storedHash != null && hashPassword(password).equals(storedHash)
        );
    }
}
