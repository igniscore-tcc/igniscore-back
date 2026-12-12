
package com.igniscore.api.service;

import com.igniscore.api.model.Expiration;
import com.igniscore.api.model.ExpirationCategory;
import com.igniscore.api.model.ExpirationStatus;
import com.igniscore.api.repository.ExpirationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpirationIdentificationService {

    private final ExpirationRepository expirationRepository;
    private final ExpirationNotificationService notificationService;

    @Transactional
    public void identifyExpirations(Integer companyId) {
        List<Expiration> expirations =
                expirationRepository.findAllByCompanyForIdentification(companyId);

        LocalDate today = LocalDate.now();

        List<Expiration> changedExpirations = new ArrayList<>();

        for (Expiration expiration : expirations) {
            LocalDate dueDate = expiration.getSale().getDueDate();

            if (dueDate == null) {
                continue;
            }

            ExpirationCategory category = classify(dueDate, today);

            ExpirationStatus status = switch (category) {
                case EXPIRED -> ExpirationStatus.EXPIRED;
                case NORMAL -> ExpirationStatus.NORMAL;
                default -> ExpirationStatus.NEXT;
            };

            switch (category) {
                case THIRTY_DAYS, FIFTEEN_DAYS, SEVEN_DAYS, ONE_DAY ->
                        notificationService.createIfNotExists(expiration, category);

                default -> {
                }
            }

            if (expiration.getStatus() != status) {
                expiration.setStatus(status);
                changedExpirations.add(expiration);
            }
        }

        if (!changedExpirations.isEmpty()) {
            expirationRepository.saveAll(changedExpirations);
        }
    }

    public ExpirationCategory classify(LocalDate dueDate, LocalDate today) {
        long daysUntilExpiration = ChronoUnit.DAYS.between(today, dueDate);

        if (daysUntilExpiration < 0) {
            return ExpirationCategory.EXPIRED;
        }

        if (daysUntilExpiration == 1) {
            return ExpirationCategory.ONE_DAY;
        }

        if (daysUntilExpiration <= 7) {
            return ExpirationCategory.SEVEN_DAYS;
        }

        if (daysUntilExpiration <= 15) {
            return ExpirationCategory.FIFTEEN_DAYS;
        }

        if (daysUntilExpiration <= 30) {
            return ExpirationCategory.THIRTY_DAYS;
        }

        return ExpirationCategory.NORMAL;
    }
}
