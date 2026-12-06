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
public class CategoryDto {
    private Long categoryId;
    private String categoryName;
    private String description;
    private Boolean active;

    public CategoryDto() {}

    public CategoryDto(Long categoryId, String categoryName, String description, Boolean active) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.description = description;
        this.active = active;
    }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public static CategoryDtoBuilder builder() {
        return new CategoryDtoBuilder();
    }

    public static class CategoryDtoBuilder {
        private Long categoryId;
        private String categoryName;
        private String description;
        private Boolean active;

        public CategoryDtoBuilder categoryId(Long categoryId) { this.categoryId = categoryId; return this; }
        public CategoryDtoBuilder categoryName(String categoryName) { this.categoryName = categoryName; return this; }
        public CategoryDtoBuilder description(String description) { this.description = description; return this; }
        public CategoryDtoBuilder active(Boolean active) { this.active = active; return this; }

        public CategoryDto build() {
            return new CategoryDto(categoryId, categoryName, description, active);
        }
    }
}
