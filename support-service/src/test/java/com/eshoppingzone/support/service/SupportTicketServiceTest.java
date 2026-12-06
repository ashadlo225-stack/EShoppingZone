package com.eshoppingzone.support.service;

import com.eshoppingzone.support.dto.CreateTicketRequest;
import com.eshoppingzone.support.dto.RespondTicketRequest;
import com.eshoppingzone.support.dto.TicketResponse;
import com.eshoppingzone.support.entity.SupportTicket;
import com.eshoppingzone.support.entity.TicketCategory;
import com.eshoppingzone.support.entity.TicketStatus;
import com.eshoppingzone.support.exception.InvalidRequestException;
import com.eshoppingzone.support.exception.ResourceNotFoundException;
import com.eshoppingzone.support.repository.SupportTicketRepository;
import com.eshoppingzone.support.service.impl.SupportTicketServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SupportTicketServiceTest {

    @Mock
    private SupportTicketRepository repository;

    @InjectMocks
    private SupportTicketServiceImpl service;

    private SupportTicket ticket(TicketStatus status) {
        return SupportTicket.builder()
                .ticketId(7L).customerId(2L).category(TicketCategory.PAYMENT)
                .subject("s").message("m").status(status).createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void createTicketStartsOpen() {
        when(repository.save(any(SupportTicket.class))).thenAnswer(inv -> inv.getArgument(0));

        TicketResponse response = service.createTicket(CreateTicketRequest.builder()
                .customerId(2L).category("payment").subject(" Hi ").message("Help").build());

        assertEquals("OPEN", response.getStatus());
        assertEquals("PAYMENT", response.getCategory());
        assertEquals("Hi", response.getSubject());
    }

    @Test
    void createTicketRejectsUnknownCategory() {
        assertThrows(InvalidRequestException.class, () -> service.createTicket(CreateTicketRequest.builder()
                .customerId(2L).category("nope").subject("s").message("m").build()));
    }

    @Test
    void respondResolvedStampsResolvedAt() {
        when(repository.findById(7L)).thenReturn(Optional.of(ticket(TicketStatus.OPEN)));
        when(repository.save(any(SupportTicket.class))).thenAnswer(inv -> inv.getArgument(0));

        TicketResponse response = service.respond(7L,
                RespondTicketRequest.builder().status("resolved").adminResponse("Done").build());

        assertEquals("RESOLVED", response.getStatus());
        assertNotNull(response.getResolvedAt());
    }

    @Test
    void respondInProgressClearsResolvedAt() {
        SupportTicket resolved = ticket(TicketStatus.RESOLVED);
        resolved.setResolvedAt(LocalDateTime.now());
        when(repository.findById(7L)).thenReturn(Optional.of(resolved));
        when(repository.save(any(SupportTicket.class))).thenAnswer(inv -> inv.getArgument(0));

        TicketResponse response = service.respond(7L,
                RespondTicketRequest.builder().status("IN_PROGRESS").adminResponse("Looking").build());

        assertNull(response.getResolvedAt());
    }

    @Test
    void getTicketThrowsWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getTicket(99L));
    }
}
