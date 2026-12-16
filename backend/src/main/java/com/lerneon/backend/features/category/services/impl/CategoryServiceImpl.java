package com.lerneon.backend.features.category.services.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.lerneon.backend.features.category.models.entities.Category;
import com.lerneon.backend.features.category.repositories.CategoryRepository;
import com.lerneon.backend.features.category.services.CategoryService;
import com.lerneon.backend.models.exceptions.ResourceNotFoundException;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository categoryRepository;

    @Override
    public List<Category> findAllCategories() {
        return categoryRepository.findAll();
    }

    @Override
    public Category findCategoryById(Integer id) {
        return categoryRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Category was not found."));
    }

    @Override
    public Category createCategory(Category category) {
        return categoryRepository.save(category);
    }

    @Override
    public Category updateCategory(Integer id, Category category) {
        findCategoryById(id);
        category.setId(id);
        return categoryRepository.save(category);
    }

    @Override
    public Category deleteCategory(Integer id) {
        Category category = findCategoryById(id);
        categoryRepository.delete(category);
        return category;
    }
}
