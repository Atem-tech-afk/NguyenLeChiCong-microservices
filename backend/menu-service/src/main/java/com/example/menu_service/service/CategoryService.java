package com.example.menu_service.service;

import com.example.menu_service.dto.CategoryRequest;
import com.example.menu_service.dto.CategoryResponse;
import com.example.menu_service.entity.Category;
import com.example.menu_service.exception.ResourceNotFoundException;
import com.example.menu_service.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service quản lý Danh mục món ăn/đồ uống (menu-service).
 */
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    /** Chuyển đổi Entity Category sang DTO CategoryResponse. */
    public CategoryResponse toResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getName(), category.getDescription());
    }

    /** Lấy toàn bộ danh sách danh mục. */
    public List<CategoryResponse> getAll() {
        return categoryRepository.findAll().stream().map(this::toResponse).toList();
    }

    /** Lấy chi tiết danh mục theo ID; ném ResourceNotFoundException nếu không thấy. */
    public CategoryResponse getById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục với mã ID: " + id));
        return toResponse(category);
    }

    /** Tạo danh mục mới. */
    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        Category category = new Category(null, request.name(), request.description());
        Category saved = categoryRepository.save(category);
        return toResponse(saved);
    }

    /** Cập nhật tên và mô tả danh mục theo ID. */
    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category existing = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục với mã ID: " + id));
        existing.setName(request.name());
        existing.setDescription(request.description());
        Category saved = categoryRepository.save(existing);
        return toResponse(saved);
    }

    /** Xóa danh mục theo ID; ném ResourceNotFoundException nếu không tồn tại. */
    @Transactional
    public void delete(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy danh mục với mã ID: " + id);
        }
        categoryRepository.deleteById(id);
    }
}
