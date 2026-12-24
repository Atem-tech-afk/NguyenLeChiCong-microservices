package com.example.menu_service.controller;

import com.example.menu_service.dto.MenuItemRequest;
import com.example.menu_service.dto.MenuItemResponse;
import com.example.menu_service.service.MenuItemService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller cung cấp REST API quản lý món ăn và đồ uống trong thực đơn.
 */
@RestController
@RequestMapping("/api/menu-items")
public class MenuItemController {

    private final MenuItemService menuItemService;

    public MenuItemController(MenuItemService menuItemService) {
        this.menuItemService = menuItemService;
    }

    /** Lấy toàn bộ danh sách món trong thực đơn. */
    @GetMapping
    public List<MenuItemResponse> getAll() {
        return menuItemService.getAll();
    }

    /** Tìm kiếm món theo từ khóa, danh mục, trạng thái còn bán và phân trang. */
    @GetMapping("/search")
    public Page<MenuItemResponse> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Boolean available,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir
    ) {
        Sort sort = "desc".equalsIgnoreCase(sortDir)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        return menuItemService.search(keyword, categoryId, available, PageRequest.of(page, size, sort));
    }

    /** Lấy thông tin chi tiết món theo ID. */
    @GetMapping("/{id}")
    public ResponseEntity<MenuItemResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(menuItemService.getById(id));
    }

    /** Lấy danh sách các món thuộc một danh mục cụ thể. */
    @GetMapping("/category/{categoryId}")
    public List<MenuItemResponse> getByCategory(@PathVariable Long categoryId) {
        return menuItemService.getByCategoryId(categoryId);
    }

    /** Tạo mới một món trong thực đơn. */
    @PostMapping
    public ResponseEntity<MenuItemResponse> create(@Valid @RequestBody MenuItemRequest request) {
        MenuItemResponse saved = menuItemService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /** Cập nhật thông tin món theo ID. */
    @PutMapping("/{id}")
    public ResponseEntity<MenuItemResponse> update(@PathVariable Long id, @Valid @RequestBody MenuItemRequest request) {
        return ResponseEntity.ok(menuItemService.update(id, request));
    }

    /** Xóa món khỏi thực đơn theo ID. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        menuItemService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
