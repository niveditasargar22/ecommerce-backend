package com.nivedita.ecommerce.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.nivedita.ecommerce.dto.request.ProductRequest;
import com.nivedita.ecommerce.dto.response.ProductResponse;
import com.nivedita.ecommerce.service.ProductService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/products")
@Validated
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponse createProduct(
            @Valid @RequestBody ProductRequest request) {

        return productService.createProduct(request);
    }
    @GetMapping
    public List<ProductResponse> getAllProducts() {

        return productService.getAllProducts();
    }
    @GetMapping("/{id}")
    public ProductResponse getProductById(
            @PathVariable Long id) {

        return productService.getProductById(id);
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponse updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {

        return productService.updateProduct(id, request);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteProduct(
            @PathVariable Long id) {

        productService.deleteProduct(id);

        return "Product deleted successfully.";
    }
    @GetMapping("/search")
    public List<ProductResponse> searchProducts(
            @RequestParam String keyword) {

        return productService.searchProducts(keyword);
    }
    @GetMapping("/category/{categoryId}")
    public List<ProductResponse> getProductsByCategory(
            @PathVariable Long categoryId) {

        return productService.getProductsByCategory(categoryId);
    }
    @GetMapping("/price")
    public List<ProductResponse> getProductsByPrice(

            @RequestParam BigDecimal minPrice,

            @RequestParam BigDecimal maxPrice) {

        return productService.getProductsByPrice(
                minPrice,
                maxPrice);
    }
    @GetMapping("/page")
    public List<ProductResponse> getProductsPage(

            @RequestParam int page,

            @RequestParam int size) {

        return productService.getProductsPage(
                page,
                size);
    }
    @GetMapping("/sort")
    public List<ProductResponse> sortProducts(

            @RequestParam String sortBy,

            @RequestParam(defaultValue = "asc")
            String direction) {

        return productService.sortProducts(
                sortBy,
                direction);
    }
}
