
package com.ticket.system.service;

import com.ticket.system.dto.AgentWorkloadResponse;
import com.ticket.system.entity.AppUser;
import com.ticket.system.repository.AppUserRepository;
import com.ticket.system.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class AgentWorkloadService {

    private final TicketRepository ticketRepository;
    private final AppUserRepository appUserRepository;

    public AgentWorkloadService(
            TicketRepository ticketRepository,
            AppUserRepository appUserRepository) {
        this.ticketRepository = ticketRepository;
        this.appUserRepository = appUserRepository;
    }

    /**
     * Calculate workload for an agent.
     * The assignedTo field currently stores the agent's full name.
     */
    public AgentWorkloadResponse getAgentWorkload(String agent) {

        long totalTickets =
                ticketRepository.countByAssignedTo(agent);

        long openTickets =
                ticketRepository.countOpenByAssignedTo(agent);

        long highPriorityTickets =
                ticketRepository.countHighPriorityByAssignedTo(agent);

        long escalatedTickets =
                ticketRepository.countEscalatedByAssignedTo(agent);

        return new AgentWorkloadResponse(
                agent,
                totalTickets,
                openTickets,
                highPriorityTickets,
                escalatedTickets
        );
    }

    /**
     * Return all enabled support agents, ordered by open workload.
     */
    @Transactional(readOnly = true)
    public List<AgentWorkloadResponse> getAllAgentWorkloads() {

        List<AppUser> agents = appUserRepository.findAll()
                .stream()
                .filter(user ->
                        user.isEnabled()
                                && "AGENT".equalsIgnoreCase(user.getRole()))
                .toList();

        return agents.stream()
                .map(agent -> getAgentWorkload(agent.getFullName()))
                .sorted(Comparator.comparingLong(
                        AgentWorkloadResponse::getOpenTickets))
                .toList();
    }

    /**
     * Recommend the enabled agent with the fewest open tickets.
     */
    public String recommendLeastLoadedAgent() {

        return getAllAgentWorkloads()
                .stream()
                .min(Comparator.comparingLong(
                        AgentWorkloadResponse::getOpenTickets))
                .map(AgentWorkloadResponse::getAgent)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "No enabled agent accounts are available."));
    }

    /**
     * Verify an authenticated account is an enabled support agent.
     */
    public boolean isAgentEmail(String email) {

        if (email == null || email.isBlank()) {
            return false;
        }

        return appUserRepository.findByEmailIgnoreCase(email.trim())
                .filter(AppUser::isEnabled)
                .map(user ->
                        "AGENT".equalsIgnoreCase(user.getRole()))
                .orElse(false);
    }
}
