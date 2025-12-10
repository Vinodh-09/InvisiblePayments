package com.example.invisiblepayments.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.invisiblepayments.entity.Cart;

//import com.cognizant.smartpay.entity.Cart;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long>{

	Optional<Cart> findByUserUserIdAndIsActiveTrue(Long userId);

}
