package com.Ecommerce.Trends.controllers;

import com.Ecommerce.Trends.dto.ProductDto;
import com.Ecommerce.Trends.entities.Product;
import com.Ecommerce.Trends.services.ProductService;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Controller managing product listings, creations, and updates.
 */
@RestController
@CrossOrigin
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * Retrieves all products or filters by slug, category, or type.
     */
    @GetMapping
    public ResponseEntity<List<ProductDto>> getAllProducts(
            @RequestParam(required = false, name = "categoryId", value = "categoryId") UUID categoryId,
            @RequestParam(required = false, name = "typeId", value = "typeId") UUID typeId,
            @RequestParam(required = false) String slug,
            HttpServletResponse response) {

        List<ProductDto> results = new ArrayList<>();

        if (StringUtils.isNotBlank(slug)) {
            ProductDto matchedProduct = productService.getProductBySlug(slug);
            results.add(matchedProduct);
        } else {
            results = productService.getAllProducts(categoryId, typeId);
        }

        response.setHeader("Content-Range", String.valueOf(results.size()));
        return ResponseEntity.ok(results);
    }

    /**
     * Gets a single product by its UUID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProductById(@PathVariable UUID id) {
        ProductDto foundProduct = productService.getProductById(id);
        return ResponseEntity.ok(foundProduct);
    }

    /**
     * Creates a new product in the catalog.
     */
    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody ProductDto productDto) {
        Product savedProduct = productService.addProduct(productDto);
        return new ResponseEntity<>(savedProduct, HttpStatus.CREATED);
    }

    /**
     * Updates an existing product's information.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@RequestBody ProductDto productDto, @PathVariable UUID id) {
        Product modifiedProduct = productService.updateProduct(productDto, id);
        return ResponseEntity.ok(modifiedProduct);
    }
}
