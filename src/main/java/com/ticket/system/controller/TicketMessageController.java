package com.ticket.system.controller;

import com.ticket.system.dto.TicketMessageRequest;
import com.ticket.system.dto.TicketMessageResponse;
import com.ticket.system.service.TicketMessageService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tickets/{ticketId}/messages")
public class TicketMessageController {

    private final TicketMessageService ticketMessageService;

    public TicketMessageController(
            TicketMessageService ticketMessageService) {

        this.ticketMessageService = ticketMessageService;
    }


    // =========================================================
    // GET CONVERSATION
    // =========================================================

    @GetMapping
    public List<TicketMessageResponse> getMessages(
            @PathVariable Long ticketId) {

        return ticketMessageService.getMessages(ticketId);
    }


    // =========================================================
    // SEND MESSAGE
    // =========================================================

    @PostMapping
    public TicketMessageResponse sendMessage(
            @PathVariable Long ticketId,
            @Valid @RequestBody TicketMessageRequest request) {

        return ticketMessageService.sendMessage(
                ticketId,
                request
        );
    }
}