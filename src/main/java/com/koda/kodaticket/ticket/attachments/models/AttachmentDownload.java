package com.koda.kodaticket.ticket.attachments.models;

import org.springframework.core.io.Resource;

public record AttachmentDownload(
    TicketAttachment metadata,
    Resource resource
) {
}
