package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.SellerProfileCreateRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfilePatchRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileResponse;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.exception.DuplicateEmailException;
import edu.sst.independentmakersmarketplace.exception.ResourceNotFoundException;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SellerProfileService {

    private final SellerProfileRepository sellerProfileRepository;

    public SellerProfileService(SellerProfileRepository sellerProfileRepository) {
        this.sellerProfileRepository = sellerProfileRepository;
    }

    public SellerProfileResponse create(SellerProfileCreateRequest request) {
        if (request == null) {
            throw new edu.sst.independentmakersmarketplace.exception.InvalidInputException("Request body is required");
        }
        String email = InputSupport.requireNonBlank(request.getEmail(), "email");
        ensureEmailAvailable(email, null);

        SellerProfile profile = new SellerProfile();
        profile.setShopName(InputSupport.requireNonBlank(request.getShopName(), "shopName"));
        profile.setEmail(email);
        profile.setDescription(InputSupport.requireNonBlank(request.getDescription(), "description"));
        profile.setCategories(InputSupport.normalizeTags(request.getCategories()));

        return SellerProfileResponse.from(sellerProfileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<SellerProfileResponse> findAll() {
        return sellerProfileRepository.findAll()
                .stream()
                .map(SellerProfileResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public SellerProfileResponse findById(Long id) {
        InputSupport.requirePositiveId(id, "id");
        SellerProfile profile = sellerProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Seller profile not found: " + id));
        return SellerProfileResponse.from(profile);
    }

    public SellerProfileResponse replace(Long id, SellerProfileReplaceRequest request) {
        InputSupport.requirePositiveId(id, "id");
        if (request == null) {
            throw new edu.sst.independentmakersmarketplace.exception.InvalidInputException("Request body is required");
        }
        SellerProfile profile = sellerProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Seller profile not found: " + id));

        String email = InputSupport.requireNonBlank(request.getEmail(), "email");
        ensureEmailAvailable(email, id);

        profile.setShopName(InputSupport.requireNonBlank(request.getShopName(), "shopName"));
        profile.setEmail(email);
        profile.setDescription(InputSupport.requireNonBlank(request.getDescription(), "description"));
        profile.setCategories(InputSupport.normalizeTags(request.getCategories()));

        return SellerProfileResponse.from(sellerProfileRepository.save(profile));
    }

    public SellerProfileResponse patch(Long id, SellerProfilePatchRequest request) {
        InputSupport.requirePositiveId(id, "id");
        if (request == null) {
            throw new edu.sst.independentmakersmarketplace.exception.InvalidInputException("Request body is required");
        }
        SellerProfile profile = sellerProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Seller profile not found: " + id));

        if (request.getEmail() != null) {
            String email = InputSupport.requireNonBlank(request.getEmail(), "email");
            ensureEmailAvailable(email, id);
            profile.setEmail(email);
        }
        if (request.getShopName() != null) {
            profile.setShopName(InputSupport.requireNonBlank(request.getShopName(), "shopName"));
        }
        if (request.getDescription() != null) {
            profile.setDescription(InputSupport.requireNonBlank(request.getDescription(), "description"));
        }
        if (request.getCategories() != null) {
            profile.setCategories(InputSupport.normalizeTags(request.getCategories()));
        }

        return SellerProfileResponse.from(sellerProfileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<SellerProfileResponse> searchByTag(String tag) {
        String normalizedTag = InputSupport.requireNonBlank(tag, "tag");
        return sellerProfileRepository.findDistinctByTag(normalizedTag)
                .stream()
                .map(SellerProfileResponse::from)
                .toList();
    }

    private void ensureEmailAvailable(String email, Long ownId) {
        Optional<SellerProfile> existing = sellerProfileRepository.findByEmailIgnoreCase(email);
        if (existing.isPresent() && !existing.get().getId().equals(ownId)) {
            throw new DuplicateEmailException("Contact email already in use: " + email);
        }
    }
}
