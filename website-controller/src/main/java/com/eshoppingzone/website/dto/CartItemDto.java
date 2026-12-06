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
public class CartItemDto {
    private Long cartItemId;
    private Long productId;
    private String productName;
    private String productImage;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal subtotal;

    public Long getCartItemId() { return cartItemId; }
    public void setCartItemId(Long cartItemId) { this.cartItemId = cartItemId; }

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

    public static CartItemDtoBuilder builder() {
        return new CartItemDtoBuilder();
    }

    public static class CartItemDtoBuilder {
        private Long cartItemId;
        private Long productId;
        private String productName;
        private String productImage;
        private BigDecimal price;
        private Integer quantity;
        private BigDecimal subtotal;

        public CartItemDtoBuilder cartItemId(Long cartItemId) { this.cartItemId = cartItemId; return this; }
        public CartItemDtoBuilder productId(Long productId) { this.productId = productId; return this; }
        public CartItemDtoBuilder productName(String productName) { this.productName = productName; return this; }
        public CartItemDtoBuilder productImage(String productImage) { this.productImage = productImage; return this; }
        public CartItemDtoBuilder price(BigDecimal price) { this.price = price; return this; }
        public CartItemDtoBuilder quantity(Integer quantity) { this.quantity = quantity; return this; }
        public CartItemDtoBuilder subtotal(BigDecimal subtotal) { this.subtotal = subtotal; return this; }

        public CartItemDto build() {
            return new CartItemDto(cartItemId, productId, productName, productImage, price, quantity, subtotal);
        }
    }
}
