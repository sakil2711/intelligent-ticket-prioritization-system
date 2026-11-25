
package com.ticket.system.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String priority;

    private String status;

    private Integer slaHours;

    private LocalDateTime createdAt;

    private LocalDateTime dueAt;

    // Indicates whether the ticket has been escalated
    private Boolean escalated = false;

    // Support agent assigned to the ticket
    private String assignedTo;

    // Customer name displayed in the dashboard
    private String customerName;

    // Registered customer who owns this ticket
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private AppUser customer;

    // Duplicate ticket information
    private Boolean isDuplicate = false;

    private Long similarTicketId;

    private String similarTicketTitle;

    private Double duplicateSimilarity;

    // Default constructor
    public Ticket() {
    }

    // Constructor
    public Ticket(
            String title,
            String description,
            String priority,
            String status) {

        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = status;
    }

    // ID
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    // TITLE
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    // DESCRIPTION
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    // PRIORITY
    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    // STATUS
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // SLA HOURS
    public Integer getSlaHours() {
        return slaHours;
    }

    public void setSlaHours(Integer slaHours) {
        this.slaHours = slaHours;
    }

    // CREATED AT
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // DUE AT
    public LocalDateTime getDueAt() {
        return dueAt;
    }

    public void setDueAt(LocalDateTime dueAt) {
        this.dueAt = dueAt;
    }

    // ESCALATED
    public Boolean getEscalated() {
        return escalated;
    }

    public void setEscalated(Boolean escalated) {
        this.escalated = escalated;
    }

    // ASSIGNED TO
    public String getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }

    // CUSTOMER NAME
    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    // REGISTERED CUSTOMER
    public AppUser getCustomer() {
        return customer;
    }

    public void setCustomer(AppUser customer) {
        this.customer = customer;
    }

    // IS DUPLICATE
    public Boolean getIsDuplicate() {
        return isDuplicate;
    }

    public void setIsDuplicate(Boolean isDuplicate) {
        this.isDuplicate = isDuplicate;
    }

    // SIMILAR TICKET ID
    public Long getSimilarTicketId() {
        return similarTicketId;
    }

    public void setSimilarTicketId(Long similarTicketId) {
        this.similarTicketId = similarTicketId;
    }

    // SIMILAR TICKET TITLE
    public String getSimilarTicketTitle() {
        return similarTicketTitle;
    }

    public void setSimilarTicketTitle(String similarTicketTitle) {
        this.similarTicketTitle = similarTicketTitle;
    }

    // DUPLICATE SIMILARITY
    public Double getDuplicateSimilarity() {
        return duplicateSimilarity;
    }

    public void setDuplicateSimilarity(Double duplicateSimilarity) {
        this.duplicateSimilarity = duplicateSimilarity;
    }
}
