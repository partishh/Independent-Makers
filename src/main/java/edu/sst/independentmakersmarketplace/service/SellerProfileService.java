package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.SellerProfileCreateRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfilePatchRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileResponse;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.exception.DuplicateEmailException;
import edu.sst.independentmakersmarketplace.exception.InvalidInputException;
import edu.sst.independentmakersmarketplace.exception.ResourceNotFoundException;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional // needed because categories are loaded lazily
public class SellerProfileService {

    private final SellerProfileRepository sellerProfileRepository;

    public SellerProfileService(SellerProfileRepository sellerProfileRepository) {
        this.sellerProfileRepository = sellerProfileRepository;
    }

    public SellerProfileResponse create(SellerProfileCreateRequest request) {
        String email = request.getEmail().trim();
        if (sellerProfileRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new DuplicateEmailException("Email already in use: " + email);
        }

        SellerProfile profile = new SellerProfile();
        profile.setShopName(request.getShopName().trim());
        profile.setEmail(email);
        profile.setDescription(request.getDescription().trim());
        profile.setCategories(cleanList(request.getCategories()));

        SellerProfile saved = sellerProfileRepository.save(profile);
        return SellerProfileResponse.from(saved);
    }

    public List<SellerProfileResponse> findAll() {
        return toResponseList(sellerProfileRepository.findAll());
    }

    public SellerProfileResponse findById(Long id) {
        return SellerProfileResponse.from(getProfile(id));
    }

    public SellerProfileResponse replace(Long id, SellerProfileReplaceRequest request) {
        SellerProfile profile = getProfile(id);
        String email = request.getEmail().trim();
        checkEmailNotTaken(email, id);

        profile.setShopName(request.getShopName().trim());
        profile.setEmail(email);
        profile.setDescription(request.getDescription().trim());
        profile.setCategories(cleanList(request.getCategories()));

        SellerProfile saved = sellerProfileRepository.save(profile);
        return SellerProfileResponse.from(saved);
    }

    public SellerProfileResponse patch(Long id, SellerProfilePatchRequest request) {
        SellerProfile profile = getProfile(id);

        // only update the fields that were sent
        if (request.getShopName() != null) {
            profile.setShopName(checkNotBlank(request.getShopName(), "shopName"));
        }
        if (request.getEmail() != null) {
            String email = checkNotBlank(request.getEmail(), "email");
            checkEmailNotTaken(email, id);
            profile.setEmail(email);
        }
        if (request.getDescription() != null) {
            profile.setDescription(checkNotBlank(request.getDescription(), "description"));
        }
        if (request.getCategories() != null) {
            profile.setCategories(cleanList(request.getCategories()));
        }

        SellerProfile saved = sellerProfileRepository.save(profile);
        return SellerProfileResponse.from(saved);
    }

    public List<SellerProfileResponse> searchByTag(String tag) {
        String cleanTag = checkNotBlank(tag, "tag");
        return toResponseList(sellerProfileRepository.findDistinctByTag(cleanTag));
    }

    private SellerProfile getProfile(Long id) {
        return sellerProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Seller profile not found: " + id));
    }

    // a seller is allowed to keep their own email when updating
    private void checkEmailNotTaken(String email, Long id) {
        Optional<SellerProfile> existing = sellerProfileRepository.findByEmailIgnoreCase(email);
        if (existing.isPresent() && !existing.get().getId().equals(id)) {
            throw new DuplicateEmailException("Email already in use: " + email);
        }
    }

    private List<SellerProfileResponse> toResponseList(List<SellerProfile> items) {
        List<SellerProfileResponse> responses = new ArrayList<>();
        for (SellerProfile item : items) {
            responses.add(SellerProfileResponse.from(item));
        }
        return responses;
    }

    // used by patch, because the patch DTO allows fields to be missing
    private String checkNotBlank(String value, String field) {
        if (value.trim().isEmpty()) {
            throw new InvalidInputException(field + " must not be blank");
        }
        return value.trim();
    }

    // trims the values and removes repeated ones (ignoring case)
    private List<String> cleanList(List<String> values) {
        List<String> result = new ArrayList<>();
        if (values == null) {
            return result;
        }
        for (String value : values) {
            String trimmed = value.trim();
            boolean alreadyAdded = false;
            for (String added : result) {
                if (added.equalsIgnoreCase(trimmed)) {
                    alreadyAdded = true;
                }
            }
            if (!alreadyAdded) {
                result.add(trimmed);
            }
        }
        return result;
    }
}
