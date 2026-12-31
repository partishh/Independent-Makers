package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Partial update payload for Product.
 * Omitted fields and explicit null values preserve existing stored values;
 * supplied non-null fields overwrite their counterparts after validation.
 */
public class ProductPatchRequest {

    @Size(max = 150, message = "Product name must not exceed 150 characters")
    private String name;

    @Size(max = 2000, message = "Product description must not exceed 2000 characters")
    private String description;

    private List<@NotBlank(message = "Category tag must not be blank") @Size(max = 64, message = "Category tag must not exceed 64 characters") String> tags;

    @Positive(message = "Seller ID must be positive")
    private Long sellerId;

    public ProductPatchRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public void setSellerId(Long sellerId) {
        this.sellerId = sellerId;
    }
}
