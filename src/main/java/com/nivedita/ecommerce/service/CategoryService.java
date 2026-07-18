package com.nivedita.ecommerce.service;

import java.util.Optional;

import org.springframework.stereotype.Service;
import com.nivedita.ecommerce.exception.CategoryNotFoundException;
import com.nivedita.ecommerce.dto.request.CategoryRequest;
import com.nivedita.ecommerce.dto.response.CategoryResponse;
import com.nivedita.ecommerce.entity.Category;
import com.nivedita.ecommerce.exception.CategoryAlreadyExistsException;
import com.nivedita.ecommerce.repository.CategoryRepository;
import java.util.List;
import java.util.stream.Collectors;
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public CategoryResponse createCategory(CategoryRequest request) {

        Optional<Category> existingCategory =
                categoryRepository.findByName(request.getName());

        if (existingCategory.isPresent()) {
            throw new CategoryAlreadyExistsException(
                    "Category already exists");
        }

        Category category = new Category();

        category.setName(request.getName());
        category.setDescription(request.getDescription());

        Category savedCategory =
                categoryRepository.save(category);

        CategoryResponse response =
                new CategoryResponse();

        response.setId(savedCategory.getId());
        response.setName(savedCategory.getName());
        response.setDescription(savedCategory.getDescription());

        return response;
    }
    public List<CategoryResponse> getAllCategories() {

        List<Category> categories = categoryRepository.findAll();

        return categories.stream()
                .map(category -> {

                    CategoryResponse response = new CategoryResponse();

                    response.setId(category.getId());
                    response.setName(category.getName());
                    response.setDescription(category.getDescription());

                    return response;

                })
                .collect(Collectors.toList());
    }
    public CategoryResponse getCategoryById(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new CategoryNotFoundException("Category not found"));

        CategoryResponse response = new CategoryResponse();

        response.setId(category.getId());
        response.setName(category.getName());
        response.setDescription(category.getDescription());

        return response;
    }
    
    public CategoryResponse updateCategory(
            Long id,
            CategoryRequest request) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new CategoryNotFoundException("Category not found"));

        category.setName(request.getName());
        category.setDescription(request.getDescription());

        Category updatedCategory = categoryRepository.save(category);

        CategoryResponse response = new CategoryResponse();

        response.setId(updatedCategory.getId());
        response.setName(updatedCategory.getName());
        response.setDescription(updatedCategory.getDescription());

        return response;
    }
    
    public void deleteCategory(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new CategoryNotFoundException("Category not found"));

        categoryRepository.delete(category);

    }
}