package com.koda.kodaticket.ticket.DTOs;

import java.math.BigDecimal;

import com.koda.kodaticket.ticket.entities.Ticket;

public record TicketResponse (
    long id,
    String name,
    BigDecimal price,
    boolean available
){
    public static TicketResponse from(Ticket ticket){
        return  new TicketResponse(ticket.getId(), ticket.getName(), ticket.getPrice(), ticket.getStock() > 0);
    }
}
