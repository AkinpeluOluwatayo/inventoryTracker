package com.inventorytracker.service;

import com.inventorytracker.service.dto.ProductRequest;
import com.inventorytracker.service.dto.ProductResponse;

import java.util.List;

public interface ProductService {

    ProductResponse create(ProductRequest request);

    List<ProductResponse> findAll();

    ProductResponse findById(Long id);

    ProductResponse update(Long id, ProductRequest request);

    void delete(Long id);
}
