package com.example.customer_service.repository;

import com.example.customer_service.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository truy vấn dữ liệu khách hàng từ cơ sở dữ liệu.
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    /** Tìm khách hàng theo số điện thoại. */
    Optional<Customer> findByPhoneNumber(String phoneNumber);
    /** Kiểm tra sự tồn tại của khách hàng theo số điện thoại. */
    boolean existsByPhoneNumber(String phoneNumber);

    /** Tìm kiếm khách hàng theo từ khóa (tên, số điện thoại, email) và hạng thành viên có phân trang. */
    @Query("""
            SELECT c FROM Customer c
            WHERE (:keyword IS NULL OR LOWER(c.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR c.phoneNumber LIKE CONCAT('%', :keyword, '%')
                   OR LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:tier IS NULL OR UPPER(c.membershipTier) = UPPER(:tier))
            """)
    Page<Customer> search(
            @Param("keyword") String keyword,
            @Param("tier") String tier,
            Pageable pageable
    );
}
