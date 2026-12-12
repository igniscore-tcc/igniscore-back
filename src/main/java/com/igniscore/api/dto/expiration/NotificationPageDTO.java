package com.igniscore.api.dto.expiration;

import java.util.List;

public record NotificationPageDTO(
        List<ExpirationNotificationDTO> items,
        int totalPages,
        long totalItems,
        int currentPage,
        int pageSize
) {}