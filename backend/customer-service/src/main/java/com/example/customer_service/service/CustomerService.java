package com.example.customer_service.service;

import com.example.customer_service.entity.Customer;
import com.example.customer_service.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public List<Customer> getAll() {
        return customerRepository.findAll();
    }

    public Optional<Customer> getById(Long id) {
        return customerRepository.findById(id);
    }

    public Optional<Customer> getByPhone(String phone) {
        return customerRepository.findByPhoneNumber(phone);
    }

    @Transactional
    public Customer create(Customer customer) {
        customer.setId(null);
        return customerRepository.save(customer);
    }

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

    @Transactional
    public Optional<Customer> addPoints(Long id, int points) {
        return customerRepository.findById(id).map(customer -> {
            customer.addPoints(points);
            return customerRepository.save(customer);
        });
    }

    @Transactional
    public boolean delete(Long id) {
        if (customerRepository.existsById(id)) {
            customerRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
