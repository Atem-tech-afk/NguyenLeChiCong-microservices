package com.example.customer_service.controller;

import com.example.customer_service.dto.CustomerRequest;
import com.example.customer_service.entity.Customer;
import com.example.customer_service.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller cung cấp các API REST quản lý khách hàng và điểm tích lũy.
 */
@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    /** Khởi tạo controller với {@link CustomerService}. */
    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    /** Lấy danh sách toàn bộ khách hàng. */
    @GetMapping
    public List<Customer> getAll() {
        return customerService.getAll();
    }

    /** Tìm kiếm khách hàng theo từ khóa, hạng thành viên và phân trang. */
    @GetMapping("/search")
    public Page<Customer> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String tier,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir
    ) {
        Sort sort = "desc".equalsIgnoreCase(sortDir)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        return customerService.search(keyword, tier, PageRequest.of(page, size, sort));
    }

    /** Lấy thông tin khách hàng theo ID. */
    @GetMapping("/{id}")
    public ResponseEntity<Customer> getById(@PathVariable Long id) {
        return customerService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** Tra cứu thông tin khách hàng theo số điện thoại. */
    @GetMapping("/phone/{phone}")
    public ResponseEntity<Customer> getByPhone(@PathVariable String phone) {
        return customerService.getByPhone(phone)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** Tạo mới một khách hàng. */
    @PostMapping
    public ResponseEntity<Customer> create(@Valid @RequestBody CustomerRequest request) {
        Customer customer = new Customer(
                null,
                request.fullName(),
                request.phoneNumber(),
                request.email(),
                request.address(),
                request.loyaltyPoints(),
                request.membershipTier()
        );
        Customer created = customerService.create(customer);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /** Cập nhật thông tin khách hàng theo ID. */
    @PutMapping("/{id}")
    public ResponseEntity<Customer> update(@PathVariable Long id, @Valid @RequestBody CustomerRequest request) {
        Customer customer = new Customer(
                id,
                request.fullName(),
                request.phoneNumber(),
                request.email(),
                request.address(),
                request.loyaltyPoints(),
                request.membershipTier()
        );
        return customerService.update(id, customer)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** Cộng thêm điểm tích lũy cho khách hàng theo ID. */
    @PostMapping("/{id}/points")
    public ResponseEntity<Customer> addPoints(@PathVariable Long id, @RequestBody Map<String, Integer> payload) {
        Integer points = payload.get("points");
        if (points == null) {
            return ResponseEntity.badRequest().build();
        }
        return customerService.addPoints(id, points)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** Xóa khách hàng theo ID. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (customerService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
