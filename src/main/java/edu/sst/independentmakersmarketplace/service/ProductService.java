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

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional // needed because owner and tags are loaded lazily
public class ProductService {

    private final ProductRepository productRepository;
    private final SellerProfileRepository sellerProfileRepository;

    public ProductService(ProductRepository productRepository,
                          SellerProfileRepository sellerProfileRepository) {
        this.productRepository = productRepository;
        this.sellerProfileRepository = sellerProfileRepository;
    }

    public ProductResponse create(ProductCreateRequest request) {
        Product product = new Product();
        product.setName(request.getName().trim());
        product.setDescription(request.getDescription().trim());
        product.setTags(cleanList(request.getTags()));
        product.setOwner(getSeller(request.getSellerId()));

        Product saved = productRepository.save(product);
        return ProductResponse.from(saved);
    }

    public List<ProductResponse> findAll() {
        return toResponseList(productRepository.findAll());
    }

    public ProductResponse findById(Long id) {
        return ProductResponse.from(getProduct(id));
    }

    public ProductResponse replace(Long id, ProductReplaceRequest request) {
        Product product = getProduct(id);
        product.setName(request.getName().trim());
        product.setDescription(request.getDescription().trim());
        product.setTags(cleanList(request.getTags()));
        product.setOwner(getSeller(request.getSellerId()));

        Product saved = productRepository.save(product);
        return ProductResponse.from(saved);
    }

    public ProductResponse patch(Long id, ProductPatchRequest request) {
        Product product = getProduct(id);

        // only update the fields that were sent
        if (request.getName() != null) {
            product.setName(checkNotBlank(request.getName(), "name"));
        }
        if (request.getDescription() != null) {
            product.setDescription(checkNotBlank(request.getDescription(), "description"));
        }
        if (request.getTags() != null) {
            product.setTags(cleanList(request.getTags()));
        }
        if (request.getSellerId() != null) {
            product.setOwner(getSeller(request.getSellerId()));
        }

        Product saved = productRepository.save(product);
        return ProductResponse.from(saved);
    }

    public List<ProductResponse> searchByTag(String tag) {
        String cleanTag = checkNotBlank(tag, "tag");
        return toResponseList(productRepository.findDistinctByTag(cleanTag));
    }

    public List<ProductResponse> findByOwnerId(Long ownerId) {
        // check the seller exists so we return 404 instead of an empty list
        getSeller(ownerId);
        return toResponseList(productRepository.findByOwner_Id(ownerId));
    }

    private Product getProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    }

    private SellerProfile getSeller(Long id) {
        return sellerProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Seller profile not found: " + id));
    }

    private List<ProductResponse> toResponseList(List<Product> items) {
        List<ProductResponse> responses = new ArrayList<>();
        for (Product item : items) {
            responses.add(ProductResponse.from(item));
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
