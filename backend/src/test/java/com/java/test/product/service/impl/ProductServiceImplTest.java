package com.java.test.product.service.impl;

import com.java.test.common.exception.BadRequestException;
import com.java.test.common.exception.ResourceNotFoundException;
import com.java.test.common.response.PageResponse;
import com.java.test.product.dto.ProductRequest;
import com.java.test.product.dto.ProductResponse;
import com.java.test.product.entity.Product;
import com.java.test.product.mapper.ProductMapper;
import com.java.test.product.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private ProductServiceImpl productService;

    @Test
    void create_shouldSaveAndReturnProductResponse() {
      ProductRequest request = new ProductRequest();
        request.setName("MacBook Pro");
        request.setDescription("Apple M3");
        request.setPrice(new BigDecimal("25000000"));
        Product entity = Product.builder()
                .id(1L)
                .name("MacBook Pro")
                .description("Apple M3")
                .price(new BigDecimal("25000000"))
                .build();
        ProductResponse expected = ProductResponse.builder()
                .id(1L)
                .name("MacBook Pro")
                .description("Apple M3")
                .price(new BigDecimal("25000000"))
                .build();

        when(productMapper.toEntity(request)).thenReturn(entity);
        when(productRepository.save(entity)).thenReturn(entity);
        when(productMapper.toResponse(entity)).thenReturn(expected);

        ProductResponse actual = productService.create(request);

        assertNotNull(actual);
        assertEquals(1L, actual.getId());
        assertEquals("MacBook Pro", actual.getName());
        verify(productRepository).save(entity);
    }

    @Test
    void getById_shouldThrowResourceNotFound_whenMissing() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.getById(99L));
    }

    @Test
    void getAll_shouldThrowBadRequest_whenMinPriceGreaterThanMaxPrice() {
        Pageable pageable = PageRequest.of(0, 10);

        assertThrows(BadRequestException.class, () ->
                productService.getAll("mac", new BigDecimal("2000"), new BigDecimal("1000"), pageable));
        verifyNoInteractions(productRepository);
    }

    @Test
    void getAll_shouldThrowBadRequest_whenPriceIsNegative() {
        Pageable pageable = PageRequest.of(0, 10);

        assertThrows(BadRequestException.class, () ->
                productService.getAll(null, new BigDecimal("-1"), null, pageable));
        assertThrows(BadRequestException.class, () ->
                productService.getAll(null, null, new BigDecimal("-100"), pageable));
        verifyNoInteractions(productRepository);
    }

    @Test
    @SuppressWarnings("unchecked")
    void getAll_shouldReturnPagedProducts() {
        Pageable pageable = PageRequest.of(0, 10);
        Product entity = Product.builder().id(1L).name("Keyboard").price(new BigDecimal("500000")).build();
        ProductResponse response = ProductResponse.builder().id(1L).name("Keyboard").price(new BigDecimal("500000")).build();
        Page<Product> page = new PageImpl<>(List.of(entity), pageable, 1);

        when(productRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);
        when(productMapper.toResponse(entity)).thenReturn(response);

        PageResponse<ProductResponse> result = productService.getAll("key", null, null, pageable);

        assertEquals(1, result.getContent().size());
        assertEquals(1L, result.getTotalElements());
        assertEquals("Keyboard", result.getContent().get(0).getName());
    }

    @Test
    void delete_shouldDeleteProduct_whenExists() {
        Product entity = Product.builder().id(1L).name("Mouse").price(new BigDecimal("200000")).build();
        when(productRepository.findById(1L)).thenReturn(Optional.of(entity));

        productService.delete(1L);

        verify(productRepository).delete(entity);
    }
}