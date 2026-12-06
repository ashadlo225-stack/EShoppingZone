package com.eshoppingzone.website.controller;

import com.eshoppingzone.website.client.OrderClient;
import com.eshoppingzone.website.client.ProductClient;
import com.eshoppingzone.website.client.ProfileClient;
import com.eshoppingzone.website.dto.*;
import com.eshoppingzone.website.service.WebSessionService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/delivery")
@RequiredArgsConstructor
public class DeliveryWebController {

    private static final Logger log = LoggerFactory.getLogger(DeliveryWebController.class);

    private final OrderClient orderClient;
    private final ProfileClient profileClient;
    private final ProductClient productClient;
    private final WebSessionService sessionService;

    // Default merchant warehouse pickup hub
    public static final String DEFAULT_MERCHANT_NAME = "EShoppingZone Fulfillment & Merchant Hub";
    public static final String DEFAULT_MERCHANT_ADDRESS = "Fulfillment Hub #4, Cyber Gateway, Hitech City, Hyderabad, Telangana - 500081";
    public static final String DEFAULT_MERCHANT_PHONE = "+91 98490 12345";

    private boolean checkDeliveryAccess(RedirectAttributes redirectAttributes) {
        if (!sessionService.isLoggedIn()) {
            redirectAttributes.addFlashAttribute("errorMsg", "Please log in to access the Delivery Agent Portal.");
            return false;
        }
        UserSession user = sessionService.getCurrentUser();
        if (user == null || (!user.isDeliveryAgent() && !user.isAdmin())) {
            redirectAttributes.addFlashAttribute("errorMsg", "Access Denied: Only registered Delivery Agents can access this portal.");
            return false;
        }
        return true;
    }

    @GetMapping
    public String deliveryHome() {
        return "redirect:/delivery/pickups";
    }

    @GetMapping("/pickups")
    public String pickupDashboard(
            @RequestParam(value = "tab", defaultValue = "ACTIVE") String tab,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!checkDeliveryAccess(redirectAttributes)) {
            return "redirect:/login";
        }

        UserSession user = sessionService.getCurrentUser();
        Long agentId = user.getProfileId();

        model.addAttribute("currentUser", user);
        model.addAttribute("isLoggedIn", true);
        model.addAttribute("currentTab", tab.toUpperCase());
        model.addAttribute("searchQuery", search);

        List<OrderDto> allAgentOrders = new ArrayList<>();
        List<OrderDto> unassignedOrders = new ArrayList<>();

        try {
            ApiResponse<List<OrderDto>> agentResp = orderClient.getOrdersByDeliveryAgent(agentId, null);
            if (agentResp != null && agentResp.isSuccess() && agentResp.getData() != null) {
                allAgentOrders = agentResp.getData();
            }

            // Fetch available orders ready at merchant hub for pickup
            // Also includes PICKUP_PENDING (reverse logistics - return item pickups from customer doorstep)
            ApiResponse<List<OrderDto>> allOrdersResp = orderClient.getAllOrders(null);
            if (allOrdersResp != null && allOrdersResp.isSuccess() && allOrdersResp.getData() != null) {
                unassignedOrders = allOrdersResp.getData().stream()
                        .filter(o -> (o.getDeliveryAgentId() == null || o.getDeliveryAgentId() == 0) &&
                                ("READY_FOR_PICKUP".equalsIgnoreCase(o.getOrderStatus()) ||
                                 "PACKED".equalsIgnoreCase(o.getOrderStatus()) ||
                                 "ASSIGNED".equalsIgnoreCase(o.getOrderStatus()) ||
                                 "PICKUP_PENDING".equalsIgnoreCase(o.getOrderStatus())))  // Return item pickups
                        .collect(Collectors.toList());
            }
        } catch (Exception e) {
            log.error("Failed to load delivery agent orders: {}", e.getMessage());
        }

        // Streamlined KPI metrics
        long activeCount = allAgentOrders.stream().filter(o -> {
            String st = o.getOrderStatus() != null ? o.getOrderStatus().toUpperCase() : "";
            return "ASSIGNED".equals(st) || "ACCEPTED".equals(st) || "ARRIVED".equals(st) || "PICKED_UP".equals(st);
        }).count();

