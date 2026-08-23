package com.example.machinetest.product;

import com.example.machinetest.dto.ProductPageResponse;
import com.example.machinetest.dto.ProductRequest;
import com.example.machinetest.dto.ProductResponse;
import com.example.machinetest.entity.Product;
import com.example.machinetest.exception.InvalidPageRequestException;
import com.example.machinetest.exception.ProductNotFoundException;
import com.example.machinetest.repository.ProductRepository;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    private static final Map<String, String> SORT_FIELDS = Map.of(
            "name", "name",
            "price", "price",
            "quantity", "quantity",
            "createdAt", "createdAt",
            "updatedAt", "updatedAt");

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        Product product = new Product();
        apply(request, product);
        return toResponse(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public ProductPageResponse findAll(int page, int size, String sortBy, String direction, String name) {
        if (page < 0 || size < 1 || size > 100) {
            throw new InvalidPageRequestException("Page must be zero or greater and size must be between 1 and 100");
        }
        String sortField = SORT_FIELDS.get(sortBy);
        if (sortField == null) {
            throw new InvalidPageRequestException("Unsupported sort field: " + sortBy);
        }
        Sort.Direction sortDirection;
        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException exception) {
            throw new InvalidPageRequestException("Direction must be asc or desc");
        }

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(sortDirection, sortField));
        Page<Product> products = name == null || name.isBlank()
                ? productRepository.findAll(pageRequest)
                : productRepository.findByNameContainingIgnoreCase(name.trim(), pageRequest);
        return new ProductPageResponse(
                products.map(this::toResponse).getContent(),
                products.getNumber(),
                products.getSize(),
                products.getTotalElements(),
                products.getTotalPages());
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(UUID id) {
        return toResponse(productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id)));
    }

    @Transactional
    public ProductResponse update(UUID id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        apply(request, product);
        return toResponse(productRepository.save(product));
    }

    @Transactional
    public void delete(UUID id) {
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        productRepository.deleteById(id);
    }

    private void apply(ProductRequest request, Product product) {
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setQuantity(request.quantity());
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getQuantity(),
                product.getCreatedAt(),
                product.getUpdatedAt());
    }
}