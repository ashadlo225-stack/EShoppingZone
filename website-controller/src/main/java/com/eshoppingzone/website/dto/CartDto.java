package com.eshoppingzone.website.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@Getter
@Setter
@Builder
public class CartDto {
    private Long cartId;
    private Long customerId;
    private List<CartItemDto> items;
    private BigDecimal totalPrice;

    public Long getCartId() { return cartId; }
    public void setCartId(Long cartId) { this.cartId = cartId; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public List<CartItemDto> getItems() { return items != null ? items : new ArrayList<>(); }
    public void setItems(List<CartItemDto> items) { this.items = items; }

    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }

    public static CartDtoBuilder builder() {
        return new CartDtoBuilder();
    }

    public static class CartDtoBuilder {
        private Long cartId;
        private Long customerId;
        private List<CartItemDto> items = new ArrayList<>();
        private BigDecimal totalPrice;

        public CartDtoBuilder cartId(Long cartId) { this.cartId = cartId; return this; }
        public CartDtoBuilder customerId(Long customerId) { this.customerId = customerId; return this; }
        public CartDtoBuilder items(List<CartItemDto> items) { this.items = items; return this; }
        public CartDtoBuilder totalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; return this; }

        public CartDto build() {
            return new CartDto(cartId, customerId, items, totalPrice);
        }
    }
}
