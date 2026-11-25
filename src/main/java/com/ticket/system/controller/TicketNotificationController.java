package com.ticket.system.controller;

import com.ticket.system.entity.TicketNotification;
import com.ticket.system.service.TicketNotificationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notifications")
@CrossOrigin(origins = "*")
public class TicketNotificationController {

    private final TicketNotificationService notificationService;

    public TicketNotificationController(
            TicketNotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // Get all notifications for a role
    @GetMapping
    public List<TicketNotification> getNotifications(
            @RequestParam(defaultValue = "CUSTOMER") String role) {

        return notificationService.getNotifications(role);
    }

    // Get only unread notifications
    @GetMapping("/unread")
    public List<TicketNotification> getUnreadNotifications(
            @RequestParam(defaultValue = "CUSTOMER") String role) {

        return notificationService.getUnreadNotifications(role);
    }

    // Mark notification as read
    @PatchMapping("/{id}/read")
    public TicketNotification markAsRead(@PathVariable Long id) {

        return notificationService.markAsRead(id);
    }
}