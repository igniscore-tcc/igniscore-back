
package com.igniscore.api.service;

import com.igniscore.api.model.EmailNotificationStatus;
import com.igniscore.api.model.ExpirationNotification;
import com.igniscore.api.repository.ExpirationNotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExpirationEmailProcessorService {

    private final ExpirationNotificationRepository notificationRepository;
    private final EmailService emailService;

    @Scheduled(fixedDelayString = "${igniscore.notifications.email-fixed-delay:60000}")
    public void processPendingEmails() {

        List<ExpirationNotification> notifications =
                notificationRepository.findTop50ByEmailStatusOrderByCreatedAtAsc(
                        EmailNotificationStatus.PENDING
                );

        if (notifications.isEmpty()) {
            return;
        }

        log.info(
                "Processing {} pending expiration notification emails",
                notifications.size()
        );

        for (ExpirationNotification notification : notifications) {
            processNotification(notification);
        }
    }

    private void processNotification(ExpirationNotification notification) {

        try {
            String recipient = notification.getCompany().getEmail();

            String clientName = notification
                    .getExpiration()
                    .getSale()
                    .getClient()
                    .getName();

            emailService.sendExpirationNotification(
                    recipient,
                    clientName,
                    notification.getDueDate(),
                    notification.getCategory().name()
            );

            notification.setEmailStatus(EmailNotificationStatus.SENT);
            notification.setEmailSentAt(LocalDateTime.now());
            notification.setEmailError(null);

            notificationRepository.save(notification);

            log.info(
                    "Expiration notification email sent successfully. Notification ID: {}",
                    notification.getId()
            );

        } catch (Exception exception) {

            notification.setEmailStatus(EmailNotificationStatus.FAILED);
            notification.setEmailSentAt(null);
            notification.setEmailError(truncateError(exception.getMessage()));

            try {
                notificationRepository.save(notification);

                log.error(
                        "Failed to send expiration notification email. Notification ID: {}",
                        notification.getId(),
                        exception
                );

            } catch (Exception persistenceException) {
                log.error(
                        "Could not persist email failure status. Notification ID: {}",
                        notification.getId(),
                        persistenceException
                );
            }
        }
    }

    private String truncateError(String error) {

        if (error == null || error.isBlank()) {
            return "Unknown email sending error";
        }

        return error.length() > 1000
                ? error.substring(0, 1000)
                : error;
    }
}
