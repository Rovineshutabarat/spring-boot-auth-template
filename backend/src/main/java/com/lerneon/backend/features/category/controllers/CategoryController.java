package com.lerneon.backend.features.category.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lerneon.backend.features.category.models.entities.Category;
import com.lerneon.backend.features.category.services.impl.CategoryServiceImpl;
import com.lerneon.backend.handlers.ResponseHandler;
import com.lerneon.backend.models.SuccessResponse;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/category")
@AllArgsConstructor
@Slf4j
public class CategoryController {
    private CategoryServiceImpl categoryService;

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<SuccessResponse<List<Category>>> findAllCategories() {
        return ResponseHandler.buildSuccessResponse(
                HttpStatus.OK,
                "Categories retrieved successfully.",
                categoryService.findAllCategories());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SuccessResponse<Category>> findCategoryById(@PathVariable Integer id) {
        return ResponseHandler.buildSuccessResponse(
                HttpStatus.OK,
                "Category retrieved successfully.",
                categoryService.findCategoryById(id));
    }

    @PostMapping
    public ResponseEntity<SuccessResponse<Category>> createCategory(@RequestBody @Valid Category category) {
        return ResponseHandler.buildSuccessResponse(
                HttpStatus.CREATED,
                "Category created successfully.",
                categoryService.createCategory(category));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SuccessResponse<Category>> updateCategory(@PathVariable Integer id,
            @RequestBody @Valid Category category) {
        return ResponseHandler.buildSuccessResponse(
                HttpStatus.OK,
                "Category updated successfully.",
                categoryService.updateCategory(id, category));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<SuccessResponse<Category>> deleteCategory(@PathVariable Integer id) {
        return ResponseHandler.buildSuccessResponse(
                HttpStatus.OK,
                "Category deleted successfully.",
                categoryService.deleteCategory(id));
    }
}
