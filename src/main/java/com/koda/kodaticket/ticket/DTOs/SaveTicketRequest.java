package com.koda.kodaticket.ticket.DTOs;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record SaveTicketRequest(
        @NotBlank(message = "Ticket name required") @Size(max = 100, message = "Ticket name cannot exceed 100 char") String name,

        @NotNull(message = "Price required") @DecimalMin(value = "0.01", inclusive = false, message = "Ticket price must be greater than zero") @Digits(integer = 12, fraction = 2, message = "Invalid ticket price precision") BigDecimal price,
        
        @NotNull(message = "Ticket stock is required") @PositiveOrZero(message = "Ticket stock can not be negative") @Max(value = 1000, message = "Ticket can not be more than 1000") int stock) {

}
