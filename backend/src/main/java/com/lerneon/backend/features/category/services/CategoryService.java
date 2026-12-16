package com.lerneon.backend.features.category.services;

import java.util.List;

import com.lerneon.backend.features.category.models.entities.Category;

public interface CategoryService {
    List<Category> findAllCategories();

    Category findCategoryById(Integer id);

    Category createCategory(Category category);

    Category updateCategory(Integer id, Category category);

    Category deleteCategory(Integer id);
}
