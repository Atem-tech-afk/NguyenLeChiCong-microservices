package com.example.menu_service.repository;

import com.example.menu_service.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository truy vấn dữ liệu danh mục món ăn/đồ uống.
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
}
