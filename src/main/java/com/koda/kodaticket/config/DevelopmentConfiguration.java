package com.koda.kodaticket.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.support.AopUtils;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import com.koda.kodaticket.ticket.config.TicketProperties;
import com.koda.kodaticket.ticket.services.TicketService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration(proxyBeanMethods = false)
@Profile("dev")
public class DevelopmentConfiguration {
    // private static final Logger log = LoggerFactory.getLogger(
    //     DevelopmentConfiguration.class
    // );

    @Bean
    public ApplicationRunner developmentStartupLogger(
        TicketProperties properties
    ){
        return args -> {
            log.info("Development environment is active");
            
            log.info("Ticket configuration: minPrice={}, maxPageSize={}", properties.minPrice(), properties.maxPageSize());
        };
    }

    @Bean
    @ConditionalOnProperty(
        prefix = "kodaticket.demo",
        name = "proxy-enabled",
        havingValue = "true"
    )
    public ApplicationRunner proxyDemonstration(TicketService ticketService){
        return args -> {
            log.info("[DEMO] Is AOP Proxy: {}", AopUtils.isAopProxy(ticketService)); // memeriksa apakah bean ini diterima aop proxy
            log.info("[DEMO] Is AOP Proxy: {}", AopUtils.isCglibProxy(ticketService)); // memeriksa apakah bean ini menggunakan cglib proxy

            // case 1
            log.info("[DEMO] Case 1: Direct proxy invocation");
            var directResult = ticketService.findById(1L);
            log.info("[DEMO] Case 1: Product found: {}", directResult);

            // case 2
            log.info("[DEMO] Case 2: Self-Invocation");
            var selfResult = ticketService.findByIdViaSelfInvocation(1L);
            log.info("[DEMO] Case 2: Product found:{}", selfResult.isPresent());
        };
    }
}
