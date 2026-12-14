package com.koda.kodaticket.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import com.koda.kodaticket.ticket.repositories.InMemoryTicketRepo;
import com.koda.kodaticket.ticket.repositories.TicketRepository;

@Configuration(proxyBeanMethods = false)
@Profile("dev")
public class BeanResolutionDemoConfig {
    @Bean // mendaftarkan object sbg repo kedua
    public TicketRepository demoTicketRepo(){
        return new InMemoryTicketRepo();
    }
}
