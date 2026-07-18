package com.nivedita.ecommerce.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.nivedita.ecommerce.dto.response.ProductResponse;
import com.nivedita.ecommerce.entity.Category;
import com.nivedita.ecommerce.entity.Product;
import com.nivedita.ecommerce.repository.CategoryRepository;
import com.nivedita.ecommerce.repository.ProductRepository;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void shouldReturnProductById() {

        Category category = new Category();
        category.setId(1L);
        category.setName("Electronics");

        Product product = new Product();

        product.setId(1L);
        product.setName("iPhone 17");
        product.setDescription("Apple Mobile");
        product.setPrice(BigDecimal.valueOf(99999));
        product.setStockQuantity(20);
        product.setCategory(category);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        ProductResponse response =
                productService.getProductById(1L);

        assertEquals("iPhone 17", response.getName());
        assertEquals(category.getName(), response.getCategoryName());
    }
}