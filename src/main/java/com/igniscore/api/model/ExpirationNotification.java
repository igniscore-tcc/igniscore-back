
package com.igniscore.api.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "expiration_notifications",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_expiration_notification_occurrence",
                        columnNames = {
                                "fk_id_company",
                                "fk_id_expiration",
                                "category_notification",
                                "due_date"
                        }
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class ExpirationNotification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pk_id_expiration_notification")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fk_id_expiration", nullable = false)
    private Expiration expiration;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fk_id_company", nullable = false)
    private Company company;

    @Enumerated(EnumType.STRING)
    @Column(name = "category_notification", nullable = false, length = 30)
    private ExpirationCategory category;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "read_at")
    private LocalDateTime readAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "email_status", nullable = false, length = 20)
    private EmailNotificationStatus emailStatus = EmailNotificationStatus.PENDING;

    @Column(name = "email_sent_at")
    private LocalDateTime emailSentAt;

    @Column(name = "email_error", length = 1000)
    private String emailError;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();

        if (emailStatus == null) {
            emailStatus = EmailNotificationStatus.PENDING;
        }
    }
}
