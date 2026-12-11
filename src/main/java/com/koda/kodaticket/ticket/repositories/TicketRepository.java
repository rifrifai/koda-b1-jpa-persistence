package com.koda.kodaticket.ticket.repositories;

// import java.math.BigDecimal;
import java.util.List;
// import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodaticket.ticket.entities.Ticket;

// ======== IN MEMORY REPOSITORY =========
// public interface TicketRepository {
//     List<Ticket> findAfter(long afterId, int limit);
//     Optional<Ticket> findById(long id);
//     Ticket create(String name, BigDecimal price, int stock);
//     boolean insertIfAbsent(Ticket ticket);
//     Optional<Ticket> update(Ticket ticket);
//     boolean deleteById(long id);
// }

// ======= JPA ORM =======
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    
    // SELECT * FROM products WHERE id > ? ORDER BY id ASC LIMIT ?
    List<Ticket> findByIdGreaterThanOrderByIdAsc(Long afterId, Pageable pageable);
}