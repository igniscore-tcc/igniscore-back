package com.igniscore.api.repository;

import com.igniscore.api.dto.expiration.ExpirationNotificationDTO;
import com.igniscore.api.model.EmailNotificationStatus;
import com.igniscore.api.model.ExpirationNotification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExpirationNotificationRepository
        extends JpaRepository<ExpirationNotification, Integer> {

    @Modifying(flushAutomatically = true)
    @Query(value = """
        INSERT INTO expiration_notifications (
            fk_id_company,
            fk_id_expiration,
            category_notification,
            due_date,
            created_at,
            email_status
        )
        VALUES (
            :companyId,
            :expirationId,
            :category,
            :dueDate,
            CURRENT_TIMESTAMP,
            'PENDING'
        )
        ON CONFLICT (
            fk_id_company,
            fk_id_expiration,
            category_notification,
            due_date
        )
        DO NOTHING
        """, nativeQuery = true)
    int insertIfAbsent(
            @Param("companyId") Integer companyId,
            @Param("expirationId") Integer expirationId,
            @Param("category") String category,
            @Param("dueDate") LocalDate dueDate
    );

    @Query(
            value = """
            SELECT new com.igniscore.api.dto.expiration.ExpirationNotificationDTO(
                n.id,
                n.category,
                c.name,
                n.dueDate,
                n.createdAt,
                n.readAt
            )
            FROM ExpirationNotification n
            JOIN n.expiration e
            JOIN e.sale s
            JOIN s.client c
            WHERE n.company.id = :companyId
              AND s.company.id = :companyId
              AND s.deletedAt IS NULL
            ORDER BY n.createdAt DESC, n.id DESC
            """,
            countQuery = """
            SELECT COUNT(n)
            FROM ExpirationNotification n
            JOIN n.expiration e
            JOIN e.sale s
            JOIN s.client c
            WHERE n.company.id = :companyId
              AND s.company.id = :companyId
              AND s.deletedAt IS NULL
            """
    )
    Page<ExpirationNotificationDTO> findAllByCompanyId(
            @Param("companyId") Integer companyId,
            Pageable pageable
    );

    @Query("""
        SELECT COUNT(n)
        FROM ExpirationNotification n
        WHERE n.company.id = :companyId
          AND n.readAt IS NULL
          AND n.expiration.sale.deletedAt IS NULL
        """)
    long countUnreadByCompanyId(
            @Param("companyId") Integer companyId
    );

    @Modifying(flushAutomatically = true)
    @Query("""
        UPDATE ExpirationNotification n
        SET n.readAt = CURRENT_TIMESTAMP
        WHERE n.id = :notificationId
          AND n.company.id = :companyId
          AND n.readAt IS NULL
        """)
    int markAsRead(
            @Param("notificationId") Integer notificationId,
            @Param("companyId") Integer companyId
    );

    @Modifying(flushAutomatically = true)
    @Query("""
        UPDATE ExpirationNotification n
        SET n.readAt = CURRENT_TIMESTAMP
        WHERE n.company.id = :companyId
          AND n.readAt IS NULL
          AND n.expiration.sale.deletedAt IS NULL
        """)
    int markAllAsRead(
            @Param("companyId") Integer companyId
    );

    @Query("""
    SELECT new com.igniscore.api.dto.expiration.ExpirationNotificationDTO(
        n.id,
        n.category,
        c.name,
        n.dueDate,
        n.createdAt,
        n.readAt
    )
    FROM ExpirationNotification n
    JOIN n.expiration e
    JOIN e.sale s
    JOIN s.client c
    WHERE n.id = :notificationId
      AND n.company.id = :companyId
      AND s.company.id = :companyId
      AND s.deletedAt IS NULL
        """)
    Optional<ExpirationNotificationDTO> findNotificationByIdAndCompanyId(
            @Param("notificationId") Integer notificationId,
            @Param("companyId") Integer companyId
    );

    @EntityGraph(attributePaths = {
            "company",
            "expiration",
            "expiration.sale",
            "expiration.sale.client"
    })
    List<ExpirationNotification> findTop50ByEmailStatusOrderByCreatedAtAsc(
            EmailNotificationStatus emailStatus
    );
}