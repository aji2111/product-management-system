package com.java.test.product.service;

import com.java.test.common.response.PageResponse;
import com.java.test.product.dto.ProductRequest;
import com.java.test.product.dto.ProductResponse;
import org.springframework.data.domain.Pageable;

public interface ProductService {
    ProductResponse create(ProductRequest request);
    ProductResponse getById(Long id);
    PageResponse<ProductResponse> getAll(Pageable pageable);
    ProductResponse update(Long id, ProductRequest request);
    void delete(Long id);
}