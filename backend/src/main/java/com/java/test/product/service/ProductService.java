package com.java.test.product.service;

import com.java.test.common.response.PageResponse;
import com.java.test.product.dto.ProductRequest;
import com.java.test.product.dto.ProductResponse;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

public interface ProductService {
    ProductResponse create(ProductRequest request);
    ProductResponse getById(Long id);
    PageResponse<ProductResponse> getAll(String keyword, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);
    ProductResponse update(Long id, ProductRequest request);
    void delete(Long id);
}