package com.eshoppingzone.website.controller;

import com.eshoppingzone.website.client.*;
import com.eshoppingzone.website.dto.*;
import com.eshoppingzone.website.service.WebSessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminDashboardWebController {

    private static final Logger log = LoggerFactory.getLogger(AdminDashboardWebController.class);

    private final AdminProfileClient profileClient;
    private final AdminProductClient productClient;
    private final AdminOrderClient orderClient;
    private final AdminWalletClient walletClient;
    private final ProfileClient authProfileClient;
    private final CouponClient couponClient;
    private final WebSessionService sessionService;

    @ModelAttribute
    public void addAdminCommonAttributes(Model model) {
        model.addAttribute("currentUser", sessionService.getCurrentUser());
        model.addAttribute("isLoggedIn", sessionService.isLoggedIn());
    }

    private boolean checkAdminAccess(RedirectAttributes redirectAttributes) {
        UserSession user = sessionService.getCurrentUser();
        if (user == null || !user.isLoggedIn()) {
            redirectAttributes.addFlashAttribute("errorMsg", "Please sign in with administrator credentials.");
            return false;
        }
        if (!user.isAdmin()) {
            redirectAttributes.addFlashAttribute("errorMsg", "Access Denied: Administrator privileges required.");
            return false;
        }
        return true;
    }

    // ================= AUTHENTICATION & LOGIN =================

    @GetMapping("/login")
    public String adminLoginPage(Model model) {
        UserSession user = sessionService.getCurrentUser();
        if (user != null && user.isLoggedIn() && user.isAdmin()) {
            return "redirect:/admin/dashboard";
        }
        model.addAttribute("loginRequest", new LoginRequest());
        return "admin/login";
    }

    @PostMapping("/login")
    public String processAdminLogin(
            @ModelAttribute("loginRequest") LoginRequest request,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            ApiResponse<UserSession> response = authProfileClient.login(request);
            if (response != null && response.isSuccess() && response.getData() != null) {
                UserSession sessionUser = response.getData();
                if (!sessionUser.isAdmin()) {
                    model.addAttribute("errorMsg", "Access Denied: The specified credentials do not possess administrator rights.");
                    return "admin/login";
                }
                sessionService.setCurrentUser(sessionUser);
                redirectAttributes.addFlashAttribute("successMsg", "Welcome back, Administrator " + sessionUser.getFullName() + "!");
                return "redirect:/admin/dashboard";
            } else {
                model.addAttribute("errorMsg", response != null ? response.getMessage() : "Invalid administrator credentials");
                return "admin/login";
            }
        } catch (Exception e) {
            log.error("Admin login failed: {}", e.getMessage());
            model.addAttribute("errorMsg", "Authentication error: Invalid credentials or account blocked.");
            return "admin/login";
        }
    }

    @GetMapping("/logout")
    public String adminLogout(RedirectAttributes redirectAttributes) {
        sessionService.logout();
        redirectAttributes.addFlashAttribute("successMsg", "Administrator session ended successfully.");
        return "redirect:/admin/login";
    }

    // ================= DASHBOARD & EXECUTIVE KPIs =================

    @GetMapping({"", "/dashboard"})
    public String adminDashboard(Model model, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) {
            return "redirect:/admin/login";
        }

        List<UserProfileDto> customers = getSafeList(profileClient.getAllCustomers());
        List<UserProfileDto> merchants = getSafeList(profileClient.getAllMerchants());
        List<UserProfileDto> deliveryAgents = getSafeList(profileClient.getAllDeliveryAgents());
        List<ProductDto> products = getSafeList(productClient.getAllProducts(null, null));
        List<OrderDto> orders = getSafeList(orderClient.getAllOrders(null));
        List<WalletDto> wallets = getSafeList(walletClient.getAllWallets());

        long totalCustomers = customers.size();
        long activeCustomers = customers.stream().filter(c -> "ACTIVE".equalsIgnoreCase(c.getAccountStatus())).count();
        long blockedCustomers = customers.stream().filter(c -> "BLOCKED".equalsIgnoreCase(c.getAccountStatus())).count();

        long totalMerchants = merchants.size();
        long pendingMerchants = merchants.stream().filter(m -> "PENDING".equalsIgnoreCase(m.getApprovalStatus())).count();
        long approvedMerchants = merchants.stream().filter(m -> "APPROVED".equalsIgnoreCase(m.getApprovalStatus())).count();

        long totalDeliveryAgents = deliveryAgents.size();

        long totalProducts = products.size();
        long pendingProducts = products.stream().filter(p -> "PENDING".equalsIgnoreCase(p.getStatus())).count();
        long approvedProducts = products.stream().filter(p -> "APPROVED".equalsIgnoreCase(p.getStatus())).count();

        long totalOrders = orders.size();
        long pendingOrders = orders.stream().filter(o -> "CREATED".equalsIgnoreCase(o.getOrderStatus()) || "CONFIRMED".equalsIgnoreCase(o.getOrderStatus()) || "PROCESSING".equalsIgnoreCase(o.getOrderStatus())).count();
        long deliveredOrders = orders.stream().filter(o -> "DELIVERED".equalsIgnoreCase(o.getOrderStatus())).count();
        long cancelledOrders = orders.stream().filter(o -> "CANCELLED".equalsIgnoreCase(o.getOrderStatus())).count();

        BigDecimal totalSales = orders.stream()
                .filter(o -> !"CANCELLED".equalsIgnoreCase(o.getOrderStatus()))
                .map(OrderDto::getAmountPaid)
                .filter(a -> a != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalWalletBalance = wallets.stream()
                .map(WalletDto::getCurrentBalance)
                .filter(b -> b != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<AdminAuditLogDto> auditLogs = getSafeList(profileClient.getAuditLogs());
        long totalUsers = totalCustomers + totalMerchants + totalDeliveryAgents + 1;

        model.addAttribute("activeSection", "dashboard");
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("totalCustomers", totalCustomers);
        model.addAttribute("activeCustomers", activeCustomers);
        model.addAttribute("blockedCustomers", blockedCustomers);
        model.addAttribute("totalMerchants", totalMerchants);
        model.addAttribute("pendingMerchants", pendingMerchants);
        model.addAttribute("approvedMerchants", approvedMerchants);
        model.addAttribute("totalDeliveryAgents", totalDeliveryAgents);
        model.addAttribute("totalProducts", totalProducts);
        model.addAttribute("pendingProducts", pendingProducts);
        model.addAttribute("approvedProducts", approvedProducts);
        model.addAttribute("totalOrders", totalOrders);
        model.addAttribute("pendingOrders", pendingOrders);
        model.addAttribute("deliveredOrders", deliveredOrders);
        model.addAttribute("cancelledOrders", cancelledOrders);
        model.addAttribute("totalSales", totalSales);
        model.addAttribute("totalRevenue", totalSales);
        model.addAttribute("totalWalletBalance", totalWalletBalance);
        model.addAttribute("recentOrders", orders.stream().limit(6).collect(Collectors.toList()));
        model.addAttribute("recentProducts", products.stream().limit(6).collect(Collectors.toList()));
        model.addAttribute("recentLogs", auditLogs.stream().limit(5).collect(Collectors.toList()));

        return "admin/dashboard";
    }

    // ================= CUSTOMERS =================

    @GetMapping("/customers")
    public String customersList(
            @RequestParam(value = "keyword", required = false) String keyword,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        List<UserProfileDto> customers = getSafeList(profileClient.searchCustomers(keyword));
        model.addAttribute("activeSection", "customers");
        model.addAttribute("customers", customers);
        model.addAttribute("keyword", keyword);
        return "admin/customers";
    }

    @GetMapping("/customers/{id}")
    public String customerDetails(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        UserProfileDto customer = profileClient.getCustomerById(id).getData();
        List<OrderDto> orders = getSafeList(orderClient.getOrdersByCustomer(id));
        WalletDto wallet = walletClient.getWalletByCustomerId(id).getData();
        List<StatementDto> statements = getSafeList(walletClient.getStatements(id));

        model.addAttribute("activeSection", "customers");
        model.addAttribute("customer", customer);
        model.addAttribute("orders", orders);
        model.addAttribute("wallet", wallet);
        model.addAttribute("statements", statements);
        return "admin/customer-details";
    }

    @PostMapping("/customers/{id}/activate")
    public String activateCustomer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";
        profileClient.activateCustomer(id, sessionService.getCurrentProfileId());
        redirectAttributes.addFlashAttribute("successMsg", "Customer #" + id + " has been activated.");
        return "redirect:/admin/customers";
    }

    @PostMapping("/customers/{id}/deactivate")
    public String deactivateCustomer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";
        profileClient.deactivateCustomer(id, sessionService.getCurrentProfileId());
        redirectAttributes.addFlashAttribute("successMsg", "Customer #" + id + " has been deactivated.");
        return "redirect:/admin/customers";
    }

    @PostMapping("/customers/{id}/block")
    public String blockCustomer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";
        profileClient.blockCustomer(id, sessionService.getCurrentProfileId());
        redirectAttributes.addFlashAttribute("successMsg", "Customer #" + id + " has been blocked from logging in.");
        return "redirect:/admin/customers";
    }

    // ================= UNIFIED USERS & ROLES DIRECTORY =================

    @GetMapping("/users")
    public String usersDirectory(
            @RequestParam(value = "role", required = false) String roleFilter,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        List<UserProfileDto> allUsers = getSafeList(profileClient.getAllUsers());

        if (keyword != null && !keyword.isBlank()) {
            String q = keyword.toLowerCase().trim();
            allUsers = allUsers.stream()
                    .filter(u -> (u.getFullName() != null && u.getFullName().toLowerCase().contains(q)) ||
                                 (u.getEmail() != null && u.getEmail().toLowerCase().contains(q)) ||
                                 (u.getMobileNumber() != null && String.valueOf(u.getMobileNumber()).contains(q)))
                    .collect(Collectors.toList());
        }

        if (roleFilter != null && !roleFilter.isBlank() && !"ALL".equalsIgnoreCase(roleFilter)) {
            allUsers = allUsers.stream()
                    .filter(u -> roleFilter.equalsIgnoreCase(u.getRole()))
                    .collect(Collectors.toList());
        }

        com.eshoppingzone.website.dto.PagedResponse<UserProfileDto> pagedUsers = 
                com.eshoppingzone.website.dto.PagedResponse.of(allUsers, page, size);

        model.addAttribute("activeSection", "users");
        model.addAttribute("pagedUsers", pagedUsers);
        model.addAttribute("users", pagedUsers.getContent());
        model.addAttribute("roleFilter", roleFilter != null ? roleFilter.toUpperCase() : "ALL");
        model.addAttribute("keyword", keyword);
        return "admin/users";
    }

    @PostMapping("/users/{id}/role")
    public String changeUserRole(
            @PathVariable Long id,
            @RequestParam("role") String newRole,
            RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        try {
            ApiResponse<UserProfileDto> resp = profileClient.updateUserRole(id, newRole, sessionService.getCurrentProfileId());
            if (resp != null && resp.isSuccess()) {
                redirectAttributes.addFlashAttribute("successMsg", "User #" + id + " role successfully changed to " + newRole + ".");
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", "Failed to change user role: " + (resp != null ? resp.getMessage() : "Error"));
            }
        } catch (Exception e) {
            log.error("Failed to change user role: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Error modifying role: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/status")
    public String changeUserStatus(
            @PathVariable Long id,
            @RequestParam("status") String newStatus,
            RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        try {
            ApiResponse<UserProfileDto> resp = profileClient.updateUserStatus(id, newStatus, sessionService.getCurrentProfileId());
            if (resp != null && resp.isSuccess()) {
                redirectAttributes.addFlashAttribute("successMsg", "User #" + id + " status set to " + newStatus + ".");
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", "Failed to update user status: " + (resp != null ? resp.getMessage() : "Error"));
            }
        } catch (Exception e) {
            log.error("Failed to change user status: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Error updating status: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }

    // ================= MERCHANTS =================

    @GetMapping("/merchants")
    public String merchantsList(Model model, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        List<UserProfileDto> merchants = getSafeList(profileClient.getAllMerchants());
        model.addAttribute("activeSection", "merchants");
        model.addAttribute("merchants", merchants);
        return "admin/merchants";
    }

    @GetMapping("/merchants/{id}")
    public String merchantDetails(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        UserProfileDto merchant = profileClient.getMerchantById(id).getData();
        List<ProductDto> products = getSafeList(productClient.getAllProducts(null, null));

        model.addAttribute("activeSection", "merchants");
        model.addAttribute("merchant", merchant);
        model.addAttribute("products", products);
        return "admin/merchant-details";
    }

    @PostMapping("/merchants/{id}/approve")
    public String approveMerchant(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";
        profileClient.approveMerchant(id, sessionService.getCurrentProfileId());
        redirectAttributes.addFlashAttribute("successMsg", "Merchant #" + id + " application has been APPROVED.");
        return "redirect:/admin/merchants";
    }

    @PostMapping("/merchants/{id}/reject")
    public String rejectMerchant(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";
        profileClient.rejectMerchant(id, sessionService.getCurrentProfileId());
        redirectAttributes.addFlashAttribute("successMsg", "Merchant #" + id + " application has been REJECTED.");
        return "redirect:/admin/merchants";
    }

    @PostMapping("/merchants/{id}/activate")
    public String activateMerchant(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";
        profileClient.activateMerchant(id, sessionService.getCurrentProfileId());
        redirectAttributes.addFlashAttribute("successMsg", "Merchant #" + id + " activated.");
        return "redirect:/admin/merchants";
    }

    @PostMapping("/merchants/{id}/deactivate")
    public String deactivateMerchant(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";
        profileClient.deactivateMerchant(id, sessionService.getCurrentProfileId());
        redirectAttributes.addFlashAttribute("successMsg", "Merchant #" + id + " deactivated.");
        return "redirect:/admin/merchants";
    }

    // ================= DELIVERY AGENTS =================

    @GetMapping("/delivery-agents")
    public String deliveryAgentsList(Model model, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        List<UserProfileDto> agents = getSafeList(profileClient.getAllDeliveryAgents());
        List<OrderDto> allOrders = getSafeList(orderClient.getAllOrders(null));

        model.addAttribute("activeSection", "delivery-agents");
        model.addAttribute("agents", agents);
        model.addAttribute("allOrders", allOrders);
        model.addAttribute("newAgent", new UserProfileDto());
        return "admin/delivery-agents";
    }

    @PostMapping("/delivery-agents/new")
    public String createDeliveryAgent(
            @ModelAttribute("newAgent") UserProfileDto request,
            RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        try {
            request.setRole("DELIVERY_AGENT");
            profileClient.createDeliveryAgent(request, sessionService.getCurrentProfileId());
            redirectAttributes.addFlashAttribute("successMsg", "Delivery Agent " + request.getFullName() + " created successfully.");
        } catch (Exception e) {
            log.error("Failed to create delivery agent: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to create delivery agent: " + e.getMessage());
        }
        return "redirect:/admin/delivery-agents";
    }

    @PostMapping("/delivery-agents/{id}/activate")
    public String activateDeliveryAgent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";
        profileClient.activateDeliveryAgent(id, sessionService.getCurrentProfileId());
        redirectAttributes.addFlashAttribute("successMsg", "Delivery Agent #" + id + " activated.");
        return "redirect:/admin/delivery-agents";
    }

    @PostMapping("/delivery-agents/{id}/deactivate")
    public String deactivateDeliveryAgent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";
        profileClient.deactivateDeliveryAgent(id, sessionService.getCurrentProfileId());
        redirectAttributes.addFlashAttribute("successMsg", "Delivery Agent #" + id + " deactivated.");
        return "redirect:/admin/delivery-agents";
    }

    // ================= PRODUCTS =================

    @GetMapping("/products")
    public String productsList(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        List<ProductDto> products = getSafeList(productClient.getAllProducts(search, status));

        com.eshoppingzone.website.dto.PagedResponse<ProductDto> pagedProducts = 
                com.eshoppingzone.website.dto.PagedResponse.of(products, page, size);

        model.addAttribute("activeSection", "products");
        model.addAttribute("pagedProducts", pagedProducts);
        model.addAttribute("products", pagedProducts.getContent());
        model.addAttribute("searchQuery", search);
        model.addAttribute("statusFilter", status);
        return "admin/products";
    }

    @GetMapping("/products/new")
    public String newProductForm(Model model, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        List<CategoryDto> categories = getSafeList(productClient.getAllCategories());
        ProductRequestDto emptyReq = ProductRequestDto.builder()
                .category("Electronics")
                .productType("Electronics")
                .manufacturer("EShoppingZone Verified")
                .rating(4.5)
                .stockQuantity(25)
                .build();

        model.addAttribute("activeSection", "products");
        model.addAttribute("productRequest", emptyReq);
        model.addAttribute("product", emptyReq);
        model.addAttribute("categories", categories);
        model.addAttribute("isEdit", false);
        return "admin/product-form";
    }

    @PostMapping("/products/new")
    public String saveNewProduct(
            @Valid @ModelAttribute("productRequest") ProductRequestDto request,
            RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        if (request.getManufacturer() == null || request.getManufacturer().isBlank()) {
            request.setManufacturer("EShoppingZone Verified");
        }
        if (request.getProductType() == null || request.getProductType().isBlank()) {
            request.setProductType(request.getCategory() != null ? request.getCategory() : "General");
        }
        if (request.getRating() == null) {
            request.setRating(4.5);
        }

        try {
            productClient.addProduct(request);
            redirectAttributes.addFlashAttribute("successMsg", "Product published successfully to marketplace catalog.");
        } catch (Exception e) {
            log.error("Failed to add product: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to create product: " + e.getMessage());
        }
        return "redirect:/admin/products";
    }

    @GetMapping("/products/{id}/edit")
    public String editProductForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        try {
            ApiResponse<ProductDto> productResp = productClient.getProductById(id);
            ProductDto product = (productResp != null) ? productResp.getData() : null;
            if (product == null) {
                redirectAttributes.addFlashAttribute("errorMsg", "Product #" + id + " not found.");
                return "redirect:/admin/products";
            }
            List<CategoryDto> categories = getSafeList(productClient.getAllCategories());

            ProductRequestDto req = ProductRequestDto.builder()
                    .productName(product.getProductName())
                    .productType(product.getProductType() != null && !product.getProductType().isBlank() ? product.getProductType() : product.getCategory())
                    .category(product.getCategory())
                    .manufacturer(product.getManufacturer() != null && !product.getManufacturer().isBlank() ? product.getManufacturer() : "EShoppingZone Verified")
                    .price(product.getPrice())
                    .stockQuantity(product.getStockQuantity() != null ? product.getStockQuantity() : 10)
                    .description(product.getDescription())
                    .specification(product.getSpecification())
                    .image(product.getImage())
                    .rating(product.getRating() != null ? product.getRating() : 4.5)
                    .build();

            model.addAttribute("activeSection", "products");
            model.addAttribute("productId", id);
            model.addAttribute("productRequest", req);
            model.addAttribute("product", req);
            model.addAttribute("categories", categories);
            model.addAttribute("isEdit", true);
            return "admin/product-form";
        } catch (Exception e) {
            log.error("Failed to load product #{}: {}", id, e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to load product #" + id + ": " + e.getMessage());
            return "redirect:/admin/products";
        }
    }

    @PostMapping("/products/{id}/edit")
    public String updateProduct(
            @PathVariable Long id,
            @Valid @ModelAttribute("productRequest") ProductRequestDto request,
            RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        if (request.getManufacturer() == null || request.getManufacturer().isBlank()) {
            request.setManufacturer("EShoppingZone Verified");
        }
        if (request.getProductType() == null || request.getProductType().isBlank()) {
            request.setProductType(request.getCategory() != null ? request.getCategory() : "General");
        }
        if (request.getRating() == null) {
            request.setRating(4.5);
        }

        try {
            productClient.updateProduct(id, request);
            redirectAttributes.addFlashAttribute("successMsg", "Product #" + id + " updated successfully.");
        } catch (Exception e) {
            log.error("Failed to update product #{}: {}", id, e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to update product: " + e.getMessage());
        }
        return "redirect:/admin/products";
    }

    @PostMapping("/products/save")
    public String saveOrUpdateProduct(
            @RequestParam(value = "productId", required = false) Long productId,
            @Valid @ModelAttribute("productRequest") ProductRequestDto request,
            RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        if (productId != null && productId > 0) {
            return updateProduct(productId, request, redirectAttributes);
        } else {
            return saveNewProduct(request, redirectAttributes);
        }
    }

    @PostMapping("/products/{id}/delete")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";
        productClient.deleteProduct(id);
        redirectAttributes.addFlashAttribute("successMsg", "Product #" + id + " permanently removed from catalog.");
        return "redirect:/admin/products";
    }

    @PostMapping("/products/{id}/approve")
    public String approveProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";
        productClient.approveProduct(id);
        redirectAttributes.addFlashAttribute("successMsg", "Product #" + id + " APPROVED for marketplace display.");
        return "redirect:/admin/products";
    }

    @PostMapping("/products/{id}/reject")
    public String rejectProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";
        productClient.rejectProduct(id);
        redirectAttributes.addFlashAttribute("successMsg", "Product #" + id + " REJECTED from marketplace display.");
        return "redirect:/admin/products";
    }

    // ================= CATEGORIES =================

    @GetMapping("/categories")
    public String categoriesList(Model model, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        List<CategoryDto> categories = getSafeList(productClient.getAllCategories());
        model.addAttribute("activeSection", "categories");
        model.addAttribute("categories", categories);
        model.addAttribute("newCategory", new CategoryDto());
        return "admin/categories";
    }

    @PostMapping("/categories/new")
    public String createCategory(
            @ModelAttribute("newCategory") CategoryDto request,
            RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        try {
            productClient.createCategory(request);
            redirectAttributes.addFlashAttribute("successMsg", "Category '" + request.getCategoryName() + "' created successfully.");
        } catch (Exception e) {
            log.error("Failed to create category: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to create category: " + e.getMessage());
        }
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";
        productClient.deleteCategory(id);
        redirectAttributes.addFlashAttribute("successMsg", "Category #" + id + " deleted.");
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/{id}/activate")
    public String activateCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";
        productClient.activateCategory(id);
        redirectAttributes.addFlashAttribute("successMsg", "Category #" + id + " activated.");
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/{id}/deactivate")
    public String deactivateCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";
        productClient.deactivateCategory(id);
        redirectAttributes.addFlashAttribute("successMsg", "Category #" + id + " deactivated.");
        return "redirect:/admin/categories";
    }

    // ================= ORDERS =================

    @GetMapping("/orders")
    public String ordersList(
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        List<OrderDto> orders = getSafeList(orderClient.getAllOrders(status));
        List<UserProfileDto> agents = getSafeList(profileClient.getAllDeliveryAgents());

        com.eshoppingzone.website.dto.PagedResponse<OrderDto> pagedOrders = 
                com.eshoppingzone.website.dto.PagedResponse.of(orders, page, size);

        model.addAttribute("activeSection", "orders");
        model.addAttribute("pagedOrders", pagedOrders);
        model.addAttribute("orders", pagedOrders.getContent());
        model.addAttribute("statusFilter", status);
        model.addAttribute("agents", agents);
        return "admin/orders";
    }

    @GetMapping("/orders/{id}")
    public String orderDetails(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        OrderDto order = orderClient.getOrderById(id).getData();
        List<UserProfileDto> agents = getSafeList(profileClient.getAllDeliveryAgents());

        model.addAttribute("activeSection", "orders");
        model.addAttribute("order", order);
        model.addAttribute("agents", agents);
        return "admin/order-details";
    }

    @PostMapping("/orders/{id}/status")
    public String updateOrderStatus(
            @PathVariable Long id,
            @RequestParam("status") String status,
            RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        orderClient.updateOrderStatus(id, new OrderStatusUpdateDto(status));
        redirectAttributes.addFlashAttribute("successMsg", "Order #" + id + " status transitioned to " + status + ".");
        return "redirect:/admin/orders";
    }

    @PostMapping("/orders/{orderId}/assign-delivery")
    public String assignDeliveryAgent(
            @PathVariable Long orderId,
            @RequestParam("deliveryAgentId") Long deliveryAgentId,
            RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        orderClient.assignDeliveryAgent(orderId, deliveryAgentId);
        redirectAttributes.addFlashAttribute("successMsg", "Order #" + orderId + " assigned to Delivery Agent #" + deliveryAgentId + ".");
        return "redirect:/admin/orders";
    }

    @PostMapping("/orders/{orderId}/refund")
    public String processOrderRefund(
            @PathVariable Long orderId,
            @RequestParam(value = "remarks", required = false) String remarks,
            RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        ApiResponse<OrderDto> resp = orderClient.refundOrder(orderId, remarks);
        if (resp != null && resp.isSuccess()) {
            redirectAttributes.addFlashAttribute("successMsg", "Refund completed. Order amount credited back to customer wallet.");
        } else {
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to process refund: " + (resp != null ? resp.getMessage() : "Error"));
        }
        return "redirect:/admin/orders";
    }

    // ================= PAYMENTS =================

    @GetMapping("/payments")
    public String paymentsList(
            @RequestParam(value = "mode", required = false) String mode,
            @RequestParam(value = "status", required = false) String status,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        List<OrderDto> payments = getSafeList(orderClient.getPayments(mode, status));
        model.addAttribute("activeSection", "payments");
        model.addAttribute("payments", payments);
        model.addAttribute("modeFilter", mode);
        model.addAttribute("statusFilter", status);
        return "admin/payments";
    }

    // ================= WALLETS & TRANSACTIONS =================

    @GetMapping("/wallets")
    public String walletsList(Model model, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        List<WalletDto> wallets = getSafeList(walletClient.getAllWallets());
        model.addAttribute("activeSection", "wallets");
        model.addAttribute("wallets", wallets);
        return "admin/wallets";
    }

    @GetMapping("/wallets/{customerId}")
    public String customerWalletDetails(@PathVariable Long customerId, Model model, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        WalletDto wallet = walletClient.getWalletByCustomerId(customerId).getData();
        List<StatementDto> statements = getSafeList(walletClient.getStatements(customerId));

        model.addAttribute("activeSection", "wallets");
        model.addAttribute("wallet", wallet);
        model.addAttribute("statements", statements);
        return "admin/wallets";
    }

    @GetMapping("/transactions")
    public String transactionsList(
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "customerId", required = false) Long customerId,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "15") int size,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        List<StatementDto> transactions = getSafeList(walletClient.getAllTransactions(type, customerId));

        com.eshoppingzone.website.dto.PagedResponse<StatementDto> pagedTransactions = 
                com.eshoppingzone.website.dto.PagedResponse.of(transactions, page, size);

        model.addAttribute("activeSection", "transactions");
        model.addAttribute("pagedTransactions", pagedTransactions);
        model.addAttribute("transactions", pagedTransactions.getContent());
        model.addAttribute("typeFilter", type);
        model.addAttribute("customerIdFilter", customerId);
        return "admin/transactions";
    }

    // ================= REPORTS =================
    // Handled in dedicated AdminReportsWebController (/admin/reports/**)


    // ================= AUDIT LOGS =================

    @GetMapping("/audit-logs")
    public String auditLogsList(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "15") int size,
            Model model, 
            RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        List<AdminAuditLogDto> auditLogs = getSafeList(profileClient.getAuditLogs());

        com.eshoppingzone.website.dto.PagedResponse<AdminAuditLogDto> pagedLogs = 
                com.eshoppingzone.website.dto.PagedResponse.of(auditLogs, page, size);

        model.addAttribute("activeSection", "audit-logs");
        model.addAttribute("pagedLogs", pagedLogs);
        model.addAttribute("auditLogs", pagedLogs.getContent());
        return "admin/audit-logs";
    }

    // ================= PROFILE =================

    @GetMapping("/profile")
    public String adminProfile(Model model, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        Long adminId = sessionService.getCurrentProfileId();
        UserProfileDto profile = profileClient.getCustomerById(adminId).getData();
        if (profile == null) {
            profile = authProfileClient.getProfileById(adminId).getData();
        }

        model.addAttribute("activeSection", "profile");
        model.addAttribute("profile", profile);
        return "admin/profile";
    }

    // ================= COUPONS & DISCOUNTS =================

    @GetMapping("/coupons")
    public String couponsList(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        List<CouponDto> coupons = getSafeList(couponClient.getAllCoupons());

        if (keyword != null && !keyword.isBlank()) {
            String q = keyword.toLowerCase().trim();
            coupons = coupons.stream()
                    .filter(c -> (c.getCode() != null && c.getCode().toLowerCase().contains(q)) ||
                                 (c.getName() != null && c.getName().toLowerCase().contains(q)))
                    .collect(Collectors.toList());
        }

        com.eshoppingzone.website.dto.PagedResponse<CouponDto> pagedCoupons = 
                com.eshoppingzone.website.dto.PagedResponse.of(coupons, page, size);

        model.addAttribute("activeSection", "coupons");
        model.addAttribute("pagedCoupons", pagedCoupons);
        model.addAttribute("coupons", pagedCoupons.getContent());
        model.addAttribute("keyword", keyword);
        return "admin/coupons";
    }

    @GetMapping("/coupons/new")
    public String newCouponForm(Model model, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        CouponRequestDto couponRequest = CouponRequestDto.builder()
                .active(true)
                .minOrderAmount(BigDecimal.ZERO)
                .usageLimit(100)
                .perCustomerLimit(1)
                .startDate(java.time.LocalDateTime.now())
                .endDate(java.time.LocalDateTime.now().plusMonths(3))
                .build();

        model.addAttribute("activeSection", "coupons");
        model.addAttribute("couponRequest", couponRequest);
        model.addAttribute("isEdit", false);
        return "admin/coupon-form";
    }

    @PostMapping("/coupons/new")
    public String createCoupon(
            @Valid @ModelAttribute("couponRequest") CouponRequestDto request,
            org.springframework.validation.BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        if (request.getStartDate() != null && request.getEndDate() != null && request.getEndDate().isBefore(request.getStartDate())) {
            bindingResult.rejectValue("endDate", "error.endDate", "End date cannot be earlier than start date.");
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("activeSection", "coupons");
            model.addAttribute("isEdit", false);
            return "admin/coupon-form";
        }

        try {
            ApiResponse<CouponDto> resp = couponClient.createCoupon(request);
            if (resp != null && resp.isSuccess() && resp.getData() != null) {
                redirectAttributes.addFlashAttribute("successMsg", "Coupon '" + resp.getData().getCode() + "' created successfully!");
                return "redirect:/admin/coupons";
            } else {
                model.addAttribute("activeSection", "coupons");
                model.addAttribute("isEdit", false);
                model.addAttribute("errorMsg", resp != null ? resp.getMessage() : "Failed to create coupon.");
                return "admin/coupon-form";
            }
        } catch (Exception e) {
            log.error("Failed to create coupon: {}", e.getMessage());
            model.addAttribute("activeSection", "coupons");
            model.addAttribute("isEdit", false);
            model.addAttribute("errorMsg", "Failed to create coupon: " + e.getMessage());
            return "admin/coupon-form";
        }
    }

    @GetMapping("/coupons/edit/{id}")
    public String editCouponForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        try {
            ApiResponse<CouponDto> resp = couponClient.getCouponById(id);
            if (resp == null || !resp.isSuccess() || resp.getData() == null) {
                redirectAttributes.addFlashAttribute("errorMsg", "Coupon not found with ID: " + id);
                return "redirect:/admin/coupons";
            }
            CouponDto c = resp.getData();
            CouponRequestDto req = CouponRequestDto.builder()
                    .code(c.getCode())
                    .name(c.getName())
                    .discountPercentage(c.getDiscountPercentage())
                    .minOrderAmount(c.getMinOrderAmount())
                    .maxDiscountAmount(c.getMaxDiscountAmount())
                    .startDate(c.getStartDate())
                    .endDate(c.getEndDate())
                    .usageLimit(c.getUsageLimit())
                    .perCustomerLimit(c.getPerCustomerLimit())
                    .active(c.getActive())
                    .build();

            model.addAttribute("activeSection", "coupons");
            model.addAttribute("couponRequest", req);
            model.addAttribute("couponId", id);
            model.addAttribute("isEdit", true);
            return "admin/coupon-form";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to load coupon: " + e.getMessage());
            return "redirect:/admin/coupons";
        }
    }

    @PostMapping("/coupons/edit/{id}")
    public String updateCoupon(
            @PathVariable Long id,
            @Valid @ModelAttribute("couponRequest") CouponRequestDto request,
            org.springframework.validation.BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";

        if (request.getStartDate() != null && request.getEndDate() != null && request.getEndDate().isBefore(request.getStartDate())) {
            bindingResult.rejectValue("endDate", "error.endDate", "End date cannot be earlier than start date.");
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("activeSection", "coupons");
            model.addAttribute("couponId", id);
            model.addAttribute("isEdit", true);
            return "admin/coupon-form";
        }

        try {
            ApiResponse<CouponDto> resp = couponClient.updateCoupon(id, request);
            if (resp != null && resp.isSuccess() && resp.getData() != null) {
                redirectAttributes.addFlashAttribute("successMsg", "Coupon '" + resp.getData().getCode() + "' updated successfully!");
                return "redirect:/admin/coupons";
            } else {
                model.addAttribute("activeSection", "coupons");
                model.addAttribute("couponId", id);
                model.addAttribute("isEdit", true);
                model.addAttribute("errorMsg", resp != null ? resp.getMessage() : "Failed to update coupon.");
                return "admin/coupon-form";
            }
        } catch (Exception e) {
            log.error("Failed to update coupon: {}", e.getMessage());
            model.addAttribute("activeSection", "coupons");
            model.addAttribute("couponId", id);
            model.addAttribute("isEdit", true);
            model.addAttribute("errorMsg", "Failed to update coupon: " + e.getMessage());
            return "admin/coupon-form";
        }
    }

    @PostMapping("/coupons/{id}/toggle")
    public String toggleCouponStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";
        try {
            ApiResponse<CouponDto> resp = couponClient.toggleCouponStatus(id);
            if (resp != null && resp.isSuccess() && resp.getData() != null) {
                String state = Boolean.TRUE.equals(resp.getData().getActive()) ? "activated" : "deactivated";
                redirectAttributes.addFlashAttribute("successMsg", "Coupon '" + resp.getData().getCode() + "' has been " + state + ".");
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", "Failed to toggle coupon status.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error: " + e.getMessage());
        }
        return "redirect:/admin/coupons";
    }

    @PostMapping("/coupons/{id}/delete")
    public String deleteCoupon(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (!checkAdminAccess(redirectAttributes)) return "redirect:/admin/login";
        try {
            couponClient.deleteCoupon(id);
            redirectAttributes.addFlashAttribute("successMsg", "Coupon deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to delete coupon: " + e.getMessage());
        }
        return "redirect:/admin/coupons";
    }

    // Helper method
    private <T> List<T> getSafeList(ApiResponse<List<T>> response) {
        if (response != null && response.isSuccess() && response.getData() != null) {
            return response.getData();
        }
        return new ArrayList<>();
    }
}
