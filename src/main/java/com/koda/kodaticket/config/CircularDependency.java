package com.koda.kodaticket.config;

import org.springframework.context.annotation.Bean;

// @Configuration
// @Profile("dev")
public class CircularDependency {
    public record TicketDemo(FileDemo file) {
    }

    public record FileDemo(TicketDemo ticket) {
    }

    @Bean
    public TicketDemo ticketDemo(FileDemo file) {
        return new TicketDemo(file);
    }

    public FileDemo fileDemo(TicketDemo ticket) {
        return new FileDemo(ticket);
    }
}
