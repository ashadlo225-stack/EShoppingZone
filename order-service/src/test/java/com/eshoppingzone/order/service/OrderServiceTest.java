package com.eshoppingzone.order.service;

import com.eshoppingzone.order.client.CartServiceClient;
import com.eshoppingzone.order.client.ProductServiceClient;
import com.eshoppingzone.order.client.ProfileServiceClient;
import com.eshoppingzone.order.client.WalletServiceClient;
import com.eshoppingzone.order.dto.ApiResponse;
import com.eshoppingzone.order.dto.OrderRequest;
import com.eshoppingzone.order.dto.OrderResponse;
import com.eshoppingzone.order.dto.client.CartDto;
import com.eshoppingzone.order.dto.client.CartItemDto;
import com.eshoppingzone.order.dto.client.WalletDto;
import com.eshoppingzone.order.entity.Order;
import com.eshoppingzone.order.entity.OrderStatus;
import com.eshoppingzone.order.entity.PaymentMode;
import com.eshoppingzone.order.entity.PaymentStatus;
import com.eshoppingzone.order.exception.EmptyCartException;
import com.eshoppingzone.order.mapper.OrderMapper;
import com.eshoppingzone.order.messaging.OrderEventProducer;
import com.eshoppingzone.order.repository.OrderRepository;
import com.eshoppingzone.order.repository.RefundRequestRepository;
import com.eshoppingzone.order.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private RefundRequestRepository refundRequestRepository;

    @Mock
    private CartServiceClient cartServiceClient;

    @Mock
    private ProductServiceClient productServiceClient;

    @Mock
    private ProfileServiceClient profileServiceClient;

    @Mock
    private WalletServiceClient walletServiceClient;

    @Mock
    private OrderEventProducer eventProducer;

    @Mock
    private com.eshoppingzone.order.client.CouponServiceClient couponServiceClient;

    @Spy
    private OrderMapper orderMapper = new OrderMapper();

    private OrderServiceImpl orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderServiceImpl(
                orderRepository,
                refundRequestRepository,
                cartServiceClient,
                productServiceClient,
                profileServiceClient,
                walletServiceClient,
                orderMapper,
                eventProducer,
                couponServiceClient
        );
    }

    @Test
    @DisplayName("Should successfully place order with Cash on Delivery")
    void shouldPlaceOrderWithCOD() {
        Long customerId = 1L;
        CartItemDto item = CartItemDto.builder()
                .productId(10L)
                .productName("Smartphone")
                .price(new BigDecimal("500.00"))
                .quantity(1)
                .subtotal(new BigDecimal("500.00"))
                .build();

        CartDto cartDto = CartDto.builder()
                .cartId(1L)
                .customerId(customerId)
                .items(Collections.singletonList(item))
                .totalPrice(new BigDecimal("500.00"))
                .build();

        when(cartServiceClient.getCartByCustomerId(customerId)).thenReturn(ApiResponse.ok(cartDto));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> {
            Order o = i.getArgument(0);
            o.setOrderId(1001L);
            return o;
        });

        OrderRequest request = OrderRequest.builder()
                .customerId(customerId)
                .customShippingAddress("123 Test St, Test City")
                .paymentMode(PaymentMode.CASH_ON_DELIVERY)
                .build();

        OrderResponse response = orderService.placeOrder(request);

        assertNotNull(response);
        assertEquals(1001L, response.getOrderId());
        assertEquals(OrderStatus.CONFIRMED, response.getOrderStatus());
        assertEquals(PaymentStatus.PENDING, response.getPaymentStatus());
        assertEquals(PaymentMode.CASH_ON_DELIVERY, response.getPaymentMode());
        verify(cartServiceClient, times(1)).clearCart(customerId);
        verify(eventProducer, times(1)).publishOrderCreated(any());
    }

    @Test
    @DisplayName("Should successfully place order with Wallet payment")
    void shouldPlaceOrderWithWallet() {
        Long customerId = 1L;
        CartItemDto item = CartItemDto.builder()
                .productId(10L)
                .productName("Headphones")
                .price(new BigDecimal("200.00"))
                .quantity(1)
                .subtotal(new BigDecimal("200.00"))
                .build();

        CartDto cartDto = CartDto.builder()
                .cartId(1L)
                .customerId(customerId)
                .items(Collections.singletonList(item))
                .totalPrice(new BigDecimal("200.00"))
                .build();

        when(cartServiceClient.getCartByCustomerId(customerId)).thenReturn(ApiResponse.ok(cartDto));
        when(walletServiceClient.pay(eq(customerId), any())).thenReturn(ApiResponse.ok(WalletDto.builder().build()));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> {
            Order o = i.getArgument(0);
            o.setOrderId(2001L);
            return o;
        });

        OrderRequest request = OrderRequest.builder()
                .customerId(customerId)
                .customShippingAddress("456 Main St, Metropolis")
                .paymentMode(PaymentMode.WALLET)
                .build();

        OrderResponse response = orderService.placeOrder(request);

        assertNotNull(response);
        assertEquals(2001L, response.getOrderId());
        assertEquals(OrderStatus.CONFIRMED, response.getOrderStatus());
        assertEquals(PaymentStatus.SUCCESS, response.getPaymentStatus());
        assertEquals(PaymentMode.WALLET, response.getPaymentMode());
        verify(walletServiceClient, times(1)).pay(eq(customerId), any());
        verify(cartServiceClient, times(1)).clearCart(customerId);
    }

    @Test
    @DisplayName("Should throw EmptyCartException when cart has no items")
    void shouldThrowWhenCartIsEmpty() {
        Long customerId = 1L;
        CartDto cartDto = CartDto.builder()
                .cartId(1L)
                .customerId(customerId)
                .items(Collections.emptyList())
                .totalPrice(BigDecimal.ZERO)
                .build();

        when(cartServiceClient.getCartByCustomerId(customerId)).thenReturn(ApiResponse.ok(cartDto));

        OrderRequest request = OrderRequest.builder()
                .customerId(customerId)
                .paymentMode(PaymentMode.CASH_ON_DELIVERY)
                .build();

        assertThrows(EmptyCartException.class, () -> orderService.placeOrder(request));
    }
}
