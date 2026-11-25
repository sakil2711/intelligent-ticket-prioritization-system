package com.ticket.system.controller;

import com.ticket.system.dto.DeleteTicketResponse;
import com.ticket.system.dto.DuplicateCheckResponse;
import com.ticket.system.dto.SlaStatusResponse;
import com.ticket.system.dto.TicketRequest;
import com.ticket.system.dto.TicketResponse;
import com.ticket.system.dto.TicketStatusRequest;
import com.ticket.system.service.TicketService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/tickets")
public class TicketController {

    private final TicketService ticketService;


    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }


    // =========================================================
    // CREATE TICKET
    // =========================================================

    @PostMapping
    public TicketResponse createTicket(
            @Valid @RequestBody TicketRequest request) {

        return ticketService.createTicket(request);
    }


    // =========================================================
    // CHECK DUPLICATE TICKET
    // =========================================================

    @PostMapping("/check-duplicate")
    public DuplicateCheckResponse checkDuplicate(
            @RequestBody Map<String, String> request) {

        String title =
                request.getOrDefault("title", "");

        String description =
                request.getOrDefault("description", "");

        return ticketService.checkDuplicate(
                title,
                description
        );
    }


    // =========================================================
    // GET ALL TICKETS
    // =========================================================

    @GetMapping
    public List<TicketResponse> getAllTickets() {

        return ticketService.getAllTickets();
    }


    // =========================================================
    // GET TICKET BY ID
    // =========================================================

    @GetMapping("/{id}")
    public TicketResponse getTicketById(
            @PathVariable Long id) {

        return ticketService.getTicketById(id);
    }


    // =========================================================
    // DELETE TICKET
    // =========================================================

    @DeleteMapping("/{id}")
    public DeleteTicketResponse deleteTicket(
            @PathVariable Long id) {

        return ticketService.deleteTicket(id);
    }


    // =========================================================
    // UPDATE TICKET
    // =========================================================

    @PutMapping("/{id}")
    public TicketResponse updateTicket(
            @PathVariable Long id,
            @Valid @RequestBody TicketRequest request) {

        return ticketService.updateTicket(
                id,
                request
        );
    }


    // =========================================================
    // UPDATE TICKET STATUS
    // =========================================================

    @PatchMapping("/{id}/status")
    public TicketResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody TicketStatusRequest request) {

        return ticketService.updateStatus(
                id,
                request.getStatus()
        );
    }


    // =========================================================
    // GET SLA STATUS
    // =========================================================

    @GetMapping("/{id}/sla-status")
    public SlaStatusResponse getSlaStatus(
            @PathVariable Long id) {

        return ticketService.getSlaStatus(id);
    }

    @PatchMapping("/{id}/assign")
    public TicketResponse assignTicket(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {

        return ticketService.assignTicket(
                id,
                request.get("agentEmail")
        );
    }

}