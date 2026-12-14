package com.koda.kodaticket.ticket.attachments.repositories;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.stereotype.Repository;

import com.koda.kodaticket.ticket.attachments.models.TicketAttachment;

@Repository
public class InMemoryAttachmentRepo implements AttachmentRepo{
    private final ConcurrentMap<UUID, TicketAttachment> attachments = new ConcurrentHashMap<>();

    // ==== atomic insert by uuid =====
    @Override
    public boolean insertIfAbsent(TicketAttachment attachment) {
        return attachments.putIfAbsent(attachment.id(), attachment) == null;
    }

    @Override
    public Optional<TicketAttachment> findById(UUID fileId) {
        return  Optional.ofNullable(attachments.get(fileId));
    }
    
}
