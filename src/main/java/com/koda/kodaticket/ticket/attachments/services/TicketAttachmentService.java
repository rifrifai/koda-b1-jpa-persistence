package com.koda.kodaticket.ticket.attachments.services;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.Semaphore;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.koda.kodaticket.storage.config.FileStorageProperties;
import com.koda.kodaticket.storage.exceptions.AttachmentException;
import com.koda.kodaticket.storage.services.FileStorageService;
import com.koda.kodaticket.storage.services.FileValidationService;
import com.koda.kodaticket.ticket.attachments.models.AttachmentDownload;
import com.koda.kodaticket.ticket.attachments.models.TicketAttachment;
import com.koda.kodaticket.ticket.attachments.repositories.AttachmentRepo;
import com.koda.kodaticket.ticket.exceptions.NotFoundException;
import com.koda.kodaticket.ticket.repositories.TicketRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketAttachmentService {
    private final Logger log = LoggerFactory.getLogger(TicketAttachmentService.class);
    private final TicketRepository ticketRepo;
    private final AttachmentRepo attachmentRepo;
    private final FileValidationService validationService;
    private final FileStorageService storageService;
    private final FileStorageProperties properties;
    private final Semaphore processingPermits = new Semaphore(4); // maksimal 4 proses staging dan validaton bersamaan utk setiap instance app

    public TicketAttachment upload(long ticketId, MultipartFile file) {
        requireTicket(ticketId); // 1. memastikan ticket tersedia
        var allowedType = validationService.validateRequest(file); // 2. melakukan validasi awal
        // 3. membatasi concurrent file processing
        if (!processingPermits.tryAcquire())
            throw new AttachmentException(HttpStatus.SERVICE_UNAVAILABLE, "File processing is busy, please try again later");
    
        Path stagedFile = null;
        try {
            // 4. membuat temporary staging file
            stagedFile = Files.createTempFile("kodastore-upload-", ".tmp");

            // 5. menyalin file dengan batas ukuran aktual
            long actualSize = copyBounded(file, stagedFile);

            // 6. memeriksa tipe dan struktur file
            validationService.validateContent(stagedFile, allowedType);

            // 7. membuat identifier dari server
            UUID fileId = UUID.randomUUID();

            // 8. menyimpan metadata sbg immutable object
            var attachment = new TicketAttachment(
                fileId, ticketId, file.getOriginalFilename(), allowedType.contentType(), actualSize, Instant.now()
            );

            // 9. menyimpan file yg sudah divalidasi
            storageService.store(fileId, stagedFile);

            // 10. menyimpan metadata
            try {
                if (!attachmentRepo.insertIfAbsent(attachment))
                    throw new IllegalStateException("Attachment identifier already exists");
            } catch (RuntimeException e) {

                // compensation jika metadata gagal disimpan
                try {

                    storageService.delete(fileId);
                } catch (IOException cleanupError) {

                    e.addSuppressed(cleanupError);
                    log.error("Attachment compensation failed", cleanupError);
                }

                throw e;
            }

            log.info("Attachment uploaded: fileId={}, ticketId={}, size={}", fileId, ticketId, actualSize);

            return attachment;
        } catch (IOException e) {

            throw new UncheckedIOException("Unable to process attachment", e);
        } finally {

            // 11. bersihkan temporary file
            cleanup(stagedFile);

            // 12. kembalikan permit meskipun proses gagal
            processingPermits.release();
        }
    }

    public AttachmentDownload download(long ticketId, UUID fileId){

        // memastikan ticket masih tersedia
        requireTicket(ticketId);

        // mencari metadata dan memastikan file milik ticket
        TicketAttachment attachment = attachmentRepo.findById(fileId)
                                                    .filter(item -> item.ticketId() == ticketId)
                                                    .orElseThrow(() -> new AttachmentException(HttpStatus.NOT_FOUND, "Attachment not found"));

        try {

            // mengambil resource file berdasarkan UUID
            Resource resource = storageService.load(attachment.id());

            return new AttachmentDownload(attachment, resource);
        } catch (IOException e){
            throw new UncheckedIOException("Unable to load attachment", e);
        }
    }

    // ====== HELPER =======
    private void requireTicket(long ticketId) {
        if (ticketId <= 0)
            throw new AttachmentException(HttpStatus.BAD_REQUEST, "Invalid ticket ID");

        ticketRepo.findById(ticketId)
                    .orElseThrow(() -> new NotFoundException(ticketId));
    }

    private long copyBounded(
        MultipartFile file,
        Path destination
    ) throws IOException {
        long total = 0;
        long maximum = properties.maxFileSizeBytes();

        try (
            InputStream input = file.getInputStream();
            OutputStream output = Files.newOutputStream(destination)
        ){
            // tidak membaca seluruh file ke memory
            byte[] buffer = new byte[8192];
            
            int bytesRead;
            while ((bytesRead = input.read(buffer)) != -1) {
                
                // memastikan byte aktual tidak melebihi limit
                if (bytesRead > maximum - total)
                    throw new AttachmentException(HttpStatus.CONTENT_TOO_LARGE, "File exceeds maximum allowed size");

                output.write(buffer, 0, bytesRead);
                total += bytesRead;
            }
        }

        if (total == 0)
            throw new AttachmentException(HttpStatus.BAD_REQUEST, "File must not be empty");

        return total;
    }

    private void cleanup(Path stagedFile) {
        if (stagedFile == null)
            return;

        try {
            Files.deleteIfExists(stagedFile);
        } catch (IOException e) {
            log.warn("Unable to clean upload staging file", e);
        }
    }
}
