package com.eshoppingzone.website.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Data
@Getter
@Setter
@Builder
public class OrderItemDto {
    private Long orderItemId;
    private Long productId;
    private String productName;
    private String productImage;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal subtotal;

    public OrderItemDto() {}

    public OrderItemDto(Long orderItemId, Long productId, String productName, String productImage, BigDecimal price, Integer quantity, BigDecimal subtotal) {
        this.orderItemId = orderItemId;
        this.productId = productId;
        this.productName = productName;
        this.productImage = productImage;
        this.price = price;
        this.quantity = quantity;
        this.subtotal = subtotal;
    }

    public Long getOrderItemId() { return orderItemId; }
    public void setOrderItemId(Long orderItemId) { this.orderItemId = orderItemId; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getProductImage() { return productImage; }
    public void setProductImage(String productImage) { this.productImage = productImage; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }

    public static OrderItemDtoBuilder builder() {
        return new OrderItemDtoBuilder();
    }

    public static class OrderItemDtoBuilder {
        private Long orderItemId;
        private Long productId;
        private String productName;
        private String productImage;
        private BigDecimal price;
        private Integer quantity;
        private BigDecimal subtotal;

        public OrderItemDtoBuilder orderItemId(Long orderItemId) { this.orderItemId = orderItemId; return this; }
        public OrderItemDtoBuilder productId(Long productId) { this.productId = productId; return this; }
        public OrderItemDtoBuilder productName(String productName) { this.productName = productName; return this; }
        public OrderItemDtoBuilder productImage(String productImage) { this.productImage = productImage; return this; }
        public OrderItemDtoBuilder price(BigDecimal price) { this.price = price; return this; }
        public OrderItemDtoBuilder quantity(Integer quantity) { this.quantity = quantity; return this; }
        public OrderItemDtoBuilder subtotal(BigDecimal subtotal) { this.subtotal = subtotal; return this; }

        public OrderItemDto build() {
            return new OrderItemDto(orderItemId, productId, productName, productImage, price, quantity, subtotal);
        }
    }
}
