package com.ticket.system.dto;

public class AgentWorkloadResponse {

    private String agent;
    private long totalTickets;
    private long openTickets;
    private long highPriorityTickets;
    private long escalatedTickets;

    public AgentWorkloadResponse() {
    }

    public AgentWorkloadResponse(
            String agent,
            long totalTickets,
            long openTickets,
            long highPriorityTickets,
            long escalatedTickets) {

        this.agent = agent;
        this.totalTickets = totalTickets;
        this.openTickets = openTickets;
        this.highPriorityTickets = highPriorityTickets;
        this.escalatedTickets = escalatedTickets;
    }

    public String getAgent() {
        return agent;
    }

    public void setAgent(String agent) {
        this.agent = agent;
    }

    public long getTotalTickets() {
        return totalTickets;
    }

    public void setTotalTickets(long totalTickets) {
        this.totalTickets = totalTickets;
    }

    public long getOpenTickets() {
        return openTickets;
    }

    public void setOpenTickets(long openTickets) {
        this.openTickets = openTickets;
    }

    public long getHighPriorityTickets() {
        return highPriorityTickets;
    }

    public void setHighPriorityTickets(long highPriorityTickets) {
        this.highPriorityTickets = highPriorityTickets;
    }

    public long getEscalatedTickets() {
        return escalatedTickets;
    }

    public void setEscalatedTickets(long escalatedTickets) {
        this.escalatedTickets = escalatedTickets;
    }
}