package com.eshoppingzone.profile.controller;

import com.eshoppingzone.profile.dto.ApiResponse;
import com.eshoppingzone.profile.dto.UserProfileRequest;
import com.eshoppingzone.profile.dto.UserProfileResponse;
import com.eshoppingzone.profile.entity.*;
import com.eshoppingzone.profile.exception.ResourceNotFoundException;
import com.eshoppingzone.profile.mapper.ProfileMapper;
import com.eshoppingzone.profile.repository.AdminAuditLogRepository;
import com.eshoppingzone.profile.repository.UserProfileRepository;
import com.eshoppingzone.profile.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Admin Profile APIs", description = "Administration of Customers, Merchants, Delivery Agents, and Audit Logs")
public class AdminProfileController {

    private static final Logger log = LoggerFactory.getLogger(AdminProfileController.class);

    private final UserProfileRepository profileRepository;
    private final ProfileMapper profileMapper;
    private final ProfileService profileService;
    private final AdminAuditLogRepository auditLogRepository;

    private void recordAudit(Long adminId, String action, String entityType, Long entityId, String description) {
        try {
            AdminAuditLog audit = AdminAuditLog.builder()
                    .adminId(adminId != null ? adminId : 1L)
                    .action(action)
                    .entityType(entityType)
                    .entityId(entityId)
                    .description(description)
                    .timestamp(LocalDateTime.now())
                    .build();
            auditLogRepository.save(audit);
        } catch (Exception e) {
            log.error("Failed to persist admin audit log: {}", e.getMessage());
        }
    }

    // ================= CUSTOMERS =================

    @GetMapping("/customers")
    @Operation(summary = "Get all customer profiles")
    public ResponseEntity<ApiResponse<List<UserProfileResponse>>> getAllCustomers() {
        List<UserProfileResponse> customers = profileRepository.findByRole(Role.CUSTOMER)
                .stream()
                .map(profileMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok("Customers retrieved successfully", customers));
    }

    @GetMapping("/customers/{id}")
    @Operation(summary = "Get customer details by profile ID")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getCustomerById(@PathVariable Long id) {
        UserProfile customer = profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found with ID: " + id));
        return ResponseEntity.ok(ApiResponse.ok("Customer details retrieved", profileMapper.toResponse(customer)));
    }

    @GetMapping("/customers/search")
    @Operation(summary = "Search customers by keyword (ID, name, email, mobile)")
    public ResponseEntity<ApiResponse<List<UserProfileResponse>>> searchCustomers(@RequestParam(value = "keyword", required = false) String keyword) {
        List<UserProfile> all = profileRepository.findByRole(Role.CUSTOMER);
        if (keyword == null || keyword.isBlank()) {
            return ResponseEntity.ok(ApiResponse.ok("Customers retrieved", all.stream().map(profileMapper::toResponse).collect(Collectors.toList())));
        }
        String kw = keyword.trim().toLowerCase();
        List<UserProfileResponse> filtered = all.stream()
                .filter(u -> (u.getProfileId() != null && String.valueOf(u.getProfileId()).contains(kw)) ||
                        (u.getFullName() != null && u.getFullName().toLowerCase().contains(kw)) ||
                        (u.getEmail() != null && u.getEmail().toLowerCase().contains(kw)) ||
                        (u.getMobileNumber() != null && String.valueOf(u.getMobileNumber()).contains(kw)))
                .map(profileMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok("Customer search results", filtered));
    }

