package com.eshoppingzone.support.service;

import com.eshoppingzone.support.dto.CreateTicketRequest;
import com.eshoppingzone.support.dto.RespondTicketRequest;
import com.eshoppingzone.support.dto.TicketResponse;
import com.eshoppingzone.support.dto.TicketSummaryResponse;

import java.util.List;

public interface SupportTicketService {

    TicketResponse createTicket(CreateTicketRequest request);

    TicketResponse getTicket(Long ticketId);

    List<TicketResponse> getTicketsByCustomer(Long customerId);

    /** All tickets, newest first; a null or blank status means no filtering. */
    List<TicketResponse> getAllTickets(String status);

    TicketResponse respond(Long ticketId, RespondTicketRequest request);

    TicketSummaryResponse getSummary();
}
