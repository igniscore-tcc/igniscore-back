
package com.igniscore.api.service;

import com.igniscore.api.dto.expiration.ExpirationNotificationDTO;
import com.igniscore.api.dto.expiration.NotificationPageDTO;
import com.igniscore.api.model.Company;
import com.igniscore.api.model.Expiration;
import com.igniscore.api.model.ExpirationCategory;
import com.igniscore.api.repository.ExpirationNotificationRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ExpirationNotificationService {

    private final ExpirationNotificationRepository notificationRepository;
    private final AuthenticatedUserService authUserService;

    @Transactional
    public void createIfNotExists(
            Expiration expiration,
            ExpirationCategory category
    ) {
        if (expiration == null
                || expiration.getSale() == null
                || expiration.getCompany() == null
                || expiration.getId() == null) {
            throw new IllegalArgumentException(
                    "Expiration, sale, company and ID are required"
            );
        }

        LocalDate dueDate = expiration.getSale().getDueDate();

        if (dueDate == null) {
            return;
        }

        notificationRepository.insertIfAbsent(
                expiration.getCompany().getId(),
                expiration.getId(),
                category.name(),
                dueDate
        );
    }

    @Transactional(readOnly = true)
    public NotificationPageDTO findAll(Pageable pageable) {
        Integer companyId = getAuthenticatedCompanyId();

        Page<ExpirationNotificationDTO> page =
                notificationRepository.findAllByCompanyId(
                        companyId,
                        pageable
                );

        return new NotificationPageDTO(
                page.getContent(),
                page.getTotalPages(),
                page.getTotalElements(),
                page.getNumber(),
                page.getSize()
        );
    }

    @Transactional(readOnly = true)
    public int countUnread() {
        Integer companyId = getAuthenticatedCompanyId();

        return Math.toIntExact(
                notificationRepository.countUnreadByCompanyId(companyId)
        );
    }

    @Transactional
    public ExpirationNotificationDTO markAsRead(Integer notificationId) {
        if (notificationId == null || notificationId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid notification ID"
            );
        }

        Integer companyId = getAuthenticatedCompanyId();

        notificationRepository.markAsRead(
                notificationId,
                companyId
        );

        return notificationRepository.findNotificationByIdAndCompanyId(
                notificationId,
                companyId
        ).orElseThrow(() ->
                new EntityNotFoundException("Notification not found")
        );
    }

    @Transactional
    public int markAllAsRead() {
        Integer companyId = getAuthenticatedCompanyId();

        return notificationRepository.markAllAsRead(companyId);
    }

    private Integer getAuthenticatedCompanyId() {
        Company company = authUserService.getCompanyOrThrow();

        if (company == null || company.getId() == null) {
            throw new AccessDeniedException(
                    "Authenticated user has no associated company"
            );
        }

        return company.getId();
    }
}
