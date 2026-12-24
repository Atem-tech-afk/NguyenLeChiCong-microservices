package com.example.menu_service.service;

import com.example.menu_service.dto.MenuItemRequest;
import com.example.menu_service.dto.MenuItemResponse;
import com.example.menu_service.entity.Category;
import com.example.menu_service.entity.MenuItem;
import com.example.menu_service.exception.ResourceNotFoundException;
import com.example.menu_service.repository.CategoryRepository;
import com.example.menu_service.repository.MenuItemRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service quản lý Món ăn/Đồ uống trong thực đơn (menu-service).
 */
@Service
public class MenuItemService {

    private final MenuItemRepository menuItemRepository;
    private final CategoryRepository categoryRepository;

    public MenuItemService(MenuItemRepository menuItemRepository, CategoryRepository categoryRepository) {
        this.menuItemRepository = menuItemRepository;
        this.categoryRepository = categoryRepository;
    }

    /** Chuyển đổi Entity MenuItem sang DTO MenuItemResponse kèm thông tin danh mục. */
    public MenuItemResponse toResponse(MenuItem item) {
        Long categoryId = item.getCategory() != null ? item.getCategory().getId() : null;
        String categoryName = item.getCategory() != null ? item.getCategory().getName() : null;
        return new MenuItemResponse(
                item.getId(),
                item.getName(),
                item.getPrice(),
                item.getDescription(),
                item.getImageUrl(),
                item.getIsAvailable(),
                categoryId,
                categoryName
        );
    }

    /** Lấy toàn bộ danh sách món ăn. */
    public List<MenuItemResponse> getAll() {
        return menuItemRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /** Lấy chi tiết món ăn theo ID; ném ResourceNotFoundException nếu không tìm thấy. */
    public MenuItemResponse getById(Long id) {
        MenuItem item = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy món với mã ID: " + id));
        return toResponse(item);
    }

    /** Lọc danh sách món ăn theo ID danh mục. */
    public List<MenuItemResponse> getByCategoryId(Long categoryId) {
        return menuItemRepository.findByCategoryId(categoryId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /** Tìm kiếm món ăn theo từ khóa, lọc theo danh mục/trạng thái mở bán và phân trang. */
    public Page<MenuItemResponse> search(String keyword, Long categoryId, Boolean available, Pageable pageable) {
        String normalizedKeyword = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
        return menuItemRepository.search(normalizedKeyword, categoryId, available, pageable)
                .map(this::toResponse);
    }

    /** Tạo món ăn mới và gán danh mục tương ứng. */
    @Transactional
    public MenuItemResponse create(MenuItemRequest request) {
        Category category = null;
        if (request.categoryId() != null) {
            category = categoryRepository.findById(request.categoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục với mã: " + request.categoryId()));
        }

        MenuItem item = new MenuItem(
                null,
                request.name(),
                request.price(),
                request.description(),
                request.imageUrl(),
                request.isAvailable() != null ? request.isAvailable() : true,
                category
        );
        MenuItem saved = menuItemRepository.save(item);
        return toResponse(saved);
    }

    /** Cập nhật thông tin món ăn theo ID. */
    @Transactional
    public MenuItemResponse update(Long id, MenuItemRequest request) {
        MenuItem existing = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy món với mã ID: " + id));

        existing.setName(request.name());
        existing.setPrice(request.price());
        existing.setDescription(request.description());
        existing.setImageUrl(request.imageUrl());
        if (request.isAvailable() != null) {
            existing.setIsAvailable(request.isAvailable());
        }

        if (request.categoryId() != null) {
            Category category = categoryRepository.findById(request.categoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục với mã: " + request.categoryId()));
            existing.setCategory(category);
        }

        MenuItem saved = menuItemRepository.save(existing);
        return toResponse(saved);
    }

    /** Xóa món ăn theo ID. */
    @Transactional
    public void delete(Long id) {
        if (!menuItemRepository.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy món với mã ID: " + id);
        }
        menuItemRepository.deleteById(id);
    }
}
