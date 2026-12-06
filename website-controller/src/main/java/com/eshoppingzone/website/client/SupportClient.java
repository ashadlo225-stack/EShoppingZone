package com.eshoppingzone.website.client;

import com.eshoppingzone.website.dto.ApiResponse;
import com.eshoppingzone.website.dto.SupportTicketDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@FeignClient(name = "support-client", url = "${services.support-service.url:http://localhost:8089}")
public interface SupportClient {

    @PostMapping("/api/support/tickets")
    ApiResponse<SupportTicketDto> createTicket(@RequestBody Map<String, Object> request);

    @GetMapping("/api/support/tickets/customer/{customerId}")
    ApiResponse<List<SupportTicketDto>> getTicketsByCustomer(@PathVariable("customerId") Long customerId);

    @GetMapping("/api/support/tickets/admin")
    ApiResponse<List<SupportTicketDto>> getAllTickets(@RequestParam(value = "status", required = false) String status);

    @PutMapping("/api/support/tickets/{ticketId}/respond")
    ApiResponse<SupportTicketDto> respond(@PathVariable("ticketId") Long ticketId,
                                          @RequestBody Map<String, Object> request);
}
