package com.eshoppingzone.product.mapper;

import com.eshoppingzone.product.dto.ProductRequest;
import com.eshoppingzone.product.dto.ProductResponse;
import com.eshoppingzone.product.entity.Product;
import com.eshoppingzone.product.entity.ProductStatus;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public static final String DEFAULT_PRODUCT_IMAGE = "/images/default-product.webp";

    public Product toEntity(ProductRequest request) {
        if (request == null) return null;
        String image = (request.getImage() != null && !request.getImage().isBlank())
                ? request.getImage()
                : DEFAULT_PRODUCT_IMAGE;
        return Product.builder()
                .productName(request.getProductName())
                .productType(request.getProductType())
                .category(request.getCategory())
                .rating(request.getRating() != null ? request.getRating() : 4.0)
                .manufacturer(request.getManufacturer())
                .image(image)
                .price(request.getPrice())
                .description(request.getDescription())
                .specification(request.getSpecification())
                .stockQuantity(request.getStockQuantity() != null ? request.getStockQuantity() : 50)
                .status(ProductStatus.PENDING)
                .build();
    }


    public ProductResponse toResponse(Product product) {
        if (product == null) return null;
        // Always supply a default image so null-image products don't break the UI
        String image = (product.getImage() != null && !product.getImage().isBlank())
                ? product.getImage()
                : DEFAULT_PRODUCT_IMAGE;
        return ProductResponse.builder()
                .productId(product.getProductId())
                .productName(product.getProductName())
                .productType(product.getProductType())
                .category(product.getCategory())
                .rating(product.getRating())
                .manufacturer(product.getManufacturer())
                .image(image)
                .price(product.getPrice())
                .description(product.getDescription())
                .specification(product.getSpecification())
                .stockQuantity(product.getStockQuantity() != null ? product.getStockQuantity() : 0)
                .status(product.getStatus())
                .build();
    }
}
