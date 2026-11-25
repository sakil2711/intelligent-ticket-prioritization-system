package com.ticket.system.service;

import com.ticket.system.entity.TicketAttachment;
import com.ticket.system.repository.TicketAttachmentRepository;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class TicketAttachmentService {

    private final TicketAttachmentRepository attachmentRepository;

    // Folder where uploaded files will be stored
    private final Path uploadDirectory =
            Paths.get("uploads/tickets");

    public TicketAttachmentService(
            TicketAttachmentRepository attachmentRepository) {

        this.attachmentRepository = attachmentRepository;

        try {
            Files.createDirectories(uploadDirectory);
        } catch (IOException e) {
            throw new RuntimeException(
                    "Could not create upload directory",
                    e
            );
        }
    }


    // =========================================================
    // UPLOAD ATTACHMENT
    // =========================================================

    public TicketAttachment uploadAttachment(
            Long ticketId,
            MultipartFile file,
            String uploadedBy) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "File cannot be empty"
            );
        }

        // Original file name
        String originalFileName =
                file.getOriginalFilename();

        if (originalFileName == null ||
                originalFileName.isBlank()) {

            throw new IllegalArgumentException(
                    "Invalid file name"
            );
        }

        // Create a unique stored file name
        String storedFileName =
                UUID.randomUUID()
                        + "_"
                        + Paths.get(originalFileName)
                        .getFileName()
                        .toString();

        // Final file location
        Path filePath =
                uploadDirectory.resolve(storedFileName);

        // Save physical file
        Files.copy(
                file.getInputStream(),
                filePath
        );

        // Save file information in database
        TicketAttachment attachment =
                new TicketAttachment();

        attachment.setTicketId(ticketId);

        attachment.setOriginalFileName(
                originalFileName
        );

        attachment.setStoredFileName(
                storedFileName
        );

        attachment.setFileType(
                file.getContentType() != null
                        ? file.getContentType()
                        : "application/octet-stream"
        );

        attachment.setFileSize(
                file.getSize()
        );

        attachment.setFilePath(
                filePath.toString()
        );

        attachment.setUploadedBy(
                uploadedBy
        );

        attachment.setUploadedAt(
                LocalDateTime.now()
        );

        return attachmentRepository.save(
                attachment
        );
    }


    // =========================================================
    // GET ATTACHMENTS FOR A TICKET
    // =========================================================

    public List<TicketAttachment> getAttachments(
            Long ticketId) {

        return attachmentRepository
                .findByTicketId(ticketId);
    }


    // =========================================================
    // GET ATTACHMENT FILE
    // =========================================================

    public Resource getAttachmentFile(
            Long attachmentId) throws IOException {

        TicketAttachment attachment =
                attachmentRepository.findById(attachmentId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Attachment not found: "
                                                + attachmentId
                                )
                        );

        Path filePath =
                Paths.get(attachment.getFilePath());

        if (!Files.exists(filePath)) {
            throw new IllegalArgumentException(
                    "Attachment file not found"
            );
        }

        Resource resource =
                new UrlResource(
                        filePath.toUri()
                );

        if (!resource.exists() ||
                !resource.isReadable()) {

            throw new IllegalArgumentException(
                    "Attachment file cannot be read"
            );
        }

        return resource;
    }
}