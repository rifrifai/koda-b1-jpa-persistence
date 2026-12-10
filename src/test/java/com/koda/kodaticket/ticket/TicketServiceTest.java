package com.koda.kodaticket.ticket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.koda.kodaticket.ticket.config.TicketProperties;
import com.koda.kodaticket.ticket.entities.Ticket;
import com.koda.kodaticket.ticket.repositories.TicketRepository;
import com.koda.kodaticket.ticket.services.TicketService;

@ExtendWith(MockitoExtension.class)
public class TicketServiceTest {

    @Mock
    private TicketRepository repository;
    private TicketService service;

    @BeforeEach
    void setup() {
        TicketProperties properties = new TicketProperties(new BigDecimal("1000"), 20);

        service = new TicketService(repository, properties);
    }

    @Test
    void shouldReturnTicketWhenIdExists() {
        Ticket ticket = new Ticket(
                1L, "Doomsday", new BigDecimal("300000"), 5);

        when(repository.findById(1L)).thenReturn(Optional.of(ticket));

        Optional<Ticket> result = service.findById(1L);

        assertTrue(result.isPresent());
        assertEquals(ticket, result.orElseThrow());

        verify(repository).findById(1L);
    }

    @Test
    void shouldReturnEmptyWhenProductDoesNotExists() {
        // arrange
        when(repository.findById(999L)).thenReturn(Optional.empty());

        // act
        Optional<Ticket> result = service.findById(999L);

        // assert
        assertTrue(result.isEmpty());
        verify(repository).findById(999L);
    }

}
