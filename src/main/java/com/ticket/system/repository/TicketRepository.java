package com.ticket.system.repository;

import com.ticket.system.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // =========================================================
    // EXISTING DASHBOARD COUNTS
    // =========================================================

    // Count OPEN tickets
    long countByStatusIgnoreCase(String status);

    // Count tickets by priority
    long countByPriorityIgnoreCase(String priority);

    // Count escalated tickets
    long countByEscalatedTrue();


    // =========================================================
    // SLA COUNTS
    // =========================================================

    // Count tickets whose SLA is breached
    @Query("""
            SELECT COUNT(t)
            FROM Ticket t
            WHERE t.dueAt IS NOT NULL
            AND t.dueAt < CURRENT_TIMESTAMP
            AND UPPER(t.status) NOT IN ('RESOLVED', 'CLOSED')
            """)
    long countSlaBreached();


    // Count tickets whose SLA is due within the next 1 hour
    @Query("""
            SELECT COUNT(t)
            FROM Ticket t
            WHERE t.dueAt IS NOT NULL
            AND t.dueAt >= CURRENT_TIMESTAMP
            AND t.dueAt <= CURRENT_TIMESTAMP + 1 HOUR
            AND UPPER(t.status) NOT IN ('RESOLVED', 'CLOSED')
            """)
    long countSlaDueSoon();


    // Count tickets whose SLA is on track
    // and not due within the next 1 hour
    @Query("""
            SELECT COUNT(t)
            FROM Ticket t
            WHERE t.dueAt IS NOT NULL
            AND t.dueAt > CURRENT_TIMESTAMP + 1 HOUR
            AND UPPER(t.status) NOT IN ('RESOLVED', 'CLOSED')
            """)
    long countSlaOnTrack();


    // =========================================================
    // AGENT WORKLOAD
    // =========================================================

    // Count all tickets assigned to a particular agent
    @Query("""
            SELECT COUNT(t)
            FROM Ticket t
            WHERE t.assignedTo = :agent
            """)
    long countByAssignedTo(@Param("agent") String agent);


    // Count OPEN tickets assigned to a particular agent
    @Query("""
            SELECT COUNT(t)
            FROM Ticket t
            WHERE t.assignedTo = :agent
            AND UPPER(t.status) = 'OPEN'
            """)
    long countOpenByAssignedTo(@Param("agent") String agent);


    // Count HIGH priority tickets assigned to a particular agent
    @Query("""
            SELECT COUNT(t)
            FROM Ticket t
            WHERE t.assignedTo = :agent
            AND UPPER(t.priority) = 'HIGH'
            """)
    long countHighPriorityByAssignedTo(
            @Param("agent") String agent
    );


    // Count escalated tickets assigned to a particular agent
    @Query("""
            SELECT COUNT(t)
            FROM Ticket t
            WHERE t.assignedTo = :agent
            AND t.escalated = true
            """)
    long countEscalatedByAssignedTo(
            @Param("agent") String agent
    );
}