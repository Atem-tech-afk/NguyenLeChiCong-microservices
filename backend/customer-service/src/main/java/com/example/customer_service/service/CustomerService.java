package com.example.customer_service.service;

import com.example.customer_service.entity.Customer;
import com.example.customer_service.repository.CustomerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service xử lý nghiệp vụ Khách hàng & Tích điểm thành viên (customer-service).
 */
@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    /** Lấy toàn bộ danh sách khách hàng. */
    public List<Customer> getAll() {
        return customerRepository.findAll();
    }

    /** Tìm kiếm khách hàng theo từ khóa, lọc theo hạng thành viên và phân trang. */
    public Page<Customer> search(String keyword, String tier, Pageable pageable) {
        String normalizedKeyword = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
        String normalizedTier = (tier != null && !tier.isBlank()) ? tier.trim() : null;
        return customerRepository.search(normalizedKeyword, normalizedTier, pageable);
    }

    /** Tìm khách hàng theo ID. */
    public Optional<Customer> getById(Long id) {
        return customerRepository.findById(id);
    }

    /** Tra cứu khách hàng theo số điện thoại. */
    public Optional<Customer> getByPhone(String phone) {
        return customerRepository.findByPhoneNumber(phone);
    }

    /** Tạo khách hàng mới (reset ID để đảm bảo insert). */
    @Transactional
    public Customer create(Customer customer) {
        customer.setId(null);
        return customerRepository.save(customer);
    }

    /** Cập nhật thông tin cơ bản của khách hàng theo ID. */
    @Transactional
    public Optional<Customer> update(Long id, Customer updateData) {
        return customerRepository.findById(id).map(existing -> {
            if (updateData.getFullName() != null) {
                existing.setFullName(updateData.getFullName());
            }
            if (updateData.getPhoneNumber() != null) {
                existing.setPhoneNumber(updateData.getPhoneNumber());
            }
            if (updateData.getEmail() != null) {
                existing.setEmail(updateData.getEmail());
            }
            if (updateData.getAddress() != null) {
                existing.setAddress(updateData.getAddress());
            }
            return customerRepository.save(existing);
        });
    }

    /** Cộng điểm tích lũy và tự động cập nhật hạng thành viên. */
    @Transactional
    public Optional<Customer> addPoints(Long id, int points) {
        return customerRepository.findById(id).map(customer -> {
            customer.addPoints(points);
            return customerRepository.save(customer);
        });
    }

    /** Xóa khách hàng theo ID; trả về false nếu không tồn tại. */
    @Transactional
    public boolean delete(Long id) {
        if (customerRepository.existsById(id)) {
            customerRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
