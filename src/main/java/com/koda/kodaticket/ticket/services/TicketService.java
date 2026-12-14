package com.koda.kodaticket.ticket.services;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.PageRequest;
// import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    public Optional<Ticket> findByIdViaSelfInvocation(long id) {
        return this.findById(id);
    }

    @TrackExecutionTime
    @Transactional(readOnly = true)
    public Optional<Ticket> findById(long id) {
        validateId(id);
        return repo.findById(id);
    }

    @TrackExecutionTime
    @Transactional(readOnly = true)
    public TicketPage findPage(long afterId, int size) {
        if (afterId < 0)
            throw new InvalidOperationException("cannot be negative");
        if (size < 1 || size > properties.maxPageSize())
            throw new InvalidOperationException("Page size must be between 1 - 100");

        var pageable = PageRequest.of(0, size + 1);

        List<Ticket> results = repo.findByIdGreaterThanOrderByIdAsc(afterId, pageable);

        boolean hasMore = results.size() > size;
        List<Ticket> items = hasMore ? results.subList(0, size) : results;
        Long nextCursor = hasMore ? items.getLast().getId() : null;

        return new TicketPage(items, nextCursor);
    }

    @TrackExecutionTime
    @Transactional
    public Ticket create(String name, BigDecimal price, int stock) {
        validatePrice(price);
        Ticket ticket = new Ticket(normalizeName(name), price, stock);

        return repo.save(ticket);
    }

    @TrackExecutionTime
    @Transactional
    public Optional<Ticket> update(
            long id, String name, BigDecimal price, int stock) {
        validateId(id);
        validatePrice(price);
    
        return repo.findById(id).map(ticket -> {
            ticket.updateDetails(normalizeName(name), price, stock);
            // return repo.save(ticket); // tanpa @Transactional
            return ticket;
        });
    }

    @TrackExecutionTime
    @Transactional
    public boolean deleteById(long id) {
        validateId(id);
        return repo.findById(id).map(ticket -> {
            repo.delete(ticket);
            return true;
            
        }).orElseThrow();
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
