package com.eshoppingzone.order.entity;

public enum OrderStatus {
    // Forward Delivery Lifecycle
    CREATED,
    CONFIRMED,
    PROCESSING,
    PACKED,
    READY_FOR_PICKUP,
    ASSIGNED,
    ACCEPTED,
    ARRIVED,
    PICKED_UP,
    SHIPPED,
    OUT_FOR_DELIVERY,
    DELIVERED,
    CANCELLED,

    // Reverse Logistics & Return/Refund Lifecycle
    REFUND_REQUESTED,
    RETURN_APPROVED,
    PICKUP_PENDING,
    RETURN_PICKED_UP,
    RETURN_IN_TRANSIT,
    RECEIVED_AT_HUB,
    UNDER_INSPECTION,
    RETURN_ACCEPTED,
    REFUND_CREDITED,
    RETURN_COMPLETED,
    RETURN_REJECTED,
    RETURN_RECEIVED,
    REFUNDED
}
