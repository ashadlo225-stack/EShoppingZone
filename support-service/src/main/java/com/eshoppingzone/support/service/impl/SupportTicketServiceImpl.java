package com.eshoppingzone.support.service.impl;

import com.eshoppingzone.support.dto.CreateTicketRequest;
import com.eshoppingzone.support.dto.RespondTicketRequest;
import com.eshoppingzone.support.dto.TicketResponse;
import com.eshoppingzone.support.dto.TicketSummaryResponse;
import com.eshoppingzone.support.entity.SupportTicket;
import com.eshoppingzone.support.entity.TicketCategory;
import com.eshoppingzone.support.entity.TicketStatus;
import com.eshoppingzone.support.exception.InvalidRequestException;
import com.eshoppingzone.support.exception.ResourceNotFoundException;
import com.eshoppingzone.support.repository.SupportTicketRepository;
import com.eshoppingzone.support.service.SupportTicketService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class SupportTicketServiceImpl implements SupportTicketService {

    private static final Logger log = LoggerFactory.getLogger(SupportTicketServiceImpl.class);

    private final SupportTicketRepository repository;

    @Override
    @Transactional
    public TicketResponse createTicket(CreateTicketRequest request) {
        SupportTicket ticket = SupportTicket.builder()
                .customerId(request.getCustomerId())
                .customerName(request.getCustomerName())
                .customerEmail(request.getCustomerEmail())
                .orderId(request.getOrderId())
                .category(parseCategory(request.getCategory()))
                .subject(request.getSubject().trim())
                .message(request.getMessage().trim())
                .status(TicketStatus.OPEN)
                .build();
        SupportTicket saved = repository.save(ticket);
        log.info("New support ticket #{} submitted by customer {}", saved.getTicketId(), saved.getCustomerId());
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public TicketResponse getTicket(Long ticketId) {
        return toResponse(find(ticketId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TicketResponse> getTicketsByCustomer(Long customerId) {
        return repository.findByCustomerIdOrderByCreatedAtDesc(customerId).stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TicketResponse> getAllTickets(String status) {
        List<SupportTicket> tickets = (status == null || status.isBlank() || "ALL".equalsIgnoreCase(status))
                ? repository.findAllByOrderByCreatedAtDesc()
                : repository.findByStatusOrderByCreatedAtDesc(parseStatus(status));
        return tickets.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public TicketResponse respond(Long ticketId, RespondTicketRequest request) {
        SupportTicket ticket = find(ticketId);
        TicketStatus newStatus = parseStatus(request.getStatus());
        ticket.setStatus(newStatus);
        ticket.setAdminResponse(request.getAdminResponse().trim());
        ticket.setResolvedAt(newStatus.isTerminal() ? LocalDateTime.now() : null);
        log.info("Support ticket #{} moved to {}", ticketId, newStatus);
        return toResponse(repository.save(ticket));
    }

    @Override
    @Transactional(readOnly = true)
    public TicketSummaryResponse getSummary() {
        return TicketSummaryResponse.builder()
                .open(repository.countByStatus(TicketStatus.OPEN))
                .inProgress(repository.countByStatus(TicketStatus.IN_PROGRESS))
                .resolved(repository.countByStatus(TicketStatus.RESOLVED))
                .closed(repository.countByStatus(TicketStatus.CLOSED))
                .build();
    }

    private SupportTicket find(Long ticketId) {
        return repository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Support ticket #" + ticketId + " not found"));
    }

    private TicketCategory parseCategory(String value) {
        try {
            return TicketCategory.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new InvalidRequestException("Unknown ticket category: " + value);
        }
    }

    private TicketStatus parseStatus(String value) {
        try {
            return TicketStatus.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new InvalidRequestException("Unknown ticket status: " + value);
        }
    }

    private TicketResponse toResponse(SupportTicket t) {
        return TicketResponse.builder()
                .ticketId(t.getTicketId())
                .customerId(t.getCustomerId())
                .customerName(t.getCustomerName())
                .customerEmail(t.getCustomerEmail())
                .orderId(t.getOrderId())
                .category(t.getCategory().name())
                .subject(t.getSubject())
                .message(t.getMessage())
                .status(t.getStatus().name())
                .adminResponse(t.getAdminResponse())
                .createdAt(t.getCreatedAt())
                .resolvedAt(t.getResolvedAt())
                .build();
    }
}
