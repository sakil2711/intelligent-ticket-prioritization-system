package com.ticket.system.service;

import com.ticket.system.dto.DashboardResponse;
import com.ticket.system.repository.TicketRepository;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final TicketRepository ticketRepository;

    public DashboardService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    // Get dashboard statistics
    public DashboardResponse getDashboard() {

        DashboardResponse response = new DashboardResponse();

        // Total tickets
        response.setTotalTickets(
                ticketRepository.count()
        );

        // Open tickets
        response.setOpenTickets(
                ticketRepository.countByStatusIgnoreCase("OPEN")
        );

        // Priority counts
        response.setHighPriority(
                ticketRepository.countByPriorityIgnoreCase("HIGH")
        );

        response.setMediumPriority(
                ticketRepository.countByPriorityIgnoreCase("MEDIUM")
        );

        response.setLowPriority(
                ticketRepository.countByPriorityIgnoreCase("LOW")
        );

        // SLA statistics
        response.setSlaBreached(
                ticketRepository.countSlaBreached()
        );

        response.setSlaOnTrack(
                ticketRepository.countSlaOnTrack()
        );

        // Escalated tickets
        response.setEscalated(
                ticketRepository.countByEscalatedTrue()
        );

        return response;
    }
}