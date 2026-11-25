package com.ticket.system.dto;

public class DeleteTicketResponse {

    private String message;
    private Long ticketId;

    public DeleteTicketResponse() {
    }

    public DeleteTicketResponse(String message, Long ticketId) {
        this.message = message;
        this.ticketId = ticketId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Long getTicketId() {
        return ticketId;
    }

    public void setTicketId(Long ticketId) {
        this.ticketId = ticketId;
    }
}