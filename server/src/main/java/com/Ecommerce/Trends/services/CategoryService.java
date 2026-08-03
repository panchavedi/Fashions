package com.Ecommerce.Trends.services;

import com.Ecommerce.Trends.dto.CategoryDto;
import com.Ecommerce.Trends.dto.CategoryTypeDto;
import com.Ecommerce.Trends.entities.Category;
import com.Ecommerce.Trends.entities.CategoryType;
import com.Ecommerce.Trends.exceptions.ResourceNotFoundEx;
import com.Ecommerce.Trends.repositories.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for handling product category logic.
 */
@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    /**
     * Fetches a category by its ID.
     */
    public Category getCategory(UUID categoryId) {
        return categoryRepository.findById(categoryId).orElse(null);
    }

    /**
     * Retrieves all categories.
     */
    public List<Category> getAllCategory() {
        return categoryRepository.findAll();
    }

    /**
     * Creates a new category from a DTO.
     */
    public Category createCategory(CategoryDto categoryDto) {
        Category newCategory = mapDtoToEntity(categoryDto);
        return categoryRepository.save(newCategory);
    }

    /**
     * Updates an existing category.
     */
    public Category updateCategory(CategoryDto dto, UUID categoryId) {
        Category existingCategory = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundEx("Category not found with Id " + categoryId));

        if (dto.getName() != null) {
            existingCategory.setName(dto.getName());
        }
        if (dto.getCode() != null) {
            existingCategory.setCode(dto.getCode());
        }
        if (dto.getDescription() != null) {
            existingCategory.setDescription(dto.getDescription());
        }

        List<CategoryType> currentTypes = existingCategory.getCategoryTypes();
        List<CategoryType> updatedTypes = new ArrayList<>();

        if (dto.getCategoryTypes() != null) {
            for (CategoryTypeDto typeDto : dto.getCategoryTypes()) {
                if (typeDto.getId() != null) {
                    // Update existing type
                    CategoryType matchedType = currentTypes.stream()
                            .filter(t -> t.getId().equals(typeDto.getId()))
                            .findFirst()
                            .orElseThrow(() -> new ResourceNotFoundEx("Category type missing"));

                    matchedType.setCode(typeDto.getCode());
                    matchedType.setName(typeDto.getName());
                    matchedType.setDescription(typeDto.getDescription());
                    updatedTypes.add(matchedType);
                } else {
                    // Add new type
                    CategoryType newType = new CategoryType();
                    newType.setCode(typeDto.getCode());
                    newType.setName(typeDto.getName());
                    newType.setDescription(typeDto.getDescription());
                    newType.setCategory(existingCategory);
                    updatedTypes.add(newType);
                }
            }
        }
        existingCategory.setCategoryTypes(updatedTypes);

        return categoryRepository.save(existingCategory);
    }

    /**
     * Deletes a category by ID.
     */
    public void deleteCategory(UUID categoryId) {
        categoryRepository.deleteById(categoryId);
    }

    // --- Private mappers ---

    private Category mapDtoToEntity(CategoryDto dto) {
        Category categoryEntity = Category.builder()
                .code(dto.getCode())
                .name(dto.getName())
                .description(dto.getDescription())
                .build();

        if (dto.getCategoryTypes() != null) {
            List<CategoryType> mappedTypes = convertTypesList(dto.getCategoryTypes(), categoryEntity);
            categoryEntity.setCategoryTypes(mappedTypes);
        }

        return categoryEntity;
    }

    private List<CategoryType> convertTypesList(List<CategoryTypeDto> typeDtos, Category parentCategory) {
        return typeDtos.stream().map(typeDto -> {
            CategoryType typeEntity = new CategoryType();
            typeEntity.setCode(typeDto.getCode());
            typeEntity.setName(typeDto.getName());
            typeEntity.setDescription(typeDto.getDescription());
            typeEntity.setCategory(parentCategory);
            return typeEntity;
        }).collect(Collectors.toList());
    }
}
