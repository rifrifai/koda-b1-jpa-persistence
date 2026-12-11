package com.koda.kodaticket.ticket.repositories;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import com.koda.kodaticket.ticket.entities.Ticket;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Repository
@Primary
public class InMemoryTicketRepo implements TicketRepository {
    private static final Logger log = LoggerFactory.getLogger(InMemoryTicketRepo.class);

    private final ConcurrentNavigableMap<Long, Ticket> tickets = new ConcurrentSkipListMap<>(
            Map.of(
                    1L, new Ticket(1L, "Lengserkan Pascabowo", new BigDecimal("100000"), 3),
                    2L, new Ticket(2L, "Roadmap Java Developer", new BigDecimal("150000"), 99),
                    3L, new Ticket(3L, "Clean Architecture", new BigDecimal("500000"), 7)));

    private final AtomicLong lastId = new AtomicLong(tickets.lastKey());

    @PostConstruct
    void initSeedData() {
        log.info("Ticket repository initialized with {} tickets", tickets.size());
    }

    @PostConstruct
    void initialize() {
        log.info("Ticket repository initialized with {} tickets", tickets.size());
    }

    @PreDestroy
    public void shutDown() {
        log.info("Ticket repository shutting down..");
    }

    @Override
    public Optional<Ticket> findById(long id) {
        return Optional.ofNullable(tickets.get(id));
    }

    @Override
    public List<Ticket> findAfter(long afterId, int limit) {
        if (afterId < 0 || limit < 1 || limit > 51)
            throw new IllegalArgumentException("Invalid pagination parameter");

        return tickets.tailMap(afterId, false)
                .values()
                .stream()
                .limit(limit)
                .toList();
    }

    @Override
    public Ticket create(String name, BigDecimal price, int stock) {
        Ticket ticket;
        do {
            long id = lastId.incrementAndGet();
            ticket = new Ticket(id, name, price, stock);
        } while (!insertIfAbsent(ticket));

        return ticket;
    }

    // ==== Atomic Insert =====
    @Override
    public boolean insertIfAbsent(Ticket ticket) {
        Objects.requireNonNull(ticket, "Ticket is required");
        boolean inserted = tickets.putIfAbsent(ticket.id(), ticket) == null;
        if (inserted)
            lastId.accumulateAndGet(ticket.id(), Math::max);

        return inserted;
    }

    @Override
    public Optional<Ticket> update(Ticket ticket) {
        Objects.requireNonNull(ticket, "Ticket is required");

        Ticket prev = tickets.replace(ticket.id(), ticket);
        return prev == null ? Optional.empty() : Optional.of(ticket);
    }

    @Override
    public boolean deleteById(long id) {
        return tickets.remove(id) != null;
    }
}
