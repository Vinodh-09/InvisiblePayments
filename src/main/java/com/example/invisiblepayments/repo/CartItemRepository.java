//package com.cognizant.smartpay.repository;
package com.example.invisiblepayments.repo;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.invisiblepayments.entity.Cart;
import com.example.invisiblepayments.entity.CartItem;
import com.example.invisiblepayments.entity.Product;


@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long>{
	
	Optional<CartItem> findByCartAndProduct(Cart cart, Product product);
}
