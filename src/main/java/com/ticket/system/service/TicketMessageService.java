package com.ticket.system.service;

import com.ticket.system.dto.TicketMessageRequest;
import com.ticket.system.dto.TicketMessageResponse;
import com.ticket.system.entity.Ticket;
import com.ticket.system.entity.TicketMessage;
import com.ticket.system.exception.TicketNotFoundException;
import com.ticket.system.repository.TicketMessageRepository;
import com.ticket.system.repository.TicketRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TicketMessageService {

    private final TicketMessageRepository ticketMessageRepository;
    private final TicketRepository ticketRepository;
    private final TicketNotificationService ticketNotificationService;

    public TicketMessageService(
            TicketMessageRepository ticketMessageRepository,
            TicketRepository ticketRepository,
            TicketNotificationService ticketNotificationService) {

        this.ticketMessageRepository = ticketMessageRepository;
        this.ticketRepository = ticketRepository;
        this.ticketNotificationService = ticketNotificationService;
    }

    // =========================================================
    // GET ALL MESSAGES FOR A TICKET
    // =========================================================

    public List<TicketMessageResponse> getMessages(Long ticketId) {

        // First check whether ticket exists
        if (!ticketRepository.existsById(ticketId)) {
            throw new TicketNotFoundException(ticketId);
        }

        return ticketMessageRepository
                .findByTicketIdOrderByCreatedAtAsc(ticketId)
                .stream()
                .map(this::toResponse)
                .toList();
    }


    // =========================================================
    // SEND MESSAGE
    // =========================================================

    public TicketMessageResponse sendMessage(
            Long ticketId,
            TicketMessageRequest request) {

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(
                        () -> new TicketNotFoundException(ticketId)
                );

        TicketMessage message = new TicketMessage();

        message.setTicket(ticket);

        message.setSenderRole(
                request.getSenderRole().toUpperCase()
        );

        message.setSenderName(
                request.getSenderName()
        );

        message.setMessage(
                request.getMessage()
        );

        message.setCreatedAt(
                LocalDateTime.now()
        );

        // Save the message
        TicketMessage savedMessage =
                ticketMessageRepository.save(message);


        // =========================================================
        // CREATE CUSTOMER NOTIFICATION WHEN AGENT REPLIES
        // =========================================================

        if ("AGENT".equalsIgnoreCase(
                savedMessage.getSenderRole())) {

            String agentName =
                    savedMessage.getSenderName();

            ticketNotificationService.createNotification(
                    ticketId,
                    "CUSTOMER",
                    "New reply on your ticket",
                    agentName + " replied to your ticket."
            );
        }


        return toResponse(savedMessage);
    }


    // =========================================================
    // CONVERT ENTITY TO RESPONSE
    // =========================================================

    private TicketMessageResponse toResponse(
            TicketMessage message) {

        TicketMessageResponse response =
                new TicketMessageResponse();

        response.setId(
                message.getId()
        );

        response.setTicketId(
                message.getTicket().getId()
        );

        response.setSenderRole(
                message.getSenderRole()
        );

        response.setSenderName(
                message.getSenderName()
        );

        response.setMessage(
                message.getMessage()
        );

        response.setCreatedAt(
                message.getCreatedAt()
        );

        return response;
    }
}