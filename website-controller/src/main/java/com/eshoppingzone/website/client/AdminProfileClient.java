package com.eshoppingzone.website.client;

import com.eshoppingzone.website.dto.AdminAuditLogDto;
import com.eshoppingzone.website.dto.ApiResponse;
import com.eshoppingzone.website.dto.UserProfileDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "admin-profile-client", url = "${services.profile-service.url:http://localhost:8081}")
public interface AdminProfileClient {

    // Customers
    @GetMapping("/api/admin/customers")
    ApiResponse<List<UserProfileDto>> getAllCustomers();

    @GetMapping("/api/admin/customers/{id}")
    ApiResponse<UserProfileDto> getCustomerById(@PathVariable("id") Long id);

    @GetMapping("/api/admin/customers/search")
    ApiResponse<List<UserProfileDto>> searchCustomers(@RequestParam(value = "keyword", required = false) String keyword);

    @PutMapping("/api/admin/customers/{id}/activate")
    ApiResponse<UserProfileDto> activateCustomer(@PathVariable("id") Long id, @RequestParam(value = "adminId", required = false) Long adminId);

    @PutMapping("/api/admin/customers/{id}/deactivate")
    ApiResponse<UserProfileDto> deactivateCustomer(@PathVariable("id") Long id, @RequestParam(value = "adminId", required = false) Long adminId);

    @PutMapping("/api/admin/customers/{id}/block")
    ApiResponse<UserProfileDto> blockCustomer(@PathVariable("id") Long id, @RequestParam(value = "adminId", required = false) Long adminId);

    // Merchants
    @GetMapping("/api/admin/merchants")
    ApiResponse<List<UserProfileDto>> getAllMerchants();

    @GetMapping("/api/admin/merchants/{id}")
    ApiResponse<UserProfileDto> getMerchantById(@PathVariable("id") Long id);

    @PutMapping("/api/admin/merchants/{id}/approve")
    ApiResponse<UserProfileDto> approveMerchant(@PathVariable("id") Long id, @RequestParam(value = "adminId", required = false) Long adminId);

    @PutMapping("/api/admin/merchants/{id}/reject")
    ApiResponse<UserProfileDto> rejectMerchant(@PathVariable("id") Long id, @RequestParam(value = "adminId", required = false) Long adminId);

    @PutMapping("/api/admin/merchants/{id}/activate")
    ApiResponse<UserProfileDto> activateMerchant(@PathVariable("id") Long id, @RequestParam(value = "adminId", required = false) Long adminId);

    @PutMapping("/api/admin/merchants/{id}/deactivate")
    ApiResponse<UserProfileDto> deactivateMerchant(@PathVariable("id") Long id, @RequestParam(value = "adminId", required = false) Long adminId);

    // Delivery Agents
    @GetMapping("/api/admin/delivery-agents")
    ApiResponse<List<UserProfileDto>> getAllDeliveryAgents();

    @GetMapping("/api/admin/delivery-agents/{id}")
    ApiResponse<UserProfileDto> getDeliveryAgentById(@PathVariable("id") Long id);

    @PostMapping("/api/admin/delivery-agents")
    ApiResponse<UserProfileDto> createDeliveryAgent(@RequestBody UserProfileDto request, @RequestParam(value = "adminId", required = false) Long adminId);

    @PutMapping("/api/admin/delivery-agents/{id}/activate")
    ApiResponse<UserProfileDto> activateDeliveryAgent(@PathVariable("id") Long id, @RequestParam(value = "adminId", required = false) Long adminId);

    @PutMapping("/api/admin/delivery-agents/{id}/deactivate")
    ApiResponse<UserProfileDto> deactivateDeliveryAgent(@PathVariable("id") Long id, @RequestParam(value = "adminId", required = false) Long adminId);

    // Audit Logs
    @GetMapping("/api/admin/audit-logs")
    ApiResponse<List<AdminAuditLogDto>> getAuditLogs();

    // All Users & Roles
    @GetMapping("/api/admin/users")
    ApiResponse<List<UserProfileDto>> getAllUsers();

    @PutMapping("/api/admin/users/{id}/role")
    ApiResponse<UserProfileDto> updateUserRole(@PathVariable("id") Long id, @RequestParam("role") String role, @RequestParam(value = "adminId", required = false) Long adminId);

    @PutMapping("/api/admin/users/{id}/status")
    ApiResponse<UserProfileDto> updateUserStatus(@PathVariable("id") Long id, @RequestParam("status") String status, @RequestParam(value = "adminId", required = false) Long adminId);
}
