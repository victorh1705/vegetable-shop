package com.construo.vegetableshop.api.controller;

import com.construo.vegetableshop.api.dto.request.CreateCategoryRequest;
import com.construo.vegetableshop.api.dto.request.UpdateCategoryRequest;
import com.construo.vegetableshop.api.dto.response.CategoryResponse;
import com.construo.vegetableshop.api.mapper.CategoryApiMapper;
import com.construo.vegetableshop.application.service.CategoryService;
import com.construo.vegetableshop.domain.exception.EntityNotFoundException;
import com.construo.vegetableshop.domain.model.Category;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryService categoryService;
    private final CategoryApiMapper categoryApiMapper;

    public CategoryController(
            final CategoryService categoryService,
            final CategoryApiMapper categoryApiMapper) {
        this.categoryService = categoryService;
        this.categoryApiMapper = categoryApiMapper;
    }

    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(@RequestBody final CreateCategoryRequest request) {
        final Category category = categoryService.createCategory(request.name(), request.description());
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryApiMapper.toResponse(category));
    }

    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getAllCategories() {
        final List<CategoryResponse> categories = categoryService.findAll().stream()
                .map(categoryApiMapper::toResponse)
                .toList();
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> getCategoryById(@PathVariable final Long id) {
        final Category category = categoryService.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category", id));
        return ResponseEntity.ok(categoryApiMapper.toResponse(category));
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<CategoryResponse> getCategoryByName(@PathVariable final String name) {
        final Category category = categoryService.findByName(name)
                .orElseThrow(() -> new EntityNotFoundException("Category", name));
        return ResponseEntity.ok(categoryApiMapper.toResponse(category));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable final Long id,
            @RequestBody final UpdateCategoryRequest request) {
        categoryService.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category", id));
        Category category = null;
        if (request.name() != null) {
            category = categoryService.updateName(id, request.name());
        }
        if (request.description() != null) {
            category = categoryService.updateDescription(id, request.description());
        }
        if (category == null) {
            category = categoryService.findById(id)
                    .orElseThrow(() -> new EntityNotFoundException("Category", id));
        }
        return ResponseEntity.ok(categoryApiMapper.toResponse(category));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable final Long id) {
        categoryService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
