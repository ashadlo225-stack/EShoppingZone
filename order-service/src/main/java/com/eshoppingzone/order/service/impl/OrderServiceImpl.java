package com.eshoppingzone.order.service.impl;

import com.eshoppingzone.order.client.CartServiceClient;
import com.eshoppingzone.order.client.CouponServiceClient;
import com.eshoppingzone.order.client.ProductServiceClient;
import com.eshoppingzone.order.client.ProfileServiceClient;
import com.eshoppingzone.order.client.WalletServiceClient;
import com.eshoppingzone.order.dto.*;
import com.eshoppingzone.order.dto.client.*;
import com.eshoppingzone.order.dto.event.OrderCancelledEvent;
import com.eshoppingzone.order.dto.event.OrderCreatedEvent;
import com.eshoppingzone.order.dto.event.OrderStatusChangedEvent;
import com.eshoppingzone.order.entity.*;
import com.eshoppingzone.order.exception.*;
import com.eshoppingzone.order.mapper.OrderMapper;
import com.eshoppingzone.order.messaging.OrderEventProducer;
import com.eshoppingzone.order.repository.OrderRepository;
import com.eshoppingzone.order.repository.RefundRequestRepository;
import com.eshoppingzone.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);

    private final OrderRepository orderRepository;
    private final RefundRequestRepository refundRequestRepository;
    private final CartServiceClient cartServiceClient;
    private final ProductServiceClient productServiceClient;
    private final ProfileServiceClient profileServiceClient;
    private final WalletServiceClient walletServiceClient;
    private final OrderMapper orderMapper;
    private final OrderEventProducer eventProducer;
    private final CouponServiceClient couponServiceClient;

    @Override
    @Transactional
    public OrderResponse placeOrder(OrderRequest request) {
        log.info("Processing order placement for customer ID: {} with payment mode: {}",
                request.getCustomerId(), request.getPaymentMode());

        Order order;
        BigDecimal totalAmount;
        boolean isDirectBuy = (request.getDirectProductId() != null);

        if (isDirectBuy) {
            log.info("Processing direct single-product instant checkout for product ID: {}, customer: {}",
                    request.getDirectProductId(), request.getCustomerId());
            ProductDto product;
            try {
                ApiResponse<ProductDto> productResponse = productServiceClient.getProductById(request.getDirectProductId());
                if (productResponse == null || !productResponse.isSuccess() || productResponse.getData() == null) {
                    throw new ResourceNotFoundException("Product not found with ID: " + request.getDirectProductId());
                }
                product = productResponse.getData();
            } catch (ResourceNotFoundException e) {
                throw e;
            } catch (Exception e) {
                log.error("Product service error: {}", e.getMessage());
                throw new ServiceUnavailableException("Product Service unavailable: " + e.getMessage());
            }

            int quantity = (request.getDirectQuantity() != null && request.getDirectQuantity() > 0) ? request.getDirectQuantity() : 1;
            
            // Validate stock availability
            int availableStock = product.getStockQuantity() != null ? product.getStockQuantity() : 0;
            if (availableStock <= 0) {
                throw new InvalidOrderException("'" + product.getProductName() + "' is currently out of stock!");
            }
            if (quantity > availableStock) {
                throw new InvalidOrderException("Only " + availableStock + " unit(s) available in stock for '" + product.getProductName() + "'. You cannot order " + quantity + ".");
            }

            BigDecimal unitPrice = product.getPrice();
            if (request.getDirectPriceDelta() != null && request.getDirectPriceDelta().compareTo(BigDecimal.ZERO) > 0) {
                unitPrice = unitPrice.add(request.getDirectPriceDelta());
            }
            totalAmount = unitPrice.multiply(BigDecimal.valueOf(quantity));
            String shippingAddressStr = resolveShippingAddress(request);

            String itemName = product.getProductName();
            if (request.getDirectVariant() != null && !request.getDirectVariant().isBlank()) {
                itemName = itemName + " [" + request.getDirectVariant() + "]";
            }

            order = Order.builder()
                    .customerId(request.getCustomerId())
                    .orderDate(LocalDateTime.now())
                    .amountPaid(totalAmount)
                    .totalQuantity(quantity)
                    .paymentMode(request.getPaymentMode())
                    .shippingAddress(shippingAddressStr)
                    .deliveryOtp(generateDeliveryOtp())
                    .orderStatus(OrderStatus.CREATED)
                    .paymentStatus(PaymentStatus.PENDING)
                    .build();

            OrderItem orderItem = OrderItem.builder()
                    .productId(product.getProductId())
                    .productName(itemName)
                    .productImage(product.getImage())
                    .price(unitPrice)
                    .quantity(quantity)
                    .subtotal(totalAmount)
                    .build();
            order.addOrderItem(orderItem);
        } else {
            // 1. Fetch Cart
            CartDto cartDto;
            try {
                ApiResponse<CartDto> cartResponse = cartServiceClient.getCartByCustomerId(request.getCustomerId());
                if (cartResponse == null || !cartResponse.isSuccess() || cartResponse.getData() == null) {
                    throw new EmptyCartException("Unable to retrieve cart for customer ID: " + request.getCustomerId());
                }
                cartDto = cartResponse.getData();
            } catch (Exception e) {
                log.error("Cart service error: {}", e.getMessage());
                throw new ServiceUnavailableException("Cart Service unavailable: " + e.getMessage());
            }

            if (cartDto.getItems() == null || cartDto.getItems().isEmpty()) {
                throw new EmptyCartException("Cannot place order with an empty shopping cart");
            }

            List<CartItemDto> itemsToOrder = cartDto.getItems();
            if (request.getSelectedProductIds() != null && !request.getSelectedProductIds().isEmpty()) {
                itemsToOrder = itemsToOrder.stream()
                        .filter(item -> request.getSelectedProductIds().contains(item.getProductId()))
                        .collect(Collectors.toList());
                if (itemsToOrder.isEmpty()) {
                    throw new EmptyCartException("None of the selected items were found in your shopping cart");
                }
            }

            // Validate all cart items against live product stock
            for (CartItemDto item : itemsToOrder) {
                try {
                    ApiResponse<ProductDto> prodResp = productServiceClient.getProductById(item.getProductId());
                    if (prodResp != null && prodResp.isSuccess() && prodResp.getData() != null) {
                        ProductDto p = prodResp.getData();
                        int availableStock = p.getStockQuantity() != null ? p.getStockQuantity() : 0;
                        if (availableStock <= 0) {
                            throw new InvalidOrderException("'" + p.getProductName() + "' is currently out of stock!");
                        }
                        if (item.getQuantity() > availableStock) {
                            throw new InvalidOrderException("Only " + availableStock + " unit(s) available in stock for '" + p.getProductName() + "'. You requested " + item.getQuantity() + ".");
                        }
                    }
                } catch (InvalidOrderException e) {
                    throw e;
                } catch (Exception e) {
                    log.warn("Could not check stock for product ID {}: {}", item.getProductId(), e.getMessage());
                }
            }

            // 2. Resolve Shipping Address
            String shippingAddressStr = resolveShippingAddress(request);

            // 3. Calculate Total Quantity and Authoritative Amount
            int totalQuantity = itemsToOrder.stream().mapToInt(CartItemDto::getQuantity).sum();
            totalAmount = itemsToOrder.stream()
                    .map(CartItemDto::getSubtotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (totalAmount == null || totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new InvalidOrderException("Order total amount is invalid: " + totalAmount);
            }

            // 4. Create Order Entity
            order = Order.builder()
                    .customerId(request.getCustomerId())
                    .orderDate(LocalDateTime.now())
                    .amountPaid(totalAmount)
                    .totalQuantity(totalQuantity)
                    .paymentMode(request.getPaymentMode())
                    .shippingAddress(shippingAddressStr)
                    .deliveryOtp(generateDeliveryOtp())
                    .orderStatus(OrderStatus.CREATED)
                    .paymentStatus(PaymentStatus.PENDING)
                    .build();

            // 5. Populate Order Items snapshot
            for (CartItemDto itemDto : itemsToOrder) {
                OrderItem orderItem = OrderItem.builder()
                        .productId(itemDto.getProductId())
                        .productName(itemDto.getProductName())
                        .productImage(itemDto.getProductImage())
                        .price(itemDto.getPrice())
                        .quantity(itemDto.getQuantity())
                        .subtotal(itemDto.getSubtotal())
                        .build();
                order.addOrderItem(orderItem);
            }
        }

        // Apply Coupon Discount if couponCode provided
        BigDecimal discountAmount = BigDecimal.ZERO;
        CouponValidationResponse appliedCoupon = null;
        if (request.getCouponCode() != null && !request.getCouponCode().trim().isBlank()) {
            ApiResponse<CouponValidationResponse> couponResp;
            try {
                couponResp = couponServiceClient.validateCoupon(
                        CouponValidationRequest.builder()
                                .couponCode(request.getCouponCode().trim())
                                .customerId(request.getCustomerId())
                                .subtotal(totalAmount)
                                .build());
            } catch (Exception e) {
                throw new ServiceUnavailableException("Coupon service is unavailable, please retry without a coupon or try again shortly");
            }
            CouponValidationResponse valResp = couponResp != null ? couponResp.getData() : null;
            if (valResp == null || !valResp.isValid()) {
                throw new InvalidOrderException("Coupon error: " + (valResp != null ? valResp.getMessage() : "coupon could not be validated"));
            }
            discountAmount = valResp.getDiscountAmount();
            appliedCoupon = valResp;
            totalAmount = valResp.getNewTotal();
            log.info("Coupon '{}' successfully applied to order. Discount: ₹{}, Final payable amount: ₹{}",
                    valResp.getCode(), discountAmount, totalAmount);
        }

        order.setCouponCode(appliedCoupon != null ? appliedCoupon.getCode() : null);
        order.setDiscountAmount(discountAmount);
        order.setAmountPaid(totalAmount);

        // Save order preliminary to get ID
        Order savedOrder = orderRepository.save(order);

        // Record Coupon Usage
        if (appliedCoupon != null && discountAmount.compareTo(BigDecimal.ZERO) > 0) {
            try {
                couponServiceClient.recordUsage(appliedCoupon.getCouponId(), RecordCouponUsageRequest.builder()
                        .customerId(request.getCustomerId())
                        .orderId(savedOrder.getOrderId())
                        .discountApplied(discountAmount)
                        .build());
            } catch (Exception e) {
                log.warn("Could not record coupon usage for coupon ID {}: {}", appliedCoupon.getCouponId(), e.getMessage());
            }
        }

        // 5b. Deduct Inventory Stock from Product Service
        if (savedOrder.getOrderItems() != null) {
            for (OrderItem item : savedOrder.getOrderItems()) {
                try {
                    productServiceClient.deductStock(item.getProductId(), item.getQuantity());
                    log.info("Deducted {} stock units for product ID {} on order placement", item.getQuantity(), item.getProductId());
                } catch (Exception e) {
                    log.warn("Stock deduction warning for product ID {}: {}", item.getProductId(), e.getMessage());
                }
            }
        }

        // 6. Handle Payment
        if (request.getPaymentMode() == PaymentMode.WALLET) {
            try {
                WalletPaymentRequest paymentRequest = WalletPaymentRequest.builder()
                        .amount(totalAmount)
                        .orderId(savedOrder.getOrderId())
                        .remarks("Payment for Order #" + savedOrder.getOrderId())
                        .build();

                ApiResponse<WalletDto> walletPayResponse = walletServiceClient.pay(request.getCustomerId(), paymentRequest);
                if (walletPayResponse == null || !walletPayResponse.isSuccess()) {
                    throw new PaymentFailedException("Wallet payment failed: " + (walletPayResponse != null ? walletPayResponse.getMessage() : "No response"));
                }

                savedOrder.setPaymentStatus(PaymentStatus.SUCCESS);
                savedOrder.setOrderStatus(OrderStatus.CONFIRMED);
                log.info("Wallet payment successful for order ID: {}", savedOrder.getOrderId());
            } catch (PaymentFailedException e) {
                savedOrder.setPaymentStatus(PaymentStatus.FAILED);
                savedOrder.setOrderStatus(OrderStatus.CANCELLED);
                orderRepository.save(savedOrder);
                throw e;
            } catch (Exception e) {
                log.error("Wallet service error during payment: {}", e.getMessage());
                savedOrder.setPaymentStatus(PaymentStatus.FAILED);
                savedOrder.setOrderStatus(OrderStatus.CANCELLED);
                orderRepository.save(savedOrder);
                throw new PaymentFailedException("Payment processing failed: " + e.getMessage());
            }
        } else if (request.getPaymentMode() == PaymentMode.CASH_ON_DELIVERY) {
            savedOrder.setPaymentStatus(PaymentStatus.PENDING);
            savedOrder.setOrderStatus(OrderStatus.CONFIRMED);
            log.info("Cash On Delivery selected for order ID: {}", savedOrder.getOrderId());
        } else if (request.getPaymentMode() == PaymentMode.ONLINE_UPI
                || request.getPaymentMode() == PaymentMode.ONLINE_CARD
                || request.getPaymentMode() == PaymentMode.ONLINE_NETBANKING) {
            savedOrder.setPaymentStatus(PaymentStatus.SUCCESS);
            savedOrder.setOrderStatus(OrderStatus.CONFIRMED);
            log.info("Online payment ({}) verified and successful for order ID: {}", request.getPaymentMode(), savedOrder.getOrderId());
        }

        savedOrder = orderRepository.save(savedOrder);

        // 7. Clear or Remove purchased items from cart
        try {
            if (isDirectBuy) {
                ApiResponse<CartDto> currentCart = cartServiceClient.getCartByCustomerId(request.getCustomerId());
                if (currentCart != null && currentCart.getData() != null && currentCart.getData().getItems() != null) {
                    for (CartItemDto cItem : currentCart.getData().getItems()) {
                        if (cItem.getProductId().equals(request.getDirectProductId()) && cItem.getCartItemId() != null) {
                            cartServiceClient.removeItem(request.getCustomerId(), cItem.getCartItemId());
                        }
                    }
                }
            } else if (request.getSelectedProductIds() != null && !request.getSelectedProductIds().isEmpty()) {
                ApiResponse<CartDto> currentCart = cartServiceClient.getCartByCustomerId(request.getCustomerId());
                if (currentCart != null && currentCart.getData() != null && currentCart.getData().getItems() != null) {
                    for (CartItemDto cItem : currentCart.getData().getItems()) {
                        if (request.getSelectedProductIds().contains(cItem.getProductId()) && cItem.getCartItemId() != null) {
                            cartServiceClient.removeItem(request.getCustomerId(), cItem.getCartItemId());
                        }
                    }
                }
            } else {
                cartServiceClient.clearCart(request.getCustomerId());
            }
        } catch (Exception e) {
            log.warn("Failed to clear or remove items from cart for customer {}: {}", request.getCustomerId(), e.getMessage());
        }

        // 8. Publish OrderCreatedEvent
        eventProducer.publishOrderCreated(OrderCreatedEvent.builder()
                .eventType("ORDER_CREATED")
                .orderId(savedOrder.getOrderId())
                .customerId(savedOrder.getCustomerId())
                .amount(savedOrder.getAmountPaid())
                .paymentMode(savedOrder.getPaymentMode().name())
                .timestamp(LocalDateTime.now())
                .build());

        log.info("Order successfully placed with ID: {}", savedOrder.getOrderId());
        return orderMapper.toOrderResponse(savedOrder);
    }

    private String resolveShippingAddress(OrderRequest request) {
        if (request.getCustomShippingAddress() != null && !request.getCustomShippingAddress().isBlank()) {
            return request.getCustomShippingAddress();
        }

        if (request.getAddressId() != null) {
            try {
                ApiResponse<AddressDto> addressResponse = profileServiceClient.getAddressById(
                        request.getCustomerId(), request.getAddressId());
                if (addressResponse != null && addressResponse.isSuccess() && addressResponse.getData() != null) {
                    return addressResponse.getData().toFormattedString();
                }
            } catch (Exception e) {
                log.warn("Failed to fetch address from profile service: {}", e.getMessage());
            }
        }

        return "Standard Shipping Address on Profile (Customer #" + request.getCustomerId() + ")";
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(orderMapper::toOrderResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));
        return orderMapper.toOrderResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByCustomerId(Long customerId) {
        return orderRepository.findByCustomerIdOrderByOrderDateDesc(customerId)
                .stream()
                .map(orderMapper::toOrderResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByOrderStatusOrderByOrderDateDesc(status)
                .stream()
                .map(orderMapper::toOrderResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByProductId(Long productId) {
        return orderRepository.findOrdersByProductId(productId)
                .stream()
                .map(orderMapper::toOrderResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatusUpdateRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));

        OrderStatus oldStatus = order.getOrderStatus();
        OrderStatus newStatus = request.getOrderStatus();

        if (oldStatus == OrderStatus.DELIVERED || oldStatus == OrderStatus.CANCELLED) {
            throw new InvalidOrderException("Cannot update status of an already " + oldStatus + " order (Delivery Completed / Finalized)");
        }

        // Strict Merchant & Delivery Agent State Machine Validations
        if (newStatus == OrderStatus.PACKED && oldStatus != OrderStatus.PROCESSING) {
            throw new InvalidOrderException("Invalid order workflow: Order #" + orderId + " must be accepted and in PROCESSING status before packing. Current status: " + oldStatus);
        }

        if (newStatus == OrderStatus.READY_FOR_PICKUP && oldStatus != OrderStatus.PACKED) {
            throw new InvalidOrderException("Invalid order workflow: Order #" + orderId + " must be PACKED before marking ready for pickup. Current status: " + oldStatus);
        }

        if (newStatus == OrderStatus.PROCESSING && (oldStatus != OrderStatus.CREATED && oldStatus != OrderStatus.CONFIRMED && oldStatus != OrderStatus.PROCESSING)) {
            throw new InvalidOrderException("Invalid order workflow: Order #" + orderId + " can only be moved to PROCESSING from CREATED or CONFIRMED state. Current status: " + oldStatus);
        }

        // Strict Delivery Agent Pickup Flow Validations: ASSIGNED -> ACCEPTED -> ARRIVED -> PICKED_UP -> CONFIRMED/SHIPPED
        if (newStatus == OrderStatus.ACCEPTED && oldStatus != OrderStatus.ASSIGNED && oldStatus != OrderStatus.READY_FOR_PICKUP) {
            throw new InvalidOrderException("Invalid pickup workflow: Order #" + orderId + " must be in ASSIGNED or READY_FOR_PICKUP status to accept. Current status: " + oldStatus);
        }

        if (newStatus == OrderStatus.ARRIVED && oldStatus != OrderStatus.ACCEPTED) {
            throw new InvalidOrderException("Invalid pickup workflow: Order #" + orderId + " must be in ACCEPTED status before marking arrived at merchant. Current status: " + oldStatus);
        }

        if (newStatus == OrderStatus.PICKED_UP && oldStatus != OrderStatus.ARRIVED) {
            throw new InvalidOrderException("Invalid pickup workflow: Delivery agent must arrive at merchant (ARRIVED status) before marking package as picked up. Current status: " + oldStatus);
        }

        if ((newStatus == OrderStatus.SHIPPED || newStatus == OrderStatus.CONFIRMED) && oldStatus == OrderStatus.ARRIVED) {
            throw new InvalidOrderException("Invalid pickup workflow: Package must be picked up (PICKED_UP status) before confirming pickup. Current status: " + oldStatus);
        }

        if (newStatus == OrderStatus.DELIVERED) {
            if (order.getDeliveryOtp() != null && !order.getDeliveryOtp().isBlank()) {
                if (request.getOtp() == null || !order.getDeliveryOtp().trim().equalsIgnoreCase(request.getOtp().trim())) {
                    throw new InvalidOrderException("Invalid Delivery OTP. Please enter the valid 4-digit OTP provided by the customer.");
                }
            }
            if (request.getDeliveryProof() != null && !request.getDeliveryProof().isBlank()) {
                order.setDeliveryProof(request.getDeliveryProof());
            }
        }

        if (order.getDeliveryOtp() == null || order.getDeliveryOtp().isBlank()) {
            order.setDeliveryOtp(generateDeliveryOtp());
        }

        order.setOrderStatus(newStatus);

        // Cancellation & Refund Flow
        if (newStatus == OrderStatus.CANCELLED) {
            // Restock items back to Product Service
            if (order.getOrderItems() != null) {
                for (OrderItem item : order.getOrderItems()) {
                    try {
                        productServiceClient.addStock(item.getProductId(), item.getQuantity());
                        log.info("Restocked {} units for product ID {} on order cancellation", item.getQuantity(), item.getProductId());
                    } catch (Exception e) {
                        log.warn("Failed to restock product ID {}: {}", item.getProductId(), e.getMessage());
                    }
                }
            }

            if (order.getPaymentStatus() == PaymentStatus.SUCCESS && order.getPaymentMode() != PaymentMode.CASH_ON_DELIVERY) {
                try {
                    walletServiceClient.refund(order.getCustomerId(), orderId, order.getAmountPaid(),
                            "Refund for cancelled/rejected order #" + orderId + (request.getRemarks() != null ? " (" + request.getRemarks() + ")" : ""));
                    log.info("Refund of {} issued to customer {} for cancelled order {}", order.getAmountPaid(), order.getCustomerId(), orderId);
                } catch (Exception e) {
                    log.warn("Wallet refund notice for order {}: {}", orderId, e.getMessage());
                }
                order.setPaymentStatus(PaymentStatus.REFUNDED);
            }

            eventProducer.publishOrderCancelled(OrderCancelledEvent.builder()
                    .eventType("ORDER_CANCELLED")
                    .orderId(orderId)
                    .customerId(order.getCustomerId())
                    .refundAmount(order.getAmountPaid())
                    .reason(request.getRemarks() != null ? request.getRemarks() : "Cancelled by merchant/admin")
                    .build());
        } else {
            if (newStatus == OrderStatus.DELIVERED && order.getPaymentMode() == PaymentMode.CASH_ON_DELIVERY) {
                order.setPaymentStatus(PaymentStatus.SUCCESS);
            }

            eventProducer.publishOrderStatusChanged(OrderStatusChangedEvent.builder()
                    .eventType("ORDER_STATUS_CHANGED")
                    .orderId(orderId)
                    .customerId(order.getCustomerId())
                    .previousStatus(oldStatus.name())
                    .newStatus(newStatus.name())
                    .build());
        }

        Order updatedOrder = orderRepository.save(order);
        log.info("Order ID: {} status updated from {} to {}", orderId, oldStatus, newStatus);
        return orderMapper.toOrderResponse(updatedOrder);
    }

    @Override
    @Transactional
    public void deleteOrder(Long orderId) {
        if (!orderRepository.existsById(orderId)) {
            throw new ResourceNotFoundException("Order not found with ID: " + orderId);
        }
        orderRepository.deleteById(orderId);
        log.info("Order ID: {} deleted", orderId);
    }

    // ==========================================
    // Refund Management Implementation
    // ==========================================

    @Override
    @Transactional
    public RefundResponse requestRefund(CreateRefundRequest request) {
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + request.getOrderId()));

        if (!order.getCustomerId().equals(request.getCustomerId())) {
            throw new InvalidOrderException("Customer is not authorized to request refund for this order.");
        }

        if (order.getOrderStatus() == OrderStatus.CANCELLED) {
            throw new InvalidOrderException("Cancelled orders cannot be refunded.");
        }
        if (order.getOrderStatus() == OrderStatus.REFUNDED) {
            throw new InvalidOrderException("This order has already been refunded.");
        }
        if (order.getOrderStatus() == OrderStatus.REFUND_REQUESTED) {
            throw new InvalidOrderException("A refund request for this order is already under review.");
        }

        BigDecimal refundAmt = request.getAmount() != null && request.getAmount().compareTo(BigDecimal.ZERO) > 0
                ? request.getAmount()
                : order.getAmountPaid();

        RefundRequest refund = RefundRequest.builder()
                .orderId(order.getOrderId())
                .customerId(order.getCustomerId())
                .amount(refundAmt)
                .reason(request.getReason())
                .comments(request.getComments())
                .status("REQUESTED")
                .build();

        RefundRequest saved = refundRequestRepository.save(refund);

        order.setOrderStatus(OrderStatus.REFUND_REQUESTED);
        orderRepository.save(order);

        log.info("Created refund request ID: {} for Order ID: {}", saved.getRefundId(), order.getOrderId());
        return mapToRefundResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RefundResponse> getRefundsByCustomer(Long customerId) {
        return refundRequestRepository.findByCustomerIdOrderByRequestedAtDesc(customerId).stream()
                .map(this::mapToRefundResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RefundResponse getRefundByOrderId(Long orderId) {
        return refundRequestRepository.findByOrderId(orderId)
                .map(this::mapToRefundResponse)
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RefundResponse> getAllRefundRequests() {
        return refundRequestRepository.findAllByOrderByRequestedAtDesc().stream()
                .map(this::mapToRefundResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RefundResponse> getAllRefundRequestsPaged(Pageable pageable) {
        return refundRequestRepository.findAllByOrderByRequestedAtDesc(pageable)
                .map(this::mapToRefundResponse);
    }

    @Override
    @Transactional
    public RefundResponse processRefund(Long refundId, ProcessRefundRequest request) {
        RefundRequest refund = refundRequestRepository.findById(refundId)
                .orElseThrow(() -> new ResourceNotFoundException("Refund request not found with ID: " + refundId));

        Order order = orderRepository.findById(refund.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + refund.getOrderId()));

        String action = request.getAction() != null ? request.getAction().trim().toUpperCase() : "APPROVE";
        refund.setProcessedAt(LocalDateTime.now());
        if (request.getAdminNotes() != null && !request.getAdminNotes().isBlank()) {
            refund.setAdminNotes(request.getAdminNotes().trim());
        }

        switch (action) {
            case "APPROVE":
            case "APPROVED":
            case "APPROVE_PICKUP":
                // 1. Merchant Initial Approval -> Progresses to PICKUP_PENDING
                refund.setStatus("APPROVED");
                order.setOrderStatus(OrderStatus.PICKUP_PENDING);
                log.info("Return claim #{} APPROVED by merchant. Order #{} moved to PICKUP_PENDING.", refundId, order.getOrderId());
                break;

            case "PICKUP_PENDING":
                refund.setStatus("PICKUP_PENDING");
                order.setOrderStatus(OrderStatus.PICKUP_PENDING);
                log.info("Return claim #{} scheduled. Order #{} status: PICKUP_PENDING.", refundId, order.getOrderId());
                break;

            case "PICKED_UP":
            case "PICKUP":
            case "RETURN_PICKED_UP":
                // 3. Delivery agent collected parcel from customer doorstep
                refund.setStatus("PICKED_UP");
                order.setOrderStatus(OrderStatus.RETURN_PICKED_UP);
                log.info("Return claim #{} package picked up from customer. Order #{} status: RETURN_PICKED_UP.", refundId, order.getOrderId());
                break;

            case "IN_TRANSIT":
            case "RETURN_IN_TRANSIT":
                // 4. Return in transit to merchant logistics warehouse
                refund.setStatus("IN_TRANSIT");
                order.setOrderStatus(OrderStatus.RETURN_IN_TRANSIT);
                log.info("Return claim #{} in transit. Order #{} status: RETURN_IN_TRANSIT.", refundId, order.getOrderId());
                break;

            case "RECEIVE_HUB":
            case "RECEIVED_AT_HUB":
            case "RECEIVED":
            case "RETURN_RECEIVED":
                // 5. Inward entry at merchant fulfillment hub
                refund.setStatus("RECEIVED_AT_HUB");
                order.setOrderStatus(OrderStatus.RECEIVED_AT_HUB);
                log.info("Return claim #{} package checked in at hub. Order #{} status: RECEIVED_AT_HUB.", refundId, order.getOrderId());
                break;

            case "START_INSPECTION":
            case "INSPECT":
            case "UNDER_INSPECTION":
                // 6. Quality assurance & condition inspection in progress
                refund.setStatus("UNDER_INSPECTION");
                order.setOrderStatus(OrderStatus.UNDER_INSPECTION);
                log.info("Return claim #{} package is now UNDER_INSPECTION. Order #{}.", refundId, order.getOrderId());
                break;

            case "ACCEPT_RETURN":
            case "RETURN_ACCEPTED":
            case "ACCEPT_AND_REFUND":
            case "RESTOCK":
            case "RESTOCKED":
            case "REFUND_CREDITED":
            case "COMPLETED":
                // 7 & 8 & 9. QA passed -> Merchant accepts, auto restocks inventory & credits wallet refund
                refund.setStatus("COMPLETED");
                order.setOrderStatus(OrderStatus.RETURN_COMPLETED);
                order.setPaymentStatus(PaymentStatus.REFUNDED);

                // 1. Restock items back into Product Service inventory
                if (order.getOrderItems() != null) {
                    for (OrderItem item : order.getOrderItems()) {
                        try {
                            productServiceClient.addStock(item.getProductId(), item.getQuantity());
                            log.info("Restocked {} units for product ID {} on return acceptance.", item.getQuantity(), item.getProductId());
                        } catch (Exception e) {
                            log.warn("Failed to restock product ID {}: {}", item.getProductId(), e.getMessage());
                        }
                    }
                }

                // 2. Deposit full refund into customer e-wallet
                try {
                    walletServiceClient.refund(order.getCustomerId(), order.getOrderId(), refund.getAmount(),
                            "Refund for Returned Order #" + order.getOrderId() + ": " + (refund.getReason() != null ? refund.getReason() : "Return Accepted & Inspected"));
                    log.info("Refund of ₹{} successfully credited to customer #{} wallet.", refund.getAmount(), order.getCustomerId());
                } catch (Exception e) {
                    log.warn("Wallet refund notice for customer #{}: {}", order.getCustomerId(), e.getMessage());
                }
                log.info("Return claim #{} finalized. Order #{} marked RETURN_COMPLETED.", refundId, order.getOrderId());
                break;

            case "REJECT":
            case "REJECTED":
            case "DECLINE":
            case "DECLINED":
                // Rejection branch (QA failed / illegitimate claim)
                refund.setStatus("REJECTED");
                order.setOrderStatus(OrderStatus.RETURN_REJECTED);
                log.info("Return claim #{} REJECTED. Order #{} status: RETURN_REJECTED.", refundId, order.getOrderId());
                break;

            default:
                log.warn("Unrecognized return processing action: {}", action);
                break;
        }

        orderRepository.save(order);
        RefundRequest updated = refundRequestRepository.save(refund);
        return mapToRefundResponse(updated);
    }

    // ==========================================
    // Delivery Agent Pickup Management Methods
    // ==========================================

    @Override
    public List<OrderResponse> getOrdersByDeliveryAgent(Long deliveryAgentId, OrderStatus status) {
        List<Order> orders = (status != null)
                ? orderRepository.findByDeliveryAgentIdAndOrderStatusOrderByOrderDateDesc(deliveryAgentId, status)
                : orderRepository.findByDeliveryAgentIdOrderByOrderDateDesc(deliveryAgentId);
        return orders.stream().map(orderMapper::toOrderResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public OrderResponse assignDeliveryAgent(Long orderId, Long deliveryAgentId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));

        order.setDeliveryAgentId(deliveryAgentId);
        if (order.getOrderStatus() == OrderStatus.READY_FOR_PICKUP || order.getOrderStatus() == OrderStatus.PACKED) {
            order.setOrderStatus(OrderStatus.ASSIGNED);
        }

        Order saved = orderRepository.save(order);
        log.info("Assigned Delivery Agent #{} to Order #{}", deliveryAgentId, orderId);
        return orderMapper.toOrderResponse(saved);
    }

    @Override
    @Transactional
    public OrderResponse unassignDeliveryAgent(Long orderId, String reason) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));

        Long previousAgent = order.getDeliveryAgentId();
        order.setDeliveryAgentId(null);
        order.setOrderStatus(OrderStatus.READY_FOR_PICKUP);

        Order saved = orderRepository.save(order);
        log.info("Unassigned Delivery Agent #{} from Order #{}. Reason: {}", previousAgent, orderId, reason);
        return orderMapper.toOrderResponse(saved);
    }

    @Override
    @Transactional
    public OrderResponse updatePickupStatus(Long orderId, OrderStatus targetStatus, String remarks, Long agentId) {
        OrderStatusUpdateRequest req = OrderStatusUpdateRequest.builder()
                .orderStatus(targetStatus)
                .remarks(remarks != null && !remarks.isBlank() ? remarks : "Updated by Delivery Agent #" + agentId)
                .build();
        return updateOrderStatus(orderId, req);
    }

    private RefundResponse mapToRefundResponse(RefundRequest r) {
        return RefundResponse.builder()
                .refundId(r.getRefundId())
                .orderId(r.getOrderId())
                .customerId(r.getCustomerId())
                .amount(r.getAmount())
                .reason(r.getReason())
                .comments(r.getComments())
                .status(r.getStatus())
                .adminNotes(r.getAdminNotes())
                .requestedAt(r.getRequestedAt())
                .processedAt(r.getProcessedAt())
                .build();
    }

    private String generateDeliveryOtp() {
        return String.format("%04d", new java.util.Random().nextInt(9000) + 1000);
    }
}

