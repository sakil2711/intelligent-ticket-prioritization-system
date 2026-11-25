package com.ticket.system.service;

import com.ticket.system.entity.Ticket;
import com.ticket.system.repository.TicketRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SlaMonitoringService {

    private static final Logger logger =
            LoggerFactory.getLogger(SlaMonitoringService.class);

    private final TicketRepository ticketRepository;

    public SlaMonitoringService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    // Check SLA every 1 minute
    @Scheduled(fixedRate = 60000)
    public void monitorSla() {

        logger.debug("Starting SLA monitoring check...");

        List<Ticket> tickets = ticketRepository.findAll();

        LocalDateTime now = LocalDateTime.now();

        for (Ticket ticket : tickets) {

            // Skip completed tickets
            if ("RESOLVED".equalsIgnoreCase(ticket.getStatus())
                    || "CLOSED".equalsIgnoreCase(ticket.getStatus())) {

                logger.debug(
                        "Skipping completed ticket ID: {}",
                        ticket.getId()
                );

                continue;
            }

            // Skip tickets without SLA due date
            if (ticket.getDueAt() == null) {

                logger.debug(
                        "Skipping ticket ID: {} because SLA due date is missing",
                        ticket.getId()
                );

                continue;
            }

            // Check whether SLA has been breached
            if (now.isAfter(ticket.getDueAt())) {

                // LOW -> MEDIUM
                if ("LOW".equalsIgnoreCase(ticket.getPriority())) {

                    ticket.setPriority("MEDIUM");
                    ticket.setSlaHours(24);
                    ticket.setEscalated(true);

                    // New SLA starts from current time
                    ticket.setDueAt(
                            now.plusHours(24)
                    );

                    logger.warn(
                            "SLA BREACHED - Ticket ID: {} | LOW -> MEDIUM | New SLA: 24 hours | Escalated: true",
                            ticket.getId()
                    );

                    ticketRepository.save(ticket);
                }

                // MEDIUM -> HIGH
                else if ("MEDIUM".equalsIgnoreCase(ticket.getPriority())) {

                    ticket.setPriority("HIGH");
                    ticket.setSlaHours(4);
                    ticket.setEscalated(true);

                    // New SLA starts from current time
                    ticket.setDueAt(
                            now.plusHours(4)
                    );

                    logger.warn(
                            "SLA BREACHED - Ticket ID: {} | MEDIUM -> HIGH | New SLA: 4 hours | Escalated: true",
                            ticket.getId()
                    );

                    ticketRepository.save(ticket);
                }

                // HIGH -> remains HIGH
                else if ("HIGH".equalsIgnoreCase(ticket.getPriority())) {

                    ticket.setEscalated(true);

                    logger.warn(
                            "SLA BREACHED - Ticket ID: {} | Priority already HIGH | Escalated: true",
                            ticket.getId()
                    );

                    ticketRepository.save(ticket);
                }
            }
        }

        logger.debug("SLA monitoring check completed.");
    }
}