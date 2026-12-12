package com.igniscore.api.dto.expiration;

import com.igniscore.api.model.ExpirationCategory;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ExpirationNotificationDTO(
        Integer id,
        ExpirationCategory category,
        String clientName,
        LocalDate dueDate,
        LocalDateTime createdAt,
        LocalDateTime readAt
) {
}