        long availableCount = unassignedOrders.size();
        long inTransitCount = allAgentOrders.stream().filter(o -> "SHIPPED".equalsIgnoreCase(o.getOrderStatus()) || "OUT_FOR_DELIVERY".equalsIgnoreCase(o.getOrderStatus())).count();
        long completedCount = allAgentOrders.stream().filter(o -> "DELIVERED".equalsIgnoreCase(o.getOrderStatus())).count();

        // Return logistics KPIs (reverse pickup tasks assigned to this agent)
        long returnPickupsCount = allAgentOrders.stream().filter(o -> {
            String st = o.getOrderStatus() != null ? o.getOrderStatus().toUpperCase() : "";
            return "PICKUP_PENDING".equals(st) || "RETURN_PICKED_UP".equals(st) || "RETURN_IN_TRANSIT".equals(st);
        }).count();
        // Also count unassigned PICKUP_PENDING orders
        long returnAvailableCount = unassignedOrders.stream().filter(o ->
                "PICKUP_PENDING".equalsIgnoreCase(o.getOrderStatus())).count();

        model.addAttribute("activeCount", activeCount);
        model.addAttribute("availableCount", availableCount);
        model.addAttribute("inTransitCount", inTransitCount);
        model.addAttribute("completedCount", completedCount);
        model.addAttribute("returnPickupsCount", returnPickupsCount + returnAvailableCount);
        model.addAttribute("totalAssignedCount", allAgentOrders.size());

        // Filter based on active tab
        List<OrderDto> filteredOrders;
        if ("AVAILABLE".equalsIgnoreCase(tab)) {
            filteredOrders = unassignedOrders;
        } else {
            filteredOrders = allAgentOrders.stream().filter(o -> {
                String st = o.getOrderStatus() != null ? o.getOrderStatus().toUpperCase() : "";
                return switch (tab.toUpperCase()) {
                    case "ACTIVE" -> "ASSIGNED".equals(st) || "ACCEPTED".equals(st) || "ARRIVED".equals(st) || "PICKED_UP".equals(st);
                    case "IN_TRANSIT" -> "SHIPPED".equals(st) || "OUT_FOR_DELIVERY".equals(st);
                    case "COMPLETED" -> "DELIVERED".equals(st);
                    case "ASSIGNED" -> "ASSIGNED".equals(st);
                    case "ACCEPTED" -> "ACCEPTED".equals(st);
                    case "ARRIVED" -> "ARRIVED".equals(st);
                    case "PICKED_UP" -> "PICKED_UP".equals(st);
                    // Return logistics tabs
                    case "RETURNS" -> "PICKUP_PENDING".equals(st) || "RETURN_PICKED_UP".equals(st) || "RETURN_IN_TRANSIT".equals(st);
                    default -> true;
                };
            }).collect(Collectors.toList());

            // For RETURNS tab also include unassigned PICKUP_PENDING orders
            if ("RETURNS".equalsIgnoreCase(tab)) {
                List<OrderDto> unassignedReturns = unassignedOrders.stream()
                        .filter(o -> "PICKUP_PENDING".equalsIgnoreCase(o.getOrderStatus()))
                        .collect(Collectors.toList());
                filteredOrders = new ArrayList<>(filteredOrders);
                filteredOrders.addAll(unassignedReturns);
            }
        }

        // Search filtering
        if (search != null && !search.isBlank()) {
            String q = search.trim().toLowerCase();
            filteredOrders = filteredOrders.stream().filter(o ->
                    String.valueOf(o.getOrderId()).contains(q) ||
                    (o.getShippingAddress() != null && o.getShippingAddress().toLowerCase().contains(q)) ||
                    (o.getOrderStatus() != null && o.getOrderStatus().toLowerCase().contains(q))
            ).collect(Collectors.toList());
        }

        PagedResponse<OrderDto> pagedResponse = PagedResponse.of(filteredOrders, page, size);

        model.addAttribute("pagedOrders", pagedResponse);
        model.addAttribute("merchantName", DEFAULT_MERCHANT_NAME);
        model.addAttribute("merchantAddress", DEFAULT_MERCHANT_ADDRESS);

