
package com.ticket.system.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String fromEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendTicketCreatedEmail(
            String recipientEmail,
            Long ticketId,
            String title,
            String priority,
            Integer slaHours,
            String dueAt,
            String status) {

        if (recipientEmail == null || recipientEmail.isBlank()) {
            throw new IllegalArgumentException(
                    "Recipient email cannot be empty"
            );
        }

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromEmail);
        message.setTo(recipientEmail);
        message.setSubject(
                "Ticket Created Successfully - #" + ticketId
        );

        message.setText(
                "Hello,\n\n" +
                        "Your support ticket has been created successfully.\n\n" +
                        "Ticket ID: #" + ticketId + "\n" +
                        "Title: " + title + "\n" +
                        "Priority: " + priority + "\n" +
                        "SLA: " + slaHours + " hours\n" +
                        "Due date: " + dueAt + "\n" +
                        "Status: " + status + "\n\n" +
                        "Please keep your ticket ID for future reference.\n\n" +
                        "Regards,\n" +
                        "Intelligent Ticket Support Team"
        );

        try {
            mailSender.send(message);
            System.out.println(
                    "Ticket confirmation email sent to "
                            + recipientEmail
            );
        } catch (MailException e) {
            System.err.println(
                    "Failed to send ticket confirmation email: "
                            + e.getMessage()
            );
            throw e;
        }
    }
}
