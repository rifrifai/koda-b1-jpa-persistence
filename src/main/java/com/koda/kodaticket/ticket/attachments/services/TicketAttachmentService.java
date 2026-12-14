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
import com.koda.kodaticket.ticket.exceptions.NotFoundException;
import com.koda.kodaticket.ticket.repositories.TicketRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class TicketAttachmentService {

    private final TicketRepository ticketRepo;
    private final AttachmentMetadataService metadataService;
    private final FileValidationService validationService;
    private final FileStorageService storageService;
    private final FileStorageProperties properties;
    private final Semaphore processingPermits = new Semaphore(4); // maksimal 4 proses staging dan validaton bersamaan
                                                                  // utk setiap instance app

    public TicketAttachment upload(long ticketId, MultipartFile file) {
        requireTicket(ticketId); // 1. memastikan ticket tersedia
        var allowedType = validationService.validateRequest(file); // 2. melakukan validasi awal

        // 3. membatasi concurrent file processing
        if (!processingPermits.tryAcquire())
            throw new AttachmentException(HttpStatus.SERVICE_UNAVAILABLE,
                    "File processing is busy, please try again later");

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
                    fileId, ticketId, file.getOriginalFilename(), allowedType.contentType(), actualSize, Instant.now());

            // 9. menyimpan file yg sudah divalidasi
            storageService.store(fileId, stagedFile);

            TicketAttachment savedAttachment;
            try {

                // 10. Transaction metadata dimulai pada bean yang berbeda
                savedAttachment = metadataService.create(attachment);
            } catch (RuntimeException e) {

                // 11. Compensation setelah rollback ditangani AttachmentMetadataService.
                log.error("Attachment metadata transaction failed: fileId={}", fileId, e);
                throw e;
            }

            log.info("Attachment uploaded: fileId={}, ticketId={}, size={}", fileId, ticketId, actualSize);

            return savedAttachment;
        } catch (IOException e) {

            throw new UncheckedIOException("Unable to process attachment", e);
        } finally {

            // 12. bersihkan temporary file
            cleanup(stagedFile);

            // 13. kembalikan permit meskipun proses gagal
            processingPermits.release();
        }
    }

    public AttachmentDownload download(long ticketId, UUID fileId) {

        // memastikan ticket masih tersedia
        requireTicket(ticketId);

        // mencari metadata dan memastikan file milik ticket
        TicketAttachment attachment = metadataService.find(fileId, ticketId)
                .orElseThrow(() -> new AttachmentException(HttpStatus.NOT_FOUND, "Attachment not found"));

        try {

            // mengambil resource file berdasarkan UUID
            Resource resource = storageService.load(attachment.getId());

            return new AttachmentDownload(attachment, resource);
        } catch (IOException e) {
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
            Path destination) throws IOException {

        long total = 0;
        long maximum = properties.maxFileSizeBytes();

        try (
                InputStream input = file.getInputStream();
                OutputStream output = Files.newOutputStream(destination)) {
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
