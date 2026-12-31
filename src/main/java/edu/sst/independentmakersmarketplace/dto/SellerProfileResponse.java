package edu.sst.independentmakersmarketplace.dto;

import edu.sst.independentmakersmarketplace.entity.SellerProfile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SellerProfileResponse {

    private Long id;
    private String shopName;
    private String email;
    private String description;
    private List<String> categories;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public SellerProfileResponse() {
    }

    public static SellerProfileResponse from(SellerProfile profile) {
        SellerProfileResponse response = new SellerProfileResponse();
        response.setId(profile.getId());
        response.setShopName(profile.getShopName());
        response.setEmail(profile.getEmail());
        response.setDescription(profile.getDescription());
        response.setCategories(profile.getCategories() == null
                ? List.of()
                : new ArrayList<>(profile.getCategories()));
        response.setCreatedAt(profile.getCreatedAt());
        response.setUpdatedAt(profile.getUpdatedAt());
        return response;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
