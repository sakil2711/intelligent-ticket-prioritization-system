package com.ticket.system.dto;

import jakarta.validation.constraints.NotBlank;

public class TicketMessageRequest {

    @NotBlank(message = "Sender role is required")
    private String senderRole;

    @NotBlank(message = "Sender name is required")
    private String senderName;

    @NotBlank(message = "Message is required")
    private String message;

    public TicketMessageRequest() {
    }

    public String getSenderRole() {
        return senderRole;
    }

    public void setSenderRole(String senderRole) {
        this.senderRole = senderRole;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}