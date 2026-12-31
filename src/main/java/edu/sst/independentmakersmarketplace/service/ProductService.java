package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.ProductCreateRequest;
import edu.sst.independentmakersmarketplace.dto.ProductPatchRequest;
import edu.sst.independentmakersmarketplace.dto.ProductReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.ProductResponse;
import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.exception.InvalidInputException;
import edu.sst.independentmakersmarketplace.exception.ResourceNotFoundException;
import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final SellerProfileRepository sellerProfileRepository;

    public ProductService(
            ProductRepository productRepository,
            SellerProfileRepository sellerProfileRepository
    ) {
        this.productRepository = productRepository;
        this.sellerProfileRepository = sellerProfileRepository;
    }

    public ProductResponse create(ProductCreateRequest request) {
        if (request == null) {
            throw new InvalidInputException("Request body is required");
        }
        InputSupport.requirePositiveId(request.getSellerId(), "sellerId");
        SellerProfile owner = requireOwner(request.getSellerId());

        Product product = new Product();
        product.setName(InputSupport.requireNonBlank(request.getName(), "name"));
        product.setDescription(InputSupport.requireNonBlank(request.getDescription(), "description"));
        product.setTags(InputSupport.normalizeTags(request.getTags()));
        product.setOwner(owner);

        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        return productRepository.findAll()
                .stream()
                .map(ProductResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        InputSupport.requirePositiveId(id, "id");
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product listing not found: " + id));
        return ProductResponse.from(product);
    }

    public ProductResponse replace(Long id, ProductReplaceRequest request) {
        InputSupport.requirePositiveId(id, "id");
        if (request == null) {
            throw new InvalidInputException("Request body is required");
        }
        InputSupport.requirePositiveId(request.getSellerId(), "sellerId");

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product listing not found: " + id));
        SellerProfile owner = requireOwner(request.getSellerId());

        product.setName(InputSupport.requireNonBlank(request.getName(), "name"));
        product.setDescription(InputSupport.requireNonBlank(request.getDescription(), "description"));
        product.setTags(InputSupport.normalizeTags(request.getTags()));
        product.setOwner(owner);

        return ProductResponse.from(productRepository.save(product));
    }

    public ProductResponse patch(Long id, ProductPatchRequest request) {
        InputSupport.requirePositiveId(id, "id");
        if (request == null) {
            throw new InvalidInputException("Request body is required");
        }
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product listing not found: " + id));

        if (request.getSellerId() != null) {
            InputSupport.requirePositiveId(request.getSellerId(), "sellerId");
            product.setOwner(requireOwner(request.getSellerId()));
        }
        if (request.getName() != null) {
            product.setName(InputSupport.requireNonBlank(request.getName(), "name"));
        }
        if (request.getDescription() != null) {
            product.setDescription(InputSupport.requireNonBlank(request.getDescription(), "description"));
        }
        if (request.getTags() != null) {
            product.setTags(InputSupport.normalizeTags(request.getTags()));
        }

        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> searchByTag(String tag) {
        String normalizedTag = InputSupport.requireNonBlank(tag, "tag");
        return productRepository.findDistinctByTag(normalizedTag)
                .stream()
                .map(ProductResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findByOwnerId(Long ownerId) {
        InputSupport.requirePositiveId(ownerId, "ownerId");
        if (!sellerProfileRepository.existsById(ownerId)) {
            throw new ResourceNotFoundException("Seller profile not found: " + ownerId);
        }
        return productRepository.findByOwner_Id(ownerId)
                .stream()
                .map(ProductResponse::from)
                .toList();
    }

    private SellerProfile requireOwner(Long sellerId) {
        return sellerProfileRepository.findById(sellerId)
                .orElseThrow(() -> new ResourceNotFoundException("Seller profile not found: " + sellerId));
    }
}
