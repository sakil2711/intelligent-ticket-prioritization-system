package com.ticket.system.controller;

import com.ticket.system.entity.TicketAttachment;
import com.ticket.system.service.TicketAttachmentService;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/tickets")
@CrossOrigin(origins = "*")
public class TicketAttachmentController {

    private final TicketAttachmentService attachmentService;

    public TicketAttachmentController(
            TicketAttachmentService attachmentService) {

        this.attachmentService = attachmentService;
    }


    // =========================================================
    // UPLOAD ATTACHMENT
    // =========================================================

    @PostMapping("/{ticketId}/attachments")
    public ResponseEntity<TicketAttachment> uploadAttachment(
            @PathVariable Long ticketId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(
                    value = "uploadedBy",
                    required = false,
                    defaultValue = "Customer"
            ) String uploadedBy) throws IOException {

        TicketAttachment attachment =
                attachmentService.uploadAttachment(
                        ticketId,
                        file,
                        uploadedBy
                );

        return ResponseEntity.ok(attachment);
    }


    // =========================================================
    // GET ATTACHMENTS
    // =========================================================

    @GetMapping("/{ticketId}/attachments")
    public ResponseEntity<List<TicketAttachment>> getAttachments(
            @PathVariable Long ticketId) {

        return ResponseEntity.ok(
                attachmentService.getAttachments(ticketId)
        );
    }


    // =========================================================
    // VIEW / DOWNLOAD ATTACHMENT FILE
    // =========================================================

    @GetMapping("/attachments/{attachmentId}/file")
    public ResponseEntity<Resource> getAttachmentFile(
            @PathVariable Long attachmentId) throws IOException {

        // Get the actual file
        Resource resource =
                attachmentService.getAttachmentFile(
                        attachmentId
                );

        // Default content type
        MediaType mediaType =
                MediaType.APPLICATION_OCTET_STREAM;

        // Try to determine content type from the file
        try {
            String contentType =
                    resource.getURL()
                            .openConnection()
                            .getContentType();

            if (contentType != null &&
                    !contentType.isBlank()) {

                mediaType =
                        MediaType.parseMediaType(
                                contentType
                        );
            }

        } catch (Exception ignored) {
            // Keep default content type
        }


        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline"
                )
                .body(resource);
    }
}