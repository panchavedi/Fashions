package com.Ecommerce.Trends.controllers;

import com.Ecommerce.Trends.dto.CategoryDto;
import com.Ecommerce.Trends.entities.Category;
import com.Ecommerce.Trends.services.CategoryService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for CRUD operations on product categories.
 */
@RestController
@CrossOrigin
@RequestMapping("/api/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * Retrieves a specific category by its unique ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Category> getCategoryById(@PathVariable(value = "id", required = true) UUID categoryId) {
        Category foundCategory = categoryService.getCategory(categoryId);
        return ResponseEntity.ok(foundCategory);
    }

    /**
     * Lists all available product categories.
     */
    @GetMapping
    public ResponseEntity<List<Category>> getAllCategories(HttpServletResponse response) {
        List<Category> allCategories = categoryService.getAllCategory();
        response.setHeader("Content-Range", String.valueOf(allCategories.size()));
        return ResponseEntity.ok(allCategories);
    }

    /**
     * Creates a new product category.
     */
    @PostMapping
    public ResponseEntity<Category> createCategory(@RequestBody CategoryDto categoryDto) {
        Category createdCategory = categoryService.createCategory(categoryDto);
        return new ResponseEntity<>(createdCategory, HttpStatus.CREATED);
    }

    /**
     * Updates an existing category's details.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Category> updateCategory(@RequestBody CategoryDto categoryDto,
                                                    @PathVariable(value = "id", required = true) UUID categoryId) {
        Category modifiedCategory = categoryService.updateCategory(categoryDto, categoryId);
        return ResponseEntity.ok(modifiedCategory);
    }

    /**
     * Deletes a category by its unique ID.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable(value = "id", required = true) UUID categoryId) {
        categoryService.deleteCategory(categoryId);
        return ResponseEntity.ok().build();
    }
}
