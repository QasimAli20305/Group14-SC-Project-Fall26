package app.domain.model;

import java.time.LocalDateTime;

public record User(
    Integer userId,
    Integer locationId,
    String fullName,
    String email,
    String passwordHash,
    String phone,
    boolean isAdmin,
    String status,
    LocalDateTime createdAt
) {}
