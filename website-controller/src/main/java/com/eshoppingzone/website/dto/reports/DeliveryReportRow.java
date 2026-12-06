package com.eshoppingzone.website.dto.reports;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Getter
@Setter
@Builder
public class DeliveryReportRow {
    private Long deliveryId;
    private Long orderId;
    private Long deliveryAgentId;
    private String deliveryAgentName;
    private String customerName;
    private String customerAddress;
    private String orderDate;
    private String pickupDate;
    private String deliveryDate;
    private String deliveryStatus;
    private String orderStatus;

    public DeliveryReportRow() {}

    public DeliveryReportRow(Long deliveryId, Long orderId, Long deliveryAgentId, String deliveryAgentName, String customerName, String customerAddress, String orderDate, String pickupDate, String deliveryDate, String deliveryStatus, String orderStatus) {
        this.deliveryId = deliveryId;
        this.orderId = orderId;
        this.deliveryAgentId = deliveryAgentId;
        this.deliveryAgentName = deliveryAgentName;
        this.customerName = customerName;
        this.customerAddress = customerAddress;
        this.orderDate = orderDate;
        this.pickupDate = pickupDate;
        this.deliveryDate = deliveryDate;
        this.deliveryStatus = deliveryStatus;
        this.orderStatus = orderStatus;
    }

    public Long getDeliveryId() { return deliveryId; }
    public void setDeliveryId(Long deliveryId) { this.deliveryId = deliveryId; }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public Long getDeliveryAgentId() { return deliveryAgentId; }
    public void setDeliveryAgentId(Long deliveryAgentId) { this.deliveryAgentId = deliveryAgentId; }

    public String getDeliveryAgentName() { return deliveryAgentName; }
    public void setDeliveryAgentName(String deliveryAgentName) { this.deliveryAgentName = deliveryAgentName; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerAddress() { return customerAddress; }
    public void setCustomerAddress(String customerAddress) { this.customerAddress = customerAddress; }

    public String getOrderDate() { return orderDate; }
    public void setOrderDate(String orderDate) { this.orderDate = orderDate; }

    public String getPickupDate() { return pickupDate; }
    public void setPickupDate(String pickupDate) { this.pickupDate = pickupDate; }

    public String getDeliveryDate() { return deliveryDate; }
    public void setDeliveryDate(String deliveryDate) { this.deliveryDate = deliveryDate; }

    public String getDeliveryStatus() { return deliveryStatus; }
    public void setDeliveryStatus(String deliveryStatus) { this.deliveryStatus = deliveryStatus; }

    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }

    public static DeliveryReportRowBuilder builder() {
        return new DeliveryReportRowBuilder();
    }

    public static class DeliveryReportRowBuilder {
        private Long deliveryId;
        private Long orderId;
        private Long deliveryAgentId;
        private String deliveryAgentName;
        private String customerName;
        private String customerAddress;
        private String orderDate;
        private String pickupDate;
        private String deliveryDate;
        private String deliveryStatus;
        private String orderStatus;

        public DeliveryReportRowBuilder deliveryId(Long deliveryId) { this.deliveryId = deliveryId; return this; }
        public DeliveryReportRowBuilder orderId(Long orderId) { this.orderId = orderId; return this; }
        public DeliveryReportRowBuilder deliveryAgentId(Long deliveryAgentId) { this.deliveryAgentId = deliveryAgentId; return this; }
        public DeliveryReportRowBuilder deliveryAgentName(String deliveryAgentName) { this.deliveryAgentName = deliveryAgentName; return this; }
        public DeliveryReportRowBuilder customerName(String customerName) { this.customerName = customerName; return this; }
        public DeliveryReportRowBuilder customerAddress(String customerAddress) { this.customerAddress = customerAddress; return this; }
        public DeliveryReportRowBuilder orderDate(String orderDate) { this.orderDate = orderDate; return this; }
        public DeliveryReportRowBuilder pickupDate(String pickupDate) { this.pickupDate = pickupDate; return this; }
        public DeliveryReportRowBuilder deliveryDate(String deliveryDate) { this.deliveryDate = deliveryDate; return this; }
        public DeliveryReportRowBuilder deliveryStatus(String deliveryStatus) { this.deliveryStatus = deliveryStatus; return this; }
        public DeliveryReportRowBuilder orderStatus(String orderStatus) { this.orderStatus = orderStatus; return this; }

        public DeliveryReportRow build() {
            return new DeliveryReportRow(deliveryId, orderId, deliveryAgentId, deliveryAgentName, customerName, customerAddress, orderDate, pickupDate, deliveryDate, deliveryStatus, orderStatus);
        }
    }
}
