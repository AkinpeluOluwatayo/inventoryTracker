package com.inventorytracker.service;

import com.inventorytracker.persistence.entity.Product;
import com.inventorytracker.persistence.repository.ProductRepository;
import com.inventorytracker.service.dto.ProductRequest;
import com.inventorytracker.service.dto.ProductResponse;
import com.inventorytracker.service.exception.ProductNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    @Override
    @Transactional
    public ProductResponse create(ProductRequest request) {
        log.info("Creating product with name='{}' quantity={}", request.getName(), request.getQuantity());

        if (productRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException(
                    "A product with the name '" + request.getName() + "' already exists.");
        }

        Product product = Product.builder()
                .name(request.getName())
                .quantity(request.getQuantity())
                .build();

        Product saved = productRepository.save(product);
        log.info("Product created with id={}", saved.getId());
        return toResponse(saved);
    }

    @Override
    public List<ProductResponse> findAll() {
        log.debug("Fetching all products");
        return productRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public ProductResponse findById(Long id) {
        log.debug("Fetching product id={}", id);
        return toResponse(getOrThrow(id));
    }

    @Override
    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        log.info("Updating product id={}", id);
        Product product = getOrThrow(id);
        product.setName(request.getName());
        product.setQuantity(request.getQuantity());
        return toResponse(product);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.info("Deleting product id={}", id);
        productRepository.delete(getOrThrow(id));
    }

    private Product getOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    private ProductResponse toResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .quantity(product.getQuantity())
                .build();
    }
}
