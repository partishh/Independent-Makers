package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Partial update payload for SellerProfile.
 * Omitted fields and explicit null values preserve existing stored values;
 * supplied non-null fields overwrite their counterparts after validation.
 */
public class SellerProfilePatchRequest {

    @Size(max = 150, message = "Shop name must not exceed 150 characters")
    private String shopName;

    @Email(message = "Contact email must be a valid email address")
    @Size(max = 255, message = "Contact email must not exceed 255 characters")
    private String email;

    @Size(max = 2000, message = "Shop description must not exceed 2000 characters")
    private String description;

    private List<@NotBlank(message = "Category tag must not be blank") @Size(max = 64, message = "Category tag must not exceed 64 characters") String> categories;

    public SellerProfilePatchRequest() {
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getCategories() {
        return categories;
    }

    public void setCategories(List<String> categories) {
        this.categories = categories;
    }
}
