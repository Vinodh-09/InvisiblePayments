package com.example.invisiblepayments.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.invisiblepayments.entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

//    Optional<Product> findByRfidCode(String rfidCode);
}

