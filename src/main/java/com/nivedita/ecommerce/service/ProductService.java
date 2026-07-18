package com.nivedita.ecommerce.service;

import java.util.Optional;

import org.springframework.stereotype.Service;


import com.nivedita.ecommerce.dto.request.ProductRequest;
import com.nivedita.ecommerce.dto.response.ProductResponse;
import com.nivedita.ecommerce.entity.Category;
import com.nivedita.ecommerce.entity.Product;
import com.nivedita.ecommerce.exception.CategoryNotFoundException;
import com.nivedita.ecommerce.exception.ProductAlreadyExistsException;
import com.nivedita.ecommerce.exception.ProductNotFoundException;
import com.nivedita.ecommerce.repository.CategoryRepository;
import com.nivedita.ecommerce.repository.ProductRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import java.math.BigDecimal;
import java.util.ArrayList;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@Service
public class ProductService {
	private static final Logger logger =
	        LoggerFactory.getLogger(ProductService.class);
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository,
                          CategoryRepository categoryRepository) {

        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }
    public ProductResponse createProduct(ProductRequest request) {

    	logger.info("Creating new product: {}", request.getName());

        Category category =
                categoryRepository.findById(request.getCategoryId())
                        .orElseThrow(() ->
                                new CategoryNotFoundException(
                                        "Category not found"));
        logger.info("Fetching category with id {}", request.getCategoryId());
        logger.info("Saving product into database");

        Product product = new Product();

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setImageUrl(request.getImageUrl());

        product.setCategory(category);

        Product savedProduct =
                productRepository.save(product);

        ProductResponse response = new ProductResponse();

        response.setId(savedProduct.getId());
        response.setName(savedProduct.getName());
        response.setDescription(savedProduct.getDescription());
        response.setPrice(savedProduct.getPrice());
        response.setStockQuantity(savedProduct.getStockQuantity());
        response.setImageUrl(savedProduct.getImageUrl());

        response.setCategoryId(savedProduct.getCategory().getId());
        response.setCategoryName(savedProduct.getCategory().getName());
        logger.info("Product {} created successfully with id {}",
                savedProduct.getName(),
                savedProduct.getId());

        return response;
    }
    public List<ProductResponse> getAllProducts() {

        List<Product> products =
                productRepository.findAll();

        List<ProductResponse> responses =
                new ArrayList<>();

        for (Product product : products) {

            ProductResponse response =
                    new ProductResponse();

            response.setId(product.getId());
            response.setName(product.getName());
            response.setDescription(product.getDescription());
            response.setPrice(product.getPrice());
            response.setStockQuantity(product.getStockQuantity());
            response.setImageUrl(product.getImageUrl());

            response.setCategoryId(
                    product.getCategory().getId());

            response.setCategoryName(
                    product.getCategory().getName());

            responses.add(response);
        }

        return responses;
    }
    public ProductResponse getProductById(Long id) {

        Product product = productRepository.findById(id)
        		.orElseThrow(() -> {

        		    logger.error("Product {} not found", id);

        		    return new ProductNotFoundException(
        		            "Product not found");
        		});

        ProductResponse response = new ProductResponse();

        response.setId(product.getId());
        response.setName(product.getName());
        response.setDescription(product.getDescription());
        response.setPrice(product.getPrice());
        response.setStockQuantity(product.getStockQuantity());
        response.setImageUrl(product.getImageUrl());

        response.setCategoryId(product.getCategory().getId());
        response.setCategoryName(product.getCategory().getName());

        return response;
      
    }
    public ProductResponse updateProduct(
            Long id,
            ProductRequest request) {
    	logger.info("Updating product {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException("Product not found"));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> {

                    logger.error("Category {} not found",
                            request.getCategoryId());

                    return new CategoryNotFoundException(
                            "Category not found");
                });

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setImageUrl(request.getImageUrl());
        product.setCategory(category);

        product = productRepository.save(product);

        ProductResponse response = new ProductResponse();

        response.setId(product.getId());
        response.setName(product.getName());
        response.setDescription(product.getDescription());
        response.setPrice(product.getPrice());
        response.setStockQuantity(product.getStockQuantity());
        response.setImageUrl(product.getImageUrl());
        response.setCategoryId(product.getCategory().getId());
        response.setCategoryName(product.getCategory().getName());
        logger.info("Product {} updated successfully", id);

        return response;
    }
    
    public void deleteProduct(Long id) {
    	logger.info("Deleting product {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException("Product not found"));

        productRepository.delete(product);
        logger.info("Product {} deleted successfully", id);
    }
    public List<ProductResponse> searchProducts(String keyword) {

        List<Product> products =
                productRepository.findByNameContainingIgnoreCase(keyword);

        List<ProductResponse> responses =
                new ArrayList<>();

        for (Product product : products) {

            ProductResponse response = new ProductResponse();

            response.setId(product.getId());
            response.setName(product.getName());
            response.setDescription(product.getDescription());
            response.setPrice(product.getPrice());
            response.setStockQuantity(product.getStockQuantity());
            response.setImageUrl(product.getImageUrl());

            response.setCategoryId(product.getCategory().getId());
            response.setCategoryName(product.getCategory().getName());
            

            responses.add(response);
        }

        return responses;
    }
    public List<ProductResponse> getProductsByCategory(Long categoryId) {

        List<Product> products =
                productRepository.findByCategoryId(categoryId);

        List<ProductResponse> responses = new ArrayList<>();

        for (Product product : products) {

            ProductResponse response = new ProductResponse();

            response.setId(product.getId());
            response.setName(product.getName());
            response.setDescription(product.getDescription());
            response.setPrice(product.getPrice());
            response.setStockQuantity(product.getStockQuantity());
            response.setImageUrl(product.getImageUrl());

            response.setCategoryId(product.getCategory().getId());
            response.setCategoryName(product.getCategory().getName());

            responses.add(response);
        }

        return responses;
    }
    public List<ProductResponse> getProductsByPrice(
            BigDecimal minPrice,
            BigDecimal maxPrice) {

        List<Product> products =
                productRepository.findByPriceBetween(minPrice, maxPrice);

        List<ProductResponse> responses =
                new ArrayList<>();

        for (Product product : products) {

            ProductResponse response =
                    new ProductResponse();

            response.setId(product.getId());
            response.setName(product.getName());
            response.setDescription(product.getDescription());
            response.setPrice(product.getPrice());
            response.setStockQuantity(product.getStockQuantity());
            response.setImageUrl(product.getImageUrl());

            response.setCategoryId(product.getCategory().getId());
            response.setCategoryName(product.getCategory().getName());

            responses.add(response);
        }

        return responses;
    }
    public List<ProductResponse> getProductsPage(
            int page,
            int size) {

        Pageable pageable = PageRequest.of(page, size);

        Page<Product> productPage =
                productRepository.findAll(pageable);

        List<ProductResponse> responses =
                new ArrayList<>();

        for (Product product : productPage.getContent()) {

            ProductResponse response = new ProductResponse();

            response.setId(product.getId());
            response.setName(product.getName());
            response.setDescription(product.getDescription());
            response.setPrice(product.getPrice());
            response.setStockQuantity(product.getStockQuantity());
            response.setImageUrl(product.getImageUrl());

            response.setCategoryId(product.getCategory().getId());
            response.setCategoryName(product.getCategory().getName());

            responses.add(response);
        }

        return responses;
    }
    public List<ProductResponse> sortProducts(
            String sortBy,
            String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        List<Product> products =
                productRepository.findAll(sort);

        List<ProductResponse> responses =
                new ArrayList<>();

        for (Product product : products) {

            ProductResponse response = new ProductResponse();

            response.setId(product.getId());
            response.setName(product.getName());
            response.setDescription(product.getDescription());
            response.setPrice(product.getPrice());
            response.setStockQuantity(product.getStockQuantity());
            response.setImageUrl(product.getImageUrl());

            response.setCategoryId(product.getCategory().getId());
            response.setCategoryName(product.getCategory().getName());

            responses.add(response);
        }

        return responses;
    }
}