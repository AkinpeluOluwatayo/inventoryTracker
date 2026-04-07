package com.inventorytracker.service;

import com.inventorytracker.service.dto.ProductRequest;
import com.inventorytracker.service.dto.ProductResponse;
import com.inventorytracker.service.exception.ProductNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
class ProductServiceIntegrationTest {

    @Autowired
    private ProductService productService;

    @Test
    @DisplayName("CRUD flow: create → findById → update → delete")
    void fullCrudFlow() {
        ProductRequest createRequest = ProductRequest.builder()
                .name("Widget")
                .quantity(100)
                .build();

        ProductResponse created = productService.create(createRequest);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getName()).isEqualTo("Widget");
        assertThat(created.getQuantity()).isEqualTo(100);

        ProductResponse found = productService.findById(created.getId());
        assertThat(found).isEqualTo(created);

        List<ProductResponse> all = productService.findAll();
        assertThat(all).hasSizeGreaterThanOrEqualTo(1)
                       .extracting(ProductResponse::getName)
                       .contains("Widget");

        ProductRequest updateRequest = ProductRequest.builder()
                .name("Widget Pro")
                .quantity(250)
                .build();

        ProductResponse updated = productService.update(created.getId(), updateRequest);
        assertThat(updated.getName()).isEqualTo("Widget Pro");
        assertThat(updated.getQuantity()).isEqualTo(250);

        productService.delete(created.getId());
        assertThatThrownBy(() -> productService.findById(created.getId()))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    @DisplayName("Creating a product with a duplicate name throws IllegalArgumentException")
    void duplicateNameThrows() {
        productService.create(ProductRequest.builder().name("UniqueItem").quantity(10).build());

        assertThatThrownBy(() ->
                productService.create(ProductRequest.builder().name("UniqueItem").quantity(5).build()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    @DisplayName("Looking up a non-existent id throws ProductNotFoundException")
    void notFoundThrows() {
        assertThatThrownBy(() -> productService.findById(99_999L))
                .isInstanceOf(ProductNotFoundException.class);
    }
}
