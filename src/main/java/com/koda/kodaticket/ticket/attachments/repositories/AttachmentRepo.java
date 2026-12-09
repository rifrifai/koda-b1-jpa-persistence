package com.koda.kodaticket.ticket.attachments.repositories;

import java.util.Optional;
import java.util.UUID;

import com.koda.kodaticket.ticket.attachments.models.TicketAttachment;

public interface AttachmentRepo {
    boolean insertIfAbsent(TicketAttachment attachment);
    Optional<TicketAttachment> findById(UUID fileId);
}
