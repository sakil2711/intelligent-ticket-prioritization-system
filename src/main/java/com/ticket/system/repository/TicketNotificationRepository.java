package com.ticket.system.repository;

import com.ticket.system.entity.TicketNotification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketNotificationRepository
        extends JpaRepository<TicketNotification, Long> {

    List<TicketNotification> findByRecipientRoleAndIsReadFalseOrderByCreatedAtDesc(
            String recipientRole
    );

    List<TicketNotification> findByRecipientRoleOrderByCreatedAtDesc(
            String recipientRole
    );
}