package com.example.menu_service.repository;

import com.example.menu_service.entity.MenuItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repository truy vấn dữ liệu món ăn và đồ uống trong cơ sở dữ liệu.
 */
@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    /** Tìm danh sách món theo ID danh mục. */
    List<MenuItem> findByCategoryId(Long categoryId);

    /** Tìm kiếm món theo từ khóa, danh mục, trạng thái còn bán và phân trang. */
    @Query("""
            SELECT m FROM MenuItem m
            WHERE (:keyword IS NULL OR LOWER(m.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:categoryId IS NULL OR m.category.id = :categoryId)
              AND (:available IS NULL OR m.isAvailable = :available)
            """)
    Page<MenuItem> search(
            @Param("keyword") String keyword,
            @Param("categoryId") Long categoryId,
            @Param("available") Boolean available,
            Pageable pageable
    );
}
