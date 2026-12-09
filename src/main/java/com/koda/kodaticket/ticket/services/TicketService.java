package com.koda.kodaticket.ticket.services;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

// import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.koda.kodaticket.common.aspect.TrackExecutionTime;
import com.koda.kodaticket.ticket.config.TicketProperties;
import com.koda.kodaticket.ticket.entities.Ticket;
import com.koda.kodaticket.ticket.entities.TicketPage;
import com.koda.kodaticket.ticket.exceptions.InvalidOperationException;
import com.koda.kodaticket.ticket.exceptions.TicketRuleViolationException;
import com.koda.kodaticket.ticket.repositories.TicketRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketService {
    private final TicketRepository repo;
    private final TicketProperties properties;

    // ====== Bean Resolution =======
    // public TicketService(@Qualifier("demoTicketRepo") TicketRepository repo, TicketProperties properties) {
    //     this.repo = repo;
    //     this.properties = properties;
    // }

    public Optional<Ticket> findByIdViaSelfInvocation(long id) {
        return this.findById(id);
    }

    @TrackExecutionTime
    public Optional<Ticket> findById(long id) {
        if (id <= 0)
            throw new InvalidOperationException("ID must be greater than 0");

        return repo.findById(id);
    }

    @TrackExecutionTime
    public TicketPage findPage(long afterId, int size) {
        if (afterId < 0)
            throw new InvalidOperationException("cannot be negative");
        if (size < 1 || size > properties.maxPageSize())
            throw new InvalidOperationException("Page size must be between 1 - 100");

        List<Ticket> results = repo.findAfter(afterId, size + 1);
        boolean hasMore = results.size() > size;
        List<Ticket> items = hasMore ? results.subList(0, size) : results;
        Long nextCursor = hasMore ? items.getLast().id() : null;

        return new TicketPage(items, nextCursor);
    }

    @TrackExecutionTime
    public Ticket create(String name, BigDecimal price, int stock) {
        validatePrice(price);
        String normalizedName = normalizeName(name);
        return repo.create(normalizedName, price, stock);
    }

    @TrackExecutionTime
    public Optional<Ticket> update(
            long id, String name, BigDecimal price, int stock) {
        validateId(id);
        validatePrice(price);
        Ticket replacement = new Ticket(id, normalizeName(name), price, stock);

        return repo.update(replacement);
    }

    @TrackExecutionTime
    public boolean deleteById(long id) {
        validateId(id);
        return repo.deleteById(id);
    }

    // ===== HELPER ======

    private void validatePrice(BigDecimal price) {
        if (price == null || price.compareTo(properties.minPrice()) < 0)
            throw new TicketRuleViolationException("Minimum ticket price is IDR 1000");
    }

    private String normalizeName(String name) {
        return name == null ? null : name.strip();
    }

    private void validateId(long id) {
        if (id <= 0)
            throw new InvalidOperationException("Ticket ID <= 0");
    }
}
