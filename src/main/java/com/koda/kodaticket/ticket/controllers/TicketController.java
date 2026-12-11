package com.koda.kodaticket.ticket.controllers;

import java.net.URI;
import java.util.Map;

import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import com.koda.kodaticket.ticket.DTOs.SaveTicketRequest;
import com.koda.kodaticket.ticket.DTOs.TicketPageResponse;
import com.koda.kodaticket.ticket.DTOs.TicketResponse;
import com.koda.kodaticket.ticket.exceptions.NotFoundException;
import com.koda.kodaticket.ticket.exceptions.TicketRuleViolationException;
import com.koda.kodaticket.ticket.services.TicketService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "Ticket", description = "Ticket Management API")
@RestController
@RequestMapping("/api/v1/tickets")
@RequiredArgsConstructor
public class TicketController {
    private final TicketService service;

    @Operation(summary = "Get ticket by ID", description = "Info Ticket by ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Ticket found"),
        @ApiResponse(responseCode = "400", description = "Invalid ticket ID", content = @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemDetail.class)
            )),
        @ApiResponse(responseCode = "404", description = "Ticket not found", content = @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemDetail.class)
            ))
    })

    @GetMapping("/{id}")
    public ResponseEntity<TicketResponse> findById(@PathVariable @Positive long id) {
        if (id <= 0) return ResponseEntity.badRequest().build();
        return ResponseEntity.of(
                service.findById(id).map(TicketResponse::from));
    }

    @GetMapping
    public ResponseEntity<TicketPageResponse> findPage(
            @RequestParam(name = "afterId", defaultValue = "0") @PositiveOrZero long afterId,

            @RequestParam(name = "size", defaultValue = "10") @Min(1) @Max(50) int size) {
        var page = service.findPage(afterId, size);
        var response = TicketPageResponse.from(page);

        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<TicketResponse> create(
            @Valid @RequestBody SaveTicketRequest request) {
        var ticket = service.create(request.name(), request.price(), request.stock());

        URI location = UriComponentsBuilder
                .fromPath("/api/v1/tickets/{id}")
                .buildAndExpand(ticket.getId())
                .toUri();
                
        return ResponseEntity.created(location).body(TicketResponse.from(ticket));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TicketResponse> update(
            @PathVariable("id") @Positive long id,
            @Valid @RequestBody SaveTicketRequest req) {
        return ResponseEntity.of(service.update(id, req.name(), req.price(), req.stock()).map(TicketResponse::from));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable("id") @Positive long id) {
        boolean deleted = service.deleteById(id);
        if (!deleted) throw new NotFoundException(id);
        
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(TicketRuleViolationException.class)
    public ResponseEntity<Map<String, String>> handleBusinessRule(TicketRuleViolationException e) {
        return ResponseEntity.status(422).body(Map.of("message", e.getMessage()));
    }
}
