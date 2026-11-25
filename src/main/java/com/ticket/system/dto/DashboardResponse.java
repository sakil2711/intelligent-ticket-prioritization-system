package com.ticket.system.dto;

public class DashboardResponse {

    private long totalTickets;
    private long openTickets;

    private long highPriority;
    private long mediumPriority;
    private long lowPriority;

    private long slaBreached;
    private long slaDueSoon;
    private long slaOnTrack;

    private long escalated;

    public DashboardResponse() {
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

    public long getHighPriority() {
        return highPriority;
    }

    public void setHighPriority(long highPriority) {
        this.highPriority = highPriority;
    }

    public long getMediumPriority() {
        return mediumPriority;
    }

    public void setMediumPriority(long mediumPriority) {
        this.mediumPriority = mediumPriority;
    }

    public long getLowPriority() {
        return lowPriority;
    }

    public void setLowPriority(long lowPriority) {
        this.lowPriority = lowPriority;
    }

    public long getSlaBreached() {
        return slaBreached;
    }

    public void setSlaBreached(long slaBreached) {
        this.slaBreached = slaBreached;
    }

    public long getSlaDueSoon() {
        return slaDueSoon;
    }

    public void setSlaDueSoon(long slaDueSoon) {
        this.slaDueSoon = slaDueSoon;
    }

    public long getSlaOnTrack() {
        return slaOnTrack;
    }

    public void setSlaOnTrack(long slaOnTrack) {
        this.slaOnTrack = slaOnTrack;
    }

    public long getEscalated() {
        return escalated;
    }

    public void setEscalated(long escalated) {
        this.escalated = escalated;
    }
}