package com.eshoppingzone.product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {
    private Long productId;
    private String productType;
    private String productName;
    private String category;
    private Double rating;
    private String manufacturer;
    private String image;
    private BigDecimal price;
    private String description;
    private String specification;
    private Integer stockQuantity;
    private com.eshoppingzone.product.entity.ProductStatus status;
}
