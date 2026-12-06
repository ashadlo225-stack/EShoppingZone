package com.eshoppingzone.website.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class ProductRequestDto {

    @NotBlank(message = "Product name is required")
    private String productName;

    @NotBlank(message = "Product type is required")
    private String productType;

    @NotBlank(message = "Category is required")
    private String category;

    private Double rating;

    @NotBlank(message = "Manufacturer is required")
    private String manufacturer;

    private String image;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than zero")
    private BigDecimal price;

    private String description;

    private String specification;

    private Integer stockQuantity;

    public ProductRequestDto() {}

    public ProductRequestDto(String productName, String productType, String category, Double rating, String manufacturer, String image, BigDecimal price, String description, String specification, Integer stockQuantity) {
        this.productName = productName;
        this.productType = productType;
        this.category = category;
        this.rating = rating;
        this.manufacturer = manufacturer;
        this.image = image;
        this.price = price;
        this.description = description;
        this.specification = specification;
        this.stockQuantity = stockQuantity;
    }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getProductType() { return productType; }
    public void setProductType(String productType) { this.productType = productType; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }

    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getSpecification() { return specification; }
    public void setSpecification(String specification) { this.specification = specification; }

    public Integer getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }

    public static ProductRequestDtoBuilder builder() {
        return new ProductRequestDtoBuilder();
    }

    public static class ProductRequestDtoBuilder {
        private String productName;
        private String productType;
        private String category;
        private Double rating;
        private String manufacturer;
        private String image;
        private BigDecimal price;
        private String description;
        private String specification;
        private Integer stockQuantity;

        public ProductRequestDtoBuilder productName(String productName) { this.productName = productName; return this; }
        public ProductRequestDtoBuilder productType(String productType) { this.productType = productType; return this; }
        public ProductRequestDtoBuilder category(String category) { this.category = category; return this; }
        public ProductRequestDtoBuilder rating(Double rating) { this.rating = rating; return this; }
        public ProductRequestDtoBuilder manufacturer(String manufacturer) { this.manufacturer = manufacturer; return this; }
        public ProductRequestDtoBuilder image(String image) { this.image = image; return this; }
        public ProductRequestDtoBuilder price(BigDecimal price) { this.price = price; return this; }
        public ProductRequestDtoBuilder description(String description) { this.description = description; return this; }
        public ProductRequestDtoBuilder specification(String specification) { this.specification = specification; return this; }
        public ProductRequestDtoBuilder stockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; return this; }

        public ProductRequestDto build() {
            return new ProductRequestDto(productName, productType, category, rating, manufacturer, image, price, description, specification, stockQuantity);
        }
    }
}
