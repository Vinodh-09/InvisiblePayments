package com.example.invisiblepayments.repo;

import com.example.invisiblepayments.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByCustomerName(String customerName);
    Optional<Customer> findByBiometricId(String biometricId);
}


