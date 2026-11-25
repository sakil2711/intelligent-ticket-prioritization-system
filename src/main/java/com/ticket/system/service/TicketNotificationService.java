package com.ticket.system.service;

import com.ticket.system.entity.TicketNotification;
import com.ticket.system.repository.TicketNotificationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TicketNotificationService {

    private final TicketNotificationRepository notificationRepository;

    public TicketNotificationService(
            TicketNotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public TicketNotification createNotification(
            Long ticketId,
            String recipientRole,
            String title,
            String message) {

        TicketNotification notification = new TicketNotification();

        notification.setTicketId(ticketId);
        notification.setRecipientRole(recipientRole);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setIsRead(false);
        notification.setCreatedAt(LocalDateTime.now());

        return notificationRepository.save(notification);
    }

    public List<TicketNotification> getNotifications(String recipientRole) {
        return notificationRepository
                .findByRecipientRoleOrderByCreatedAtDesc(recipientRole);
    }

    public List<TicketNotification> getUnreadNotifications(String recipientRole) {
        return notificationRepository
                .findByRecipientRoleAndIsReadFalseOrderByCreatedAtDesc(
                        recipientRole
                );
    }

    public TicketNotification markAsRead(Long id) {

        TicketNotification notification = notificationRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Notification not found"));

        notification.setIsRead(true);

        return notificationRepository.save(notification);
    }
}