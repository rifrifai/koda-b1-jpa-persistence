package com.koda.kodaticket.ticket.entities;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;

// ====== ENTITY Ticket In Memory =====
// public record Ticket (
//     @Positive (message = "Ticket ID must be greater than 0")
//     long id,
//     @NotBlank (message = "Event name required")
//     String name,
//     @NotNull (message = "Price required")
//     @DecimalMin (value = "0.0", inclusive = false, message = "Price <= 0")
//     BigDecimal price,
//     @Min (value = 0, message = "Ticket stock must be greater or equal than 0")
//     int Stock
// ){}

// === Entity Ticket JPA ORM ===
@Entity
@Data
@Table(name = "tickets")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotBlank(message = "Event name is required")
    @Size(max = 120)
    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @NotNull
    @DecimalMin("0.1")
    @Digits(integer = 12, fraction = 2)
    @Column(name = "price", nullable = false, precision = 14, scale = 2)
    private BigDecimal price;

    @PositiveOrZero
    @Max(1_000_000)
    @Column(name = "stock", nullable = false)
    private int stock;

    public Ticket(String name, BigDecimal price, int stock) {
        updateDetails(name, price, stock);
    }

    public void updateDetails(String name, BigDecimal price, int stock) {
        this.name = name;
        this.price = price;
        this.stock = stock;
    }
}