
package com.igniscore.api.controller;

import com.igniscore.api.dto.expiration.ExpirationNotificationDTO;
import com.igniscore.api.dto.expiration.NotificationPageDTO;
import com.igniscore.api.service.ExpirationNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class ExpirationNotificationController {

    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_SIZE = 100;

    private final ExpirationNotificationService notificationService;

    @QueryMapping
    public NotificationPageDTO notifications(
            @Argument Integer page,
            @Argument Integer size
    ) {
        int currentPage = page != null ? page : DEFAULT_PAGE;
        int pageSize = size != null ? size : DEFAULT_SIZE;

        if (currentPage < 0) {
            throw new IllegalArgumentException(
                    "Page must be greater than or equal to zero"
            );
        }

        if (pageSize < 1 || pageSize > MAX_SIZE) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and " + MAX_SIZE
            );
        }

        Pageable pageable = PageRequest.of(currentPage, pageSize);

        return notificationService.findAll(pageable);
    }

    @QueryMapping
    public int unreadNotificationsCount() {
        return notificationService.countUnread();
    }

    @MutationMapping
    public ExpirationNotificationDTO markNotificationAsRead(
            @Argument String id
    ) {
        return notificationService.markAsRead(parseId(id));
    }

    @MutationMapping
    public int markAllNotificationsAsRead() {
        return notificationService.markAllAsRead();
    }

    private Integer parseId(String id) {
        try {
            int parsedId = Integer.parseInt(id);

            if (parsedId <= 0) {
                throw new IllegalArgumentException(
                        "Notification ID must be positive"
                );
            }

            return parsedId;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Invalid notification ID",
                    exception
            );
        }
    }
}
