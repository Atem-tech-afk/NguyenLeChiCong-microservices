package com.example.menu_service.controller;

import com.example.menu_service.dto.CategoryRequest;
import com.example.menu_service.dto.CategoryResponse;
import com.example.menu_service.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller cung cấp REST API quản lý danh mục món ăn và đồ uống.
 */
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /** Lấy toàn bộ danh sách danh mục. */
    @GetMapping
    public List<CategoryResponse> getAll() {
        return categoryService.getAll();
    }

    /** Lấy thông tin chi tiết danh mục theo ID. */
    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(categoryService.getById(id));
    }

    /** Tạo mới một danh mục. */
    @PostMapping
    public ResponseEntity<CategoryResponse> create(@Valid @RequestBody CategoryRequest request) {
        CategoryResponse saved = categoryService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /** Cập nhật thông tin danh mục theo ID. */
    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> update(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(categoryService.update(id, request));
    }

    /** Xóa danh mục theo ID. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
