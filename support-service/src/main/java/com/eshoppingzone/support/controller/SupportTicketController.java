package com.eshoppingzone.support.controller;

import com.eshoppingzone.support.dto.ApiResponse;
import com.eshoppingzone.support.dto.CreateTicketRequest;
import com.eshoppingzone.support.dto.RespondTicketRequest;
import com.eshoppingzone.support.dto.TicketResponse;
import com.eshoppingzone.support.dto.TicketSummaryResponse;
import com.eshoppingzone.support.service.SupportTicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/support/tickets")
@RequiredArgsConstructor
@Tag(name = "Support Tickets", description = "Customer support desk")
public class SupportTicketController {

    private final SupportTicketService ticketService;

    @PostMapping
    @Operation(summary = "Raise a new support ticket")
    public ResponseEntity<ApiResponse<TicketResponse>> create(@Valid @RequestBody CreateTicketRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Ticket created", ticketService.createTicket(request)));
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "List the tickets of one customer, newest first")
    public ResponseEntity<ApiResponse<List<TicketResponse>>> byCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(ApiResponse.ok(ticketService.getTicketsByCustomer(customerId)));
    }

    @GetMapping("/admin")
    @Operation(summary = "Admin desk: all tickets, optionally filtered by status")
    public ResponseEntity<ApiResponse<List<TicketResponse>>> all(@RequestParam(required = false) String status) {
        return ResponseEntity.ok(ApiResponse.ok(ticketService.getAllTickets(status)));
    }

    @GetMapping("/admin/summary")
    @Operation(summary = "Admin desk: ticket counts per status")
    public ResponseEntity<ApiResponse<TicketSummaryResponse>> summary() {
        return ResponseEntity.ok(ApiResponse.ok(ticketService.getSummary()));
    }

    @GetMapping("/{ticketId}")
    @Operation(summary = "Get one ticket")
    public ResponseEntity<ApiResponse<TicketResponse>> get(@PathVariable Long ticketId) {
        return ResponseEntity.ok(ApiResponse.ok(ticketService.getTicket(ticketId)));
    }

    @PutMapping("/{ticketId}/respond")
    @Operation(summary = "Admin reply that also moves the ticket to a new status")
    public ResponseEntity<ApiResponse<TicketResponse>> respond(@PathVariable Long ticketId,
                                                              @Valid @RequestBody RespondTicketRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Ticket updated", ticketService.respond(ticketId, request)));
    }
}
