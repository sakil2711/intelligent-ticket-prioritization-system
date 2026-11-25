package com.ticket.system.dto;

public class PriorityPredictionResponse {

    private String priority;
    private int slaHours;

    public PriorityPredictionResponse() {
    }

    public PriorityPredictionResponse(String priority, int slaHours) {
        this.priority = priority;
        this.slaHours = slaHours;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public int getSlaHours() {
        return slaHours;
    }

    public void setSlaHours(int slaHours) {
        this.slaHours = slaHours;
    }
}