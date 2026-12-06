package com.eshoppingzone.website.dto;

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
public class OrderStatusUpdateDto {
    private String orderStatus;
    private String remarks;
    private String otp;
    private String deliveryProof;

    public OrderStatusUpdateDto() {}

    public OrderStatusUpdateDto(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public OrderStatusUpdateDto(String orderStatus, String remarks, String otp, String deliveryProof) {
        this.orderStatus = orderStatus;
        this.remarks = remarks;
        this.otp = otp;
        this.deliveryProof = deliveryProof;
    }

    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public String getOtp() { return otp; }
    public void setOtp(String otp) { this.otp = otp; }

    public String getDeliveryProof() { return deliveryProof; }
    public void setDeliveryProof(String deliveryProof) { this.deliveryProof = deliveryProof; }

    public static OrderStatusUpdateDtoBuilder builder() {
        return new OrderStatusUpdateDtoBuilder();
    }

    public static class OrderStatusUpdateDtoBuilder {
        private String orderStatus;
        private String remarks;
        private String otp;
        private String deliveryProof;

        public OrderStatusUpdateDtoBuilder orderStatus(String orderStatus) { this.orderStatus = orderStatus; return this; }
        public OrderStatusUpdateDtoBuilder remarks(String remarks) { this.remarks = remarks; return this; }
        public OrderStatusUpdateDtoBuilder otp(String otp) { this.otp = otp; return this; }
        public OrderStatusUpdateDtoBuilder deliveryProof(String deliveryProof) { this.deliveryProof = deliveryProof; return this; }

        public OrderStatusUpdateDto build() {
            return new OrderStatusUpdateDto(orderStatus, remarks, otp, deliveryProof);
        }
    }
}