        return "delivery-pickups";
    }

    @GetMapping("/pickups/{id}")
    public String pickupDetails(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!checkDeliveryAccess(redirectAttributes)) {
            return "redirect:/login";
        }

        UserSession user = sessionService.getCurrentUser();
        model.addAttribute("currentUser", user);
        model.addAttribute("isLoggedIn", true);

        try {
            ApiResponse<OrderDto> resp = orderClient.getOrderById(id);
            if (resp != null && resp.isSuccess() && resp.getData() != null) {
                OrderDto order = resp.getData();
                model.addAttribute("order", order);

                // Merchant pickup location snapshot
                String merchantName = DEFAULT_MERCHANT_NAME;
                String merchantAddress = DEFAULT_MERCHANT_ADDRESS;
                String merchantPhone = DEFAULT_MERCHANT_PHONE;

                model.addAttribute("merchantName", merchantName);
                model.addAttribute("merchantAddress", merchantAddress);
                model.addAttribute("merchantPhone", merchantPhone);

                // Encoded Google Maps navigation link
                String encodedAddress = URLEncoder.encode(merchantAddress, StandardCharsets.UTF_8);
                String mapsNavUrl = "https://www.google.com/maps/search/?api=1&query=" + encodedAddress;
                model.addAttribute("mapsNavUrl", mapsNavUrl);

                return "delivery-pickup-details";
            }
        } catch (Exception e) {
            log.error("Failed to load pickup details for #{}: {}", id, e.getMessage());
        }

        redirectAttributes.addFlashAttribute("errorMsg", "Pickup assignment #" + id + " not found.");
        return "redirect:/delivery/pickups";
    }

    @PostMapping("/pickups/{id}/action")
    public String handlePickupAction(
            @PathVariable Long id,
            @RequestParam String action,
            @RequestParam(required = false) String reason,
            @RequestParam(required = false) String otp,
            @RequestParam(required = false) String proof,
            @RequestParam(required = false) String returnUrl,
            RedirectAttributes redirectAttributes) {

        if (!checkDeliveryAccess(redirectAttributes)) {
            return "redirect:/login";
        }

        UserSession user = sessionService.getCurrentUser();
        Long agentId = user.getProfileId();

        try {
            switch (action.toUpperCase()) {
                case "ACCEPT": {
                    // Update order status to ACCEPTED
                    OrderStatusUpdateDto updateReq = OrderStatusUpdateDto.builder()
                            .orderStatus("ACCEPTED")
                            .remarks("Assignment accepted by Delivery Agent #" + agentId + " (" + user.getFullName() + ")")
                            .build();
                    ApiResponse<OrderDto> resp = orderClient.updateOrderStatus(id, updateReq);
                    if (resp != null && resp.isSuccess()) {
                        redirectAttributes.addFlashAttribute("successMsg", "Assignment for Order #" + id + " accepted! You may now navigate to the merchant pickup hub.");
                    } else {
                        redirectAttributes.addFlashAttribute("errorMsg", resp != null ? resp.getMessage() : "Failed to accept assignment.");
                    }
                    break;
                }
                case "REJECT": {
                    // Unassign agent and reset to READY_FOR_PICKUP
                    String rejectionReason = (reason != null && !reason.isBlank()) ? reason : "Delivery agent declined assignment";
                    ApiResponse<OrderDto> resp = orderClient.unassignDeliveryAgent(id, rejectionReason);
                    if (resp != null && resp.isSuccess()) {
                        redirectAttributes.addFlashAttribute("successMsg", "Assignment #" + id + " rejected. Order has been returned to the pickup pool for reassignment.");
                    } else {
                        redirectAttributes.addFlashAttribute("errorMsg", resp != null ? resp.getMessage() : "Failed to reject assignment.");
                    }
                    break;
                }
                case "ARRIVED": {
                    // Mark as ARRIVED at merchant location
                    OrderStatusUpdateDto updateReq = OrderStatusUpdateDto.builder()
                            .orderStatus("ARRIVED")
                            .remarks("Delivery Agent #" + agentId + " arrived at Merchant Warehouse for collection")
                            .build();
                    ApiResponse<OrderDto> resp = orderClient.updateOrderStatus(id, updateReq);
                    if (resp != null && resp.isSuccess()) {
                        redirectAttributes.addFlashAttribute("successMsg", "Status updated: Arrived at Merchant Location. Please inspect package items and collect.");
                    } else {
                        redirectAttributes.addFlashAttribute("errorMsg", resp != null ? resp.getMessage() : "Failed to update arrival status.");
                    }
                    break;
                }
                case "PICKUP":
                case "PICKED_UP": {
                    // Mark package as PICKED_UP
                    OrderStatusUpdateDto updateReq = OrderStatusUpdateDto.builder()
                            .orderStatus("PICKED_UP")
                            .remarks("Package successfully collected and verified from Merchant by Agent #" + agentId)
                            .build();
                    ApiResponse<OrderDto> resp = orderClient.updateOrderStatus(id, updateReq);
                    if (resp != null && resp.isSuccess()) {
                        redirectAttributes.addFlashAttribute("successMsg", "Package for Order #" + id + " marked as Picked Up! Ready for dispatch.");
                    } else {
                        redirectAttributes.addFlashAttribute("errorMsg", resp != null ? resp.getMessage() : "Failed to mark package as picked up.");
                    }
                    break;
                }
                case "CONFIRM":
                case "CONFIRM_PICKUP": {
                    // Confirm pickup and transition order to SHIPPED / In-Transit
                    OrderStatusUpdateDto updateReq = OrderStatusUpdateDto.builder()
                            .orderStatus("SHIPPED")
                            .remarks("Pickup confirmed. Package is now in transit with Delivery Agent #" + agentId)
                            .build();
                    ApiResponse<OrderDto> resp = orderClient.updateOrderStatus(id, updateReq);
                    if (resp != null && resp.isSuccess()) {
                        redirectAttributes.addFlashAttribute("successMsg", "Pickup for Order #" + id + " confirmed! Package is now In Transit (SHIPPED).");
                    } else {
                        redirectAttributes.addFlashAttribute("errorMsg", resp != null ? resp.getMessage() : "Failed to confirm pickup.");
                    }
                    break;
                }
                case "OUT_FOR_DELIVERY": {
                    OrderStatusUpdateDto updateReq = OrderStatusUpdateDto.builder()
                            .orderStatus("OUT_FOR_DELIVERY")
                            .remarks("Package is out for delivery with Agent #" + agentId)
                            .build();
                    ApiResponse<OrderDto> resp = orderClient.updateOrderStatus(id, updateReq);
                    if (resp != null && resp.isSuccess()) {
                        redirectAttributes.addFlashAttribute("successMsg", "Order #" + id + " is now Out for Delivery!");
                    } else {
                        redirectAttributes.addFlashAttribute("errorMsg", resp != null ? resp.getMessage() : "Failed to update status to Out for Delivery.");
                    }
                    break;
                }
                case "DELIVER":
                case "DELIVERED": {
                    if (otp == null || otp.trim().isBlank()) {
                        redirectAttributes.addFlashAttribute("errorMsg", "Customer Delivery OTP is required to confirm handover.");
                        return "redirect:" + (returnUrl != null && !returnUrl.isBlank() ? returnUrl : "/delivery/pickups/" + id);
                    }
                    OrderStatusUpdateDto updateReq = OrderStatusUpdateDto.builder()
                            .orderStatus("DELIVERED")
                            .otp(otp.trim())
                            .deliveryProof(proof != null ? proof.trim() : null)
                            .remarks("Handover verified with OTP. Package delivered by Agent #" + agentId)
                            .build();
                    ApiResponse<OrderDto> resp = orderClient.updateOrderStatus(id, updateReq);
                    if (resp != null && resp.isSuccess()) {
                        redirectAttributes.addFlashAttribute("successMsg", "🎉 Order #" + id + " successfully delivered and verified with OTP!");
                    } else {
                        redirectAttributes.addFlashAttribute("errorMsg", resp != null ? resp.getMessage() : "Delivery OTP verification failed.");
                    }
                    break;
                }
                case "FAILED":
                case "DELIVERY_FAILED": {
                    String failReason = (reason != null && !reason.isBlank()) ? reason : "Customer unavailable / Delivery rescheduled";
                    OrderStatusUpdateDto updateReq = OrderStatusUpdateDto.builder()
                            .orderStatus("SHIPPED")
                            .remarks("Delivery attempt failed: " + failReason)
                            .build();
                    orderClient.updateOrderStatus(id, updateReq);
                    redirectAttributes.addFlashAttribute("successMsg", "Delivery attempt issue recorded: " + failReason);
                    break;
                }
                case "RETURN_PICKED_UP":
                case "RETURN_PICKUP": {
                    OrderStatusUpdateDto updateReq = OrderStatusUpdateDto.builder()
                            .orderStatus("RETURN_PICKED_UP")
                            .remarks("Return package collected from customer doorstep by Delivery Agent #" + agentId)
                            .build();
                    ApiResponse<OrderDto> resp = orderClient.updateOrderStatus(id, updateReq);
                    if (resp != null && resp.isSuccess()) {
                        redirectAttributes.addFlashAttribute("successMsg", "Return Order #" + id + " marked as Picked Up from customer!");
                    } else {
                        redirectAttributes.addFlashAttribute("errorMsg", resp != null ? resp.getMessage() : "Failed to update return pickup.");
                    }
                    break;
                }
                case "RETURN_IN_TRANSIT": {
                    OrderStatusUpdateDto updateReq = OrderStatusUpdateDto.builder()
                            .orderStatus("RETURN_IN_TRANSIT")
                            .remarks("Return shipment in transit to merchant warehouse with Agent #" + agentId)
                            .build();
                    ApiResponse<OrderDto> resp = orderClient.updateOrderStatus(id, updateReq);
                    if (resp != null && resp.isSuccess()) {
                        redirectAttributes.addFlashAttribute("successMsg", "Return Order #" + id + " is now In Transit to Merchant Warehouse Hub!");
                    } else {
                        redirectAttributes.addFlashAttribute("errorMsg", resp != null ? resp.getMessage() : "Failed to update return transit.");
                    }
                    break;
                }
                case "RETURN_DELIVER_HUB":
                case "RETURN_HUB": {
                    OrderStatusUpdateDto updateReq = OrderStatusUpdateDto.builder()
                            .orderStatus("RECEIVED_AT_HUB")
                            .remarks("Return parcel handed over at Merchant Warehouse Hub by Agent #" + agentId)
                            .build();
                    ApiResponse<OrderDto> resp = orderClient.updateOrderStatus(id, updateReq);
                    if (resp != null && resp.isSuccess()) {
                        redirectAttributes.addFlashAttribute("successMsg", "Return Order #" + id + " delivered and checked in at Merchant Warehouse Hub!");
                    } else {
                        redirectAttributes.addFlashAttribute("errorMsg", resp != null ? resp.getMessage() : "Failed to check in return parcel at hub.");
                    }
                    break;
                }
                default:
                    redirectAttributes.addFlashAttribute("errorMsg", "Unrecognized pickup action: " + action);
            }
        } catch (Exception e) {
            log.error("Failed to execute pickup action: {}", e.getMessage());
            String cleanMsg = extractCleanErrorMessage(e);
            redirectAttributes.addFlashAttribute("errorMsg", "Action failed: " + cleanMsg);
        }

        return "redirect:" + (returnUrl != null && !returnUrl.isBlank() ? returnUrl : "/delivery/pickups/" + id);
    }

    @PostMapping("/pickups/{id}/claim")
    public String claimPickup(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        if (!checkDeliveryAccess(redirectAttributes)) {
            return "redirect:/login";
        }

        UserSession user = sessionService.getCurrentUser();
        try {
            ApiResponse<OrderDto> resp = orderClient.assignDeliveryAgent(id, user.getProfileId());
            if (resp != null && resp.isSuccess()) {
                redirectAttributes.addFlashAttribute("successMsg", "Pickup for Order #" + id + " assigned to you successfully!");
                return "redirect:/delivery/pickups/" + id;
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", resp != null ? resp.getMessage() : "Unable to claim pickup assignment.");
            }
        } catch (Exception e) {
            log.error("Failed to claim pickup #{}: {}", id, e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to claim pickup: " + extractCleanErrorMessage(e));
        }

        return "redirect:/delivery/pickups?tab=AVAILABLE";
    }

    @PostMapping("/availability")
    public String updateAvailability(
            @RequestParam String status,
            @RequestParam(required = false) String returnUrl,
            RedirectAttributes redirectAttributes) {

        if (!checkDeliveryAccess(redirectAttributes)) {
            return "redirect:/login";
        }

        UserSession user = sessionService.getCurrentUser();
        try {
            Long mobile = 9849012345L;
            try {
                ApiResponse<UserProfileDto> prof = profileClient.getProfileById(user.getProfileId());
                if (prof != null && prof.getData() != null && prof.getData().getMobileNumber() != null) {
                    mobile = prof.getData().getMobileNumber();
                }
            } catch (Exception ignored) {}

            UserProfileDto updateReq = UserProfileDto.builder()
                    .fullName(user.getFullName())
                    .email(user.getEmail())
                    .mobileNumber(mobile)
                    .availabilityStatus(status.toUpperCase())
                    .build();
            profileClient.updateProfile(user.getProfileId(), updateReq);
            redirectAttributes.addFlashAttribute("successMsg", "Duty status updated to " + status.toUpperCase());
        } catch (Exception e) {
            log.error("Failed to update availability: {}", e.getMessage());
        }

        return "redirect:" + (returnUrl != null && !returnUrl.isBlank() ? returnUrl : "/delivery/pickups");
    }

    @GetMapping("/earnings")
    public String earningsHub(Model model, RedirectAttributes redirectAttributes) {
        if (!checkDeliveryAccess(redirectAttributes)) {
            return "redirect:/login";
        }

        UserSession user = sessionService.getCurrentUser();
        Long agentId = user.getProfileId();

        model.addAttribute("currentUser", user);
        model.addAttribute("isLoggedIn", true);

        String agentStatus = "AVAILABLE";
        try {
            ApiResponse<UserProfileDto> prof = profileClient.getProfileById(agentId);
            if (prof != null && prof.getData() != null && prof.getData().getAvailabilityStatus() != null) {
                agentStatus = prof.getData().getAvailabilityStatus();
            }
        } catch (Exception e) {
            log.warn("Could not fetch agent profile status: {}", e.getMessage());
        }
        model.addAttribute("agentStatus", agentStatus);

        List<OrderDto> completedOrders = new ArrayList<>();
        try {
            ApiResponse<List<OrderDto>> resp = orderClient.getOrdersByDeliveryAgent(agentId, "DELIVERED");
            if (resp != null && resp.isSuccess() && resp.getData() != null) {
                completedOrders = resp.getData();
            }
        } catch (Exception e) {
            log.error("Failed to load completed deliveries for earnings: {}", e.getMessage());
        }

        int count = completedOrders.size();
        java.math.BigDecimal basePerDelivery = new java.math.BigDecimal("50.00");
        java.math.BigDecimal baseEarnings = basePerDelivery.multiply(new java.math.BigDecimal(count));
        java.math.BigDecimal bonusEarnings = (count >= 5) ? new java.math.BigDecimal("150.00") : java.math.BigDecimal.ZERO;
        java.math.BigDecimal totalEarnings = baseEarnings.add(bonusEarnings);

        model.addAttribute("completedDeliveries", count);
        model.addAttribute("baseEarnings", baseEarnings);
        model.addAttribute("bonusEarnings", bonusEarnings);
        model.addAttribute("totalEarnings", totalEarnings);
        model.addAttribute("completedOrders", completedOrders);

        return "delivery-earnings";
    }

    private String extractCleanErrorMessage(Exception e) {
        String msg = e.getMessage();
        if (msg != null && msg.contains("\"message\":\"")) {
            int start = msg.indexOf("\"message\":\"") + 11;
            int end = msg.indexOf("\"", start);
            if (end > start) {
                return msg.substring(start, end);
            }
        }
        return msg != null ? msg : "An unexpected error occurred.";
    }
}
