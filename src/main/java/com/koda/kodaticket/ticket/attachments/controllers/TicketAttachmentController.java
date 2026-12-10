package com.koda.kodaticket.ticket.attachments.controllers;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;

import com.koda.kodaticket.ticket.attachments.DTOs.TicketAttachmentResponse;
import com.koda.kodaticket.ticket.attachments.services.TicketAttachmentService;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Profile("dev")
@Tag(name = "Ticket Attachment", description = "Ticket Upload & Download API")
@RestController
@RequestMapping("/api/v1/tickets/{ticketId}/attachments")
@RequiredArgsConstructor
public class TicketAttachmentController {
    private final TicketAttachmentService service;

    // ====== UPLOAD ATTACHMENT ======

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TicketAttachmentResponse> upload(
            @PathVariable("ticketId") long ticketId,
            @RequestParam("file") MultipartFile file) {
        // run business logic upload
        var attachment = service.upload(ticketId, file);

        // create url to access file
        URI location = UriComponentsBuilder
                .fromPath("/api/v1/tickets/{ticketId}" + "/attachments/{fileId}/download")
                .buildAndExpand(ticketId, attachment.id())
                .toUri();

        return ResponseEntity.created(location)
                .body(TicketAttachmentResponse
                        .from(attachment));
    }

    // ====== DOWNLOAD ATTACHMENT =======

    @GetMapping("/{fileId}/download")
    public ResponseEntity<Resource> download(
            @PathVariable("ticketId") long ticketId,
            @PathVariable("fileId") UUID fileId) {

        // get metadata and resource file
        var result = service.download(ticketId, fileId);
        var metadata = result.metadata();

        // set filename when it is downloaded
        String disposition = ContentDisposition
                .attachment()
                .filename(metadata.originalFilename(), StandardCharsets.UTF_8)
                .build()
                .toString();

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(metadata.contentType()))
                .contentLength(metadata.fileSize())
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition)
                //.header("X-Content-Type-Options", "nosniff") di comment karena sudah ada di SecurityHeadersFilter
                .cacheControl(CacheControl.noStore())
                .body(result.resource());

        // contentType untuk set tipe file
        // contentLength untuk set ukuran file
        // header pertama untuk menginstruksikan browser untuk download
        // header kedua mencegah MIME type sniffing
        // cacheControl untuk mencegah penyimpanan response pada cache
        // body untuk mengirimkan resource file
    }

}
