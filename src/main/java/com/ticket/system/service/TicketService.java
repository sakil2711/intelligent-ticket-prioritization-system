
package com.ticket.system.service;

import com.ticket.system.dto.DeleteTicketResponse;
import com.ticket.system.dto.DuplicateCheckResponse;
import com.ticket.system.dto.SlaStatusResponse;
import com.ticket.system.dto.TicketRequest;
import com.ticket.system.dto.TicketResponse;
import com.ticket.system.entity.AppUser;
import com.ticket.system.entity.Ticket;
import com.ticket.system.exception.TicketNotFoundException;
import com.ticket.system.prediction.PriorityPredictor;
import com.ticket.system.repository.AppUserRepository;
import com.ticket.system.repository.TicketRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final AppUserRepository appUserRepository;
    private final PriorityPredictor priorityPredictor;
    private final RestClient restClient;
    private final EmailService emailService;

    public TicketService(
            TicketRepository ticketRepository,
            AppUserRepository appUserRepository,
            PriorityPredictor priorityPredictor,
            EmailService emailService) {

        this.ticketRepository = ticketRepository;
        this.appUserRepository = appUserRepository;
        this.priorityPredictor = priorityPredictor;
        this.emailService = emailService;

        this.restClient = RestClient.builder()
                .baseUrl("http://127.0.0.1:5000")
                .build();
    }

    // GET THE AUTHENTICATED USER
    private AppUser getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || "anonymousUser".equals(authentication.getName())) {

            throw new AccessDeniedException(
                    "Please log in to continue."
            );
        }

        return appUserRepository
                .findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new AccessDeniedException(
                        "Authenticated user account was not found."
                ));
    }

    private boolean isAgent(AppUser user) {
        return "AGENT".equalsIgnoreCase(user.getRole());
    }

    // ENSURE THE USER CAN ACCESS THIS TICKET
    private void checkTicketAccess(Ticket ticket, AppUser user) {

        if (isAgent(user)) {
            return;
        }

        if (!"CUSTOMER".equalsIgnoreCase(user.getRole())
                || ticket.getCustomer() == null
                || !ticket.getCustomer().getId().equals(user.getId())) {

            throw new AccessDeniedException(
                    "You are not allowed to access this ticket."
            );
        }
    }

    // CREATE TICKET
    public TicketResponse createTicket(TicketRequest request) {

        AppUser customer = getCurrentUser();

        if (!"CUSTOMER".equalsIgnoreCase(customer.getRole())) {
            throw new AccessDeniedException(
                    "Only customers can create tickets."
            );
        }

        Ticket ticket = new Ticket();

        ticket.setTitle(request.getTitle());
        ticket.setDescription(request.getDescription());

        // Never trust customer identity or role from the request body.
        ticket.setCustomer(customer);
        ticket.setCustomerName(customer.getFullName());

        // Customers cannot assign their own tickets to arbitrary agents.
        ticket.setAssignedTo(null);

        // AI priority and SLA prediction
        Map<String, Object> prediction =
                priorityPredictor.predict(
                        request.getTitle(),
                        request.getDescription()
                );

        String predictedPriority =
                prediction.get("priority").toString();

        int predictedSlaHours =
                Integer.parseInt(
                        prediction.get("sla_hours").toString()
                );

        ticket.setPriority(predictedPriority);
        ticket.setSlaHours(predictedSlaHours);

        // Duplicate detection
        try {
            DuplicateCheckResponse duplicateCheck =
                    checkDuplicate(
                            request.getTitle(),
                            request.getDescription()
                    );

            ticket.setIsDuplicate(duplicateCheck.isDuplicate());
            ticket.setSimilarTicketId(
                    duplicateCheck.getSimilarTicketId()
            );
            ticket.setSimilarTicketTitle(
                    duplicateCheck.getSimilarTicketTitle()
            );
            ticket.setDuplicateSimilarity(
                    duplicateCheck.getSimilarity()
            );

        } catch (Exception e) {
            ticket.setIsDuplicate(false);
            ticket.setSimilarTicketId(null);
            ticket.setSimilarTicketTitle(null);
            ticket.setDuplicateSimilarity(0.0);

            System.err.println(
                    "Duplicate detection unavailable: "
                            + e.getMessage()
            );
        }

        ticket.setStatus("OPEN");
        ticket.setEscalated(false);

        LocalDateTime now = LocalDateTime.now();
        ticket.setCreatedAt(now);
        ticket.setDueAt(now.plusHours(ticket.getSlaHours()));

        // Save the ticket before attempting email delivery.
        Ticket savedTicket = ticketRepository.save(ticket);

        sendTicketCreatedEmail(savedTicket, customer.getEmail());

        return toResponse(savedTicket);
    }

    // SEND TICKET CREATION EMAIL
    private void sendTicketCreatedEmail(
            Ticket ticket,
            String recipientEmail) {

        try {
            emailService.sendTicketCreatedEmail(
                    recipientEmail,
                    ticket.getId(),
                    ticket.getTitle(),
                    ticket.getPriority(),
                    ticket.getSlaHours(),
                    ticket.getDueAt() != null
                            ? ticket.getDueAt().toString()
                            : "Not available",
                    ticket.getStatus()
            );

            System.out.println(
                    "Ticket creation email sent for ticket #"
                            + ticket.getId()
            );

        } catch (Exception e) {
            // Email failure must not undo the saved ticket.
            System.err.println(
                    "Ticket was saved, but email delivery failed: "
                            + e.getMessage()
            );
        }
    }

    // CHECK DUPLICATE TICKET
    public DuplicateCheckResponse checkDuplicate(
            String title,
            String description) {

        List<Ticket> tickets = ticketRepository.findAll();

        Map<String, Object> request = new HashMap<>();
        request.put("title", title);
        request.put("description", description);

        List<Map<String, Object>> existingTickets =
                new ArrayList<>();

        for (Ticket ticket : tickets) {
            Map<String, Object> ticketData = new HashMap<>();
            ticketData.put("id", ticket.getId());
            ticketData.put("title", ticket.getTitle());
            ticketData.put("description", ticket.getDescription());
            existingTickets.add(ticketData);
        }

        request.put("existingTickets", existingTickets);

        Map<String, Object> response = restClient.post()
                .uri("/check-duplicate")
                .body(request)
                .retrieve()
                .body(Map.class);

        DuplicateCheckResponse result =
                new DuplicateCheckResponse();

        if (response == null) {
            result.setDuplicate(false);
            result.setSimilarity(0.0);
            result.setSimilarTicketId(null);
            result.setSimilarTicketTitle(null);
            result.setThreshold(70.0);
            return result;
        }

        Object duplicateValue = response.get("isDuplicate");
        Object similarityValue = response.get("similarity");
        Object ticketIdValue = response.get("similarTicketId");
        Object ticketTitleValue = response.get("similarTicketTitle");
        Object thresholdValue = response.get("threshold");

        result.setDuplicate(
                duplicateValue != null
                        && Boolean.parseBoolean(
                        duplicateValue.toString()
                )
        );

        result.setSimilarity(
                similarityValue != null
                        ? Double.parseDouble(
                        similarityValue.toString()
                )
                        : 0.0
        );

        result.setSimilarTicketId(
                ticketIdValue != null
                        ? Long.parseLong(ticketIdValue.toString())
                        : null
        );

        result.setSimilarTicketTitle(
                ticketTitleValue != null
                        ? ticketTitleValue.toString()
                        : null
        );

        result.setThreshold(
                thresholdValue != null
                        ? Double.parseDouble(
                        thresholdValue.toString()
                )
                        : 70.0
        );

        return result;
    }

    // GET ALL TICKETS
    public List<TicketResponse> getAllTickets() {

        AppUser user = getCurrentUser();

        List<Ticket> tickets;

        if (isAgent(user)) {
            tickets = ticketRepository.findAll();
        } else if ("CUSTOMER".equalsIgnoreCase(user.getRole())) {
            tickets = ticketRepository.findAll()
                    .stream()
                    .filter(ticket ->
                            ticket.getCustomer() != null
                                    && ticket.getCustomer().getId()
                                    .equals(user.getId()))
                    .toList();
        } else {
            throw new AccessDeniedException(
                    "You are not allowed to view tickets."
            );
        }

        return tickets.stream()
                .map(this::toResponse)
                .toList();
    }

    // GET TICKET BY ID
    public TicketResponse getTicketById(Long id) {

        AppUser user = getCurrentUser();

        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));

        checkTicketAccess(ticket, user);

        return toResponse(ticket);
    }

    // DELETE TICKET
    public DeleteTicketResponse deleteTicket(Long id) {

        AppUser user = getCurrentUser();

        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));

        checkTicketAccess(ticket, user);

        ticketRepository.delete(ticket);

        return new DeleteTicketResponse(
                "Ticket deleted successfully",
                id
        );
    }

    // UPDATE TICKET
    public TicketResponse updateTicket(
            Long id,
            TicketRequest request) {

        AppUser user = getCurrentUser();

        Ticket existingTicket = ticketRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));

        checkTicketAccess(existingTicket, user);

        existingTicket.setTitle(request.getTitle());
        existingTicket.setDescription(request.getDescription());

        // Only agents can assign tickets to support staff.
        if (isAgent(user)) {
            existingTicket.setAssignedTo(request.getAssignedTo());
        }

        // Keep the stored owner and customer name unchanged.
        Map<String, Object> prediction =
                priorityPredictor.predict(
                        request.getTitle(),
                        request.getDescription()
                );

        String predictedPriority =
                prediction.get("priority").toString();

        int predictedSlaHours =
                Integer.parseInt(
                        prediction.get("sla_hours").toString()
                );

        existingTicket.setPriority(predictedPriority);
        existingTicket.setSlaHours(predictedSlaHours);

        try {
            DuplicateCheckResponse duplicateCheck =
                    checkDuplicate(
                            request.getTitle(),
                            request.getDescription()
                    );

            existingTicket.setIsDuplicate(
                    duplicateCheck.isDuplicate()
            );
            existingTicket.setSimilarTicketId(
                    duplicateCheck.getSimilarTicketId()
            );
            existingTicket.setSimilarTicketTitle(
                    duplicateCheck.getSimilarTicketTitle()
            );
            existingTicket.setDuplicateSimilarity(
                    duplicateCheck.getSimilarity()
            );

        } catch (Exception e) {
            System.err.println(
                    "Duplicate detection unavailable during update: "
                            + e.getMessage()
            );
        }

        if (existingTicket.getCreatedAt() != null) {
            existingTicket.setDueAt(
                    existingTicket.getCreatedAt()
                            .plusHours(existingTicket.getSlaHours())
            );
        }

        Ticket updatedTicket =
                ticketRepository.save(existingTicket);

        return toResponse(updatedTicket);
    }

    // UPDATE TICKET STATUS
    public TicketResponse updateStatus(Long id, String status) {

        AppUser user = getCurrentUser();

        if (!isAgent(user)) {
            throw new AccessDeniedException(
                    "Only support agents can change ticket status."
            );
        }

        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));

        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException(
                    "Status cannot be empty"
            );
        }

        String newStatus = status.toUpperCase();

        if (!newStatus.equals("OPEN")
                && !newStatus.equals("IN_PROGRESS")
                && !newStatus.equals("RESOLVED")
                && !newStatus.equals("CLOSED")) {

            throw new IllegalArgumentException(
                    "Invalid status. Use OPEN, IN_PROGRESS, RESOLVED or CLOSED"
            );
        }

        ticket.setStatus(newStatus);

        if (newStatus.equals("RESOLVED")
                || newStatus.equals("CLOSED")) {
            ticket.setEscalated(false);
        }

        Ticket updatedTicket = ticketRepository.save(ticket);

        return toResponse(updatedTicket);
    }

    // GET SLA STATUS
    public SlaStatusResponse getSlaStatus(Long id) {

        AppUser user = getCurrentUser();

        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));

        checkTicketAccess(ticket, user);

        String slaStatus;

        if ("RESOLVED".equalsIgnoreCase(ticket.getStatus())
                || "CLOSED".equalsIgnoreCase(ticket.getStatus())) {

            slaStatus = "COMPLETED";

        } else if (ticket.getDueAt() == null) {

            slaStatus = "SLA_NOT_AVAILABLE";

        } else {
            LocalDateTime now = LocalDateTime.now();

            if (now.isAfter(ticket.getDueAt())) {
                slaStatus = "BREACHED";
            } else if (now.plusHours(1).isAfter(ticket.getDueAt())) {
                slaStatus = "DUE_SOON";
            } else {
                slaStatus = "ON_TRACK";
            }
        }

        SlaStatusResponse response = new SlaStatusResponse();

        response.setTicketId(ticket.getId());
        response.setPriority(ticket.getPriority());
        response.setSlaHours(ticket.getSlaHours());
        response.setDueAt(ticket.getDueAt());
        response.setSlaStatus(slaStatus);

        return response;
    }

    // CONVERT ENTITY TO RESPONSE DTO
    private TicketResponse toResponse(Ticket ticket) {

        TicketResponse response = new TicketResponse();

        response.setId(ticket.getId());
        response.setTitle(ticket.getTitle());
        response.setDescription(ticket.getDescription());
        response.setPriority(ticket.getPriority());
        response.setStatus(ticket.getStatus());
        response.setSlaHours(ticket.getSlaHours());
        response.setCreatedAt(ticket.getCreatedAt());
        response.setDueAt(ticket.getDueAt());
        response.setEscalated(ticket.getEscalated());
        response.setAssignedTo(ticket.getAssignedTo());
        response.setCustomerName(ticket.getCustomerName());

        response.setIsDuplicate(ticket.getIsDuplicate());
        response.setSimilarTicketId(ticket.getSimilarTicketId());
        response.setSimilarTicketTitle(
                ticket.getSimilarTicketTitle()
        );
        response.setDuplicateSimilarity(
                ticket.getDuplicateSimilarity()
        );

        return response;
    }

    public TicketResponse assignTicket(Long ticketId, String agentEmail) {

        AppUser currentUser = getCurrentUser();

        if (!isAgent(currentUser)) {
            throw new AccessDeniedException(
                    "Only support agents can assign tickets.");
        }

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));

        if (agentEmail == null || agentEmail.isBlank()) {
            ticket.setAssignedTo(null);
        } else {
            AppUser agent = appUserRepository
                    .findByEmailIgnoreCase(agentEmail.trim())
                    .filter(AppUser::isEnabled)
                    .filter(user -> "AGENT".equalsIgnoreCase(user.getRole()))
                    .orElseThrow(() -> new IllegalArgumentException(
                            "The selected agent does not exist or is disabled."));

            // Keep the existing String field compatible with your dashboard.
            ticket.setAssignedTo(agent.getFullName());
        }

        Ticket savedTicket = ticketRepository.save(ticket);
        return toResponse(savedTicket);
    }

}
