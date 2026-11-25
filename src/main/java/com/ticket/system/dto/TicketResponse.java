package com.ticket.system.dto;

import java.time.LocalDateTime;

public class TicketResponse {

    private Long id;
    private String title;
    private String description;
    private String priority;
    private String status;
    private Integer slaHours;
    private LocalDateTime createdAt;
    private LocalDateTime dueAt;
    private boolean escalated;
    private String assignedTo;

    // Customer information
    private String customerName;

    // Duplicate ticket fields
    private Boolean isDuplicate;
    private Long similarTicketId;
    private String similarTicketTitle;
    private Double duplicateSimilarity;


    // Default constructor
    public TicketResponse() {
    }


    // ID
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }


    // Title
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }


    // Description
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }


    // Priority
    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }


    // Status
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }


    // SLA Hours
    public Integer getSlaHours() {
        return slaHours;
    }

    public void setSlaHours(Integer slaHours) {
        this.slaHours = slaHours;
    }


    // Created At
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }


    // Due At
    public LocalDateTime getDueAt() {
        return dueAt;
    }

    public void setDueAt(LocalDateTime dueAt) {
        this.dueAt = dueAt;
    }


    // Escalated
    public boolean isEscalated() {
        return escalated;
    }

    public void setEscalated(boolean escalated) {
        this.escalated = escalated;
    }


    // Assigned To
    public String getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }


    // Customer Name
    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }


    // Duplicate
    public Boolean getIsDuplicate() {
        return isDuplicate;
    }

    public void setIsDuplicate(Boolean isDuplicate) {
        this.isDuplicate = isDuplicate;
    }


    // Similar Ticket ID
    public Long getSimilarTicketId() {
        return similarTicketId;
    }

    public void setSimilarTicketId(Long similarTicketId) {
        this.similarTicketId = similarTicketId;
    }


    // Similar Ticket Title
    public String getSimilarTicketTitle() {
        return similarTicketTitle;
    }

    public void setSimilarTicketTitle(String similarTicketTitle) {
        this.similarTicketTitle = similarTicketTitle;
    }


    // Duplicate Similarity
    public Double getDuplicateSimilarity() {
        return duplicateSimilarity;
    }

    public void setDuplicateSimilarity(Double duplicateSimilarity) {
        this.duplicateSimilarity = duplicateSimilarity;
    }
}