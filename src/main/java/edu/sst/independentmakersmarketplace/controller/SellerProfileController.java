package edu.sst.independentmakersmarketplace.controller;

import edu.sst.independentmakersmarketplace.dto.SellerProfileCreateRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfilePatchRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileResponse;
import edu.sst.independentmakersmarketplace.service.SellerProfileService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/profiles")
public class SellerProfileController {

    private final SellerProfileService sellerProfileService;

    public SellerProfileController(SellerProfileService sellerProfileService) {
        this.sellerProfileService = sellerProfileService;
    }

    @PostMapping
    public ResponseEntity<SellerProfileResponse> create(@Valid @RequestBody SellerProfileCreateRequest request) {
        SellerProfileResponse response = sellerProfileService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public List<SellerProfileResponse> findAll() {
        return sellerProfileService.findAll();
    }

    @GetMapping("/{id}")
    public SellerProfileResponse findById(@PathVariable Long id) {
        return sellerProfileService.findById(id);
    }

    @PutMapping("/{id}")
    public SellerProfileResponse replace(@PathVariable Long id, @Valid @RequestBody SellerProfileReplaceRequest request) {
        return sellerProfileService.replace(id, request);
    }

    @PatchMapping("/{id}")
    public SellerProfileResponse patch(@PathVariable Long id, @Valid @RequestBody SellerProfilePatchRequest request) {
        return sellerProfileService.patch(id, request);
    }

    // GET /api/profiles/search?tag=...
    @GetMapping("/search")
    public List<SellerProfileResponse> searchByTag(@RequestParam String tag) {
        return sellerProfileService.searchByTag(tag);
    }
}
