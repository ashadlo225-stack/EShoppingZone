package com.eshoppingzone.product.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long productId;

    @Column(nullable = false)
    private String productType;

    @Column(nullable = false)
    private String productName;

    @Column(nullable = false)
    private String category;

    private Double rating;

    @Column(nullable = false)
    private String manufacturer;

    @Column(columnDefinition = "TEXT")
    private String image;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String specification;

    @Column(nullable = false)
    @Builder.Default
    private Integer stockQuantity = 50;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ProductStatus status = ProductStatus.PENDING;

    public boolean isInStock(int requestedQty) {
        return this.stockQuantity != null && this.stockQuantity >= requestedQty;
    }
}
