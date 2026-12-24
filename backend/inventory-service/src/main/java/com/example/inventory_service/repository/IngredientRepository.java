package com.example.inventory_service.repository;

import com.example.inventory_service.entity.Ingredient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository truy vấn dữ liệu nguyên liệu trong cơ sở dữ liệu.
 */
@Repository
public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
    
    /** Tìm danh sách nguyên liệu có tồn kho nhỏ hơn hoặc bằng mức cảnh báo. */
    @Query("SELECT i FROM Ingredient i WHERE i.stockQuantity <= i.minStockAlert")
    List<Ingredient> findLowStockIngredients();

    /** Tìm kiếm nguyên liệu theo từ khóa, tùy chọn lọc sắp hết hàng và phân trang. */
    @Query("""
            SELECT i FROM Ingredient i
            WHERE (:keyword IS NULL OR LOWER(i.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:lowStock = false OR i.stockQuantity <= i.minStockAlert)
            """)
    Page<Ingredient> search(
            @Param("keyword") String keyword,
            @Param("lowStock") boolean lowStock,
            Pageable pageable
    );
}
