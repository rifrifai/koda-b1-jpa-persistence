package com.koda.kodaticket.ticket.repositories;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodaticket.ticket.entities.Ticket;

// ======= JPA ORM =======
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // SELECT * FROM products WHERE id > ? ORDER BY id ASC LIMIT ?
    List<Ticket> findByIdGreaterThanOrderByIdAsc(Long afterId, Pageable pageable);
}