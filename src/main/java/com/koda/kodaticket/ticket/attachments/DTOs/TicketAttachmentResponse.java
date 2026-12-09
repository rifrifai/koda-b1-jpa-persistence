package com.koda.kodaticket.ticket.attachments.DTOs;

import java.time.Instant;
import java.util.UUID;

import com.koda.kodaticket.ticket.attachments.models.TicketAttachment;

public record TicketAttachmentResponse(
    UUID id,
    long ticketId,
    String originalFilename,
    String contentType,
    long fileSize,
    Instant createdAt
) {
    public static TicketAttachmentResponse from(
        TicketAttachment attachment
    ){
        return new TicketAttachmentResponse(
            attachment.id(),
            attachment.ticketId(),
            attachment.originalFilename(),
            attachment.contentType(),
            attachment.fileSize(),
            attachment.createdAt()
        );
    }
    
}