    @PutMapping("/customers/{id}/activate")
    @Operation(summary = "Activate customer account")
    public ResponseEntity<ApiResponse<UserProfileResponse>> activateCustomer(
            @PathVariable Long id,
            @RequestParam(value = "adminId", required = false, defaultValue = "1") Long adminId) {
        UserProfile customer = profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));
        customer.setAccountStatus(AccountStatus.ACTIVE);
        UserProfile saved = profileRepository.save(customer);
        recordAudit(adminId, "CUSTOMER_ACTIVATED", "CUSTOMER", id, "Activated customer account: " + customer.getEmail());
        return ResponseEntity.ok(ApiResponse.ok("Customer activated successfully", profileMapper.toResponse(saved)));
    }

    @PutMapping("/customers/{id}/deactivate")
    @Operation(summary = "Deactivate customer account")
    public ResponseEntity<ApiResponse<UserProfileResponse>> deactivateCustomer(
            @PathVariable Long id,
            @RequestParam(value = "adminId", required = false, defaultValue = "1") Long adminId) {
        UserProfile customer = profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));
        customer.setAccountStatus(AccountStatus.INACTIVE);
        UserProfile saved = profileRepository.save(customer);
        recordAudit(adminId, "CUSTOMER_DEACTIVATED", "CUSTOMER", id, "Deactivated customer account: " + customer.getEmail());
        return ResponseEntity.ok(ApiResponse.ok("Customer deactivated successfully", profileMapper.toResponse(saved)));
    }

    @PutMapping("/customers/{id}/block")
    @Operation(summary = "Block customer account")
    public ResponseEntity<ApiResponse<UserProfileResponse>> blockCustomer(
            @PathVariable Long id,
            @RequestParam(value = "adminId", required = false, defaultValue = "1") Long adminId) {
        UserProfile customer = profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));
        customer.setAccountStatus(AccountStatus.BLOCKED);
        UserProfile saved = profileRepository.save(customer);
        recordAudit(adminId, "CUSTOMER_BLOCKED", "CUSTOMER", id, "Blocked customer account: " + customer.getEmail());
        return ResponseEntity.ok(ApiResponse.ok("Customer blocked successfully", profileMapper.toResponse(saved)));
    }

    // ================= MERCHANTS =================

    @GetMapping("/merchants")
    @Operation(summary = "Get all merchant profiles")
    public ResponseEntity<ApiResponse<List<UserProfileResponse>>> getAllMerchants() {
        List<UserProfileResponse> merchants = profileRepository.findByRole(Role.MERCHANT)
                .stream()
                .map(profileMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok("Merchants retrieved successfully", merchants));
    }

    @GetMapping("/merchants/{id}")
    @Operation(summary = "Get merchant details by profile ID")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getMerchantById(@PathVariable Long id) {
        UserProfile merchant = profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Merchant not found with ID: " + id));
        return ResponseEntity.ok(ApiResponse.ok("Merchant details retrieved", profileMapper.toResponse(merchant)));
    }

    @PutMapping("/merchants/{id}/approve")
    @Operation(summary = "Approve merchant application")
    public ResponseEntity<ApiResponse<UserProfileResponse>> approveMerchant(
            @PathVariable Long id,
            @RequestParam(value = "adminId", required = false, defaultValue = "1") Long adminId) {
        UserProfile merchant = profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Merchant not found with ID: " + id));
        merchant.setApprovalStatus(ApprovalStatus.APPROVED);
        merchant.setAccountStatus(AccountStatus.ACTIVE);
        UserProfile saved = profileRepository.save(merchant);
        recordAudit(adminId, "MERCHANT_APPROVED", "MERCHANT", id, "Approved merchant: " + merchant.getEmail());
        return ResponseEntity.ok(ApiResponse.ok("Merchant approved successfully", profileMapper.toResponse(saved)));
    }

    @PutMapping("/merchants/{id}/reject")
    @Operation(summary = "Reject merchant application")
    public ResponseEntity<ApiResponse<UserProfileResponse>> rejectMerchant(
            @PathVariable Long id,
            @RequestParam(value = "adminId", required = false, defaultValue = "1") Long adminId) {
        UserProfile merchant = profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Merchant not found with ID: " + id));
        merchant.setApprovalStatus(ApprovalStatus.REJECTED);
        UserProfile saved = profileRepository.save(merchant);
        recordAudit(adminId, "MERCHANT_REJECTED", "MERCHANT", id, "Rejected merchant: " + merchant.getEmail());
        return ResponseEntity.ok(ApiResponse.ok("Merchant rejected", profileMapper.toResponse(saved)));
    }

    @PutMapping("/merchants/{id}/activate")
    @Operation(summary = "Activate merchant account")
    public ResponseEntity<ApiResponse<UserProfileResponse>> activateMerchant(
            @PathVariable Long id,
            @RequestParam(value = "adminId", required = false, defaultValue = "1") Long adminId) {
        UserProfile merchant = profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Merchant not found with ID: " + id));
        merchant.setAccountStatus(AccountStatus.ACTIVE);
        UserProfile saved = profileRepository.save(merchant);
        recordAudit(adminId, "MERCHANT_ACTIVATED", "MERCHANT", id, "Activated merchant: " + merchant.getEmail());
        return ResponseEntity.ok(ApiResponse.ok("Merchant activated successfully", profileMapper.toResponse(saved)));
    }

    @PutMapping("/merchants/{id}/deactivate")
    @Operation(summary = "Deactivate merchant account")
    public ResponseEntity<ApiResponse<UserProfileResponse>> deactivateMerchant(
            @PathVariable Long id,
            @RequestParam(value = "adminId", required = false, defaultValue = "1") Long adminId) {
        UserProfile merchant = profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Merchant not found with ID: " + id));
        merchant.setAccountStatus(AccountStatus.INACTIVE);
        UserProfile saved = profileRepository.save(merchant);
        recordAudit(adminId, "MERCHANT_DEACTIVATED", "MERCHANT", id, "Deactivated merchant: " + merchant.getEmail());
        return ResponseEntity.ok(ApiResponse.ok("Merchant deactivated successfully", profileMapper.toResponse(saved)));
    }

    // ================= DELIVERY AGENTS =================

    @GetMapping("/delivery-agents")
    @Operation(summary = "Get all delivery agent profiles")
    public ResponseEntity<ApiResponse<List<UserProfileResponse>>> getAllDeliveryAgents() {
        List<UserProfileResponse> agents = profileRepository.findByRole(Role.DELIVERY_AGENT)
                .stream()
                .map(profileMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok("Delivery agents retrieved successfully", agents));
    }

    @GetMapping("/delivery-agents/{id}")
    @Operation(summary = "Get delivery agent details by profile ID")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getDeliveryAgentById(@PathVariable Long id) {
        UserProfile agent = profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery agent not found with ID: " + id));
        return ResponseEntity.ok(ApiResponse.ok("Delivery agent details retrieved", profileMapper.toResponse(agent)));
    }

    @PostMapping("/delivery-agents")
    @Operation(summary = "Create a new delivery agent")
    public ResponseEntity<ApiResponse<UserProfileResponse>> createDeliveryAgent(
            @Valid @RequestBody UserProfileRequest request,
            @RequestParam(value = "adminId", required = false, defaultValue = "1") Long adminId) {
        UserProfileResponse response = profileService.createProfile(request, Role.DELIVERY_AGENT);
        recordAudit(adminId, "DELIVERY_AGENT_CREATED", "DELIVERY_AGENT", response.getProfileId(), "Created delivery agent: " + response.getEmail());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Delivery agent created successfully", response));
    }

    @PutMapping("/delivery-agents/{id}/activate")
    @Operation(summary = "Activate delivery agent account")
    public ResponseEntity<ApiResponse<UserProfileResponse>> activateDeliveryAgent(
            @PathVariable Long id,
            @RequestParam(value = "adminId", required = false, defaultValue = "1") Long adminId) {
        UserProfile agent = profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery agent not found with ID: " + id));
        agent.setAccountStatus(AccountStatus.ACTIVE);
        UserProfile saved = profileRepository.save(agent);
        recordAudit(adminId, "DELIVERY_AGENT_ACTIVATED", "DELIVERY_AGENT", id, "Activated delivery agent: " + agent.getEmail());
        return ResponseEntity.ok(ApiResponse.ok("Delivery agent activated successfully", profileMapper.toResponse(saved)));
    }

    @PutMapping("/delivery-agents/{id}/deactivate")
    @Operation(summary = "Deactivate delivery agent account")
    public ResponseEntity<ApiResponse<UserProfileResponse>> deactivateDeliveryAgent(
            @PathVariable Long id,
            @RequestParam(value = "adminId", required = false, defaultValue = "1") Long adminId) {
        UserProfile agent = profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery agent not found with ID: " + id));
        agent.setAccountStatus(AccountStatus.INACTIVE);
        UserProfile saved = profileRepository.save(agent);
        recordAudit(adminId, "DELIVERY_AGENT_DEACTIVATED", "DELIVERY_AGENT", id, "Deactivated delivery agent: " + agent.getEmail());
        return ResponseEntity.ok(ApiResponse.ok("Delivery agent deactivated successfully", profileMapper.toResponse(saved)));
    }

    // ================= ALL USERS & ROLES =================

    @GetMapping("/users")
    @Operation(summary = "Get all users across all roles")
    public ResponseEntity<ApiResponse<List<UserProfileResponse>>> getAllUsers() {
        List<UserProfileResponse> users = profileRepository.findAll().stream()
                .map(profileMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok("All users retrieved", users));
    }

    @PutMapping("/users/{id}/role")
    @Operation(summary = "Change user role")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateUserRole(
            @PathVariable Long id,
            @RequestParam("role") String roleStr,
            @RequestParam(value = "adminId", required = false, defaultValue = "1") Long adminId) {
        UserProfile user = profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
        Role oldRole = user.getRole();
        Role newRole = Role.valueOf(roleStr.toUpperCase());
        user.setRole(newRole);
        UserProfile saved = profileRepository.save(user);
        recordAudit(adminId, "USER_ROLE_CHANGED", "USER", id, "Changed role for " + user.getEmail() + " from " + oldRole + " to " + newRole);
        return ResponseEntity.ok(ApiResponse.ok("User role successfully changed to " + newRole, profileMapper.toResponse(saved)));
    }

    @PutMapping("/users/{id}/status")
    @Operation(summary = "Update user account status")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateUserStatus(
            @PathVariable Long id,
            @RequestParam("status") String statusStr,
            @RequestParam(value = "adminId", required = false, defaultValue = "1") Long adminId) {
        UserProfile user = profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
        AccountStatus status = AccountStatus.valueOf(statusStr.toUpperCase());
        user.setAccountStatus(status);
        UserProfile saved = profileRepository.save(user);
        recordAudit(adminId, "USER_STATUS_UPDATED", "USER", id, "Updated status for " + user.getEmail() + " to " + status);
        return ResponseEntity.ok(ApiResponse.ok("User status updated to " + status, profileMapper.toResponse(saved)));
    }

    // ================= AUDIT LOGS =================

    @GetMapping("/audit-logs")
    @Operation(summary = "Get all admin audit logs")
    public ResponseEntity<ApiResponse<List<AdminAuditLog>>> getAuditLogs() {
        List<AdminAuditLog> logs = auditLogRepository.findAllByOrderByTimestampDesc();
        return ResponseEntity.ok(ApiResponse.ok("Audit logs retrieved", logs));
    }
}
