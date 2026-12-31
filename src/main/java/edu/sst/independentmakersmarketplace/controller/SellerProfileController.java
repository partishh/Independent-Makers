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
    public ResponseEntity<SellerProfileResponse> create(
            @Valid @RequestBody SellerProfileCreateRequest request
    ) {
        return ControllerSupport.execute(HttpStatus.CREATED, () -> sellerProfileService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<SellerProfileResponse>> findAll() {
        return ResponseEntity.ok(sellerProfileService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SellerProfileResponse> findById(@PathVariable Long id) {
        return ControllerSupport.execute(HttpStatus.OK, () -> sellerProfileService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SellerProfileResponse> replace(
            @PathVariable Long id,
            @Valid @RequestBody SellerProfileReplaceRequest request
    ) {
        return ControllerSupport.execute(HttpStatus.OK, () -> sellerProfileService.replace(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<SellerProfileResponse> patch(
            @PathVariable Long id,
            @Valid @RequestBody SellerProfilePatchRequest request
    ) {
        return ControllerSupport.execute(HttpStatus.OK, () -> sellerProfileService.patch(id, request));
    }

    @GetMapping("/search")
    public ResponseEntity<List<SellerProfileResponse>> searchByTag(@RequestParam String tag) {
        return ControllerSupport.execute(HttpStatus.OK, () -> sellerProfileService.searchByTag(tag));
    }
}
