package com.example.invisiblepayments.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.invisiblepayments.entity.Cart;
import com.example.invisiblepayments.entity.CartItem;
import com.example.invisiblepayments.entity.Product;
import com.example.invisiblepayments.entity.RfidProducts;
import com.example.invisiblepayments.entity.User;
import com.example.invisiblepayments.repo.CartItemRepository;
import com.example.invisiblepayments.repo.CartRepository;
import com.example.invisiblepayments.repo.ProductRepository;
import com.example.invisiblepayments.repo.RfidProductsRepository;
import com.example.invisiblepayments.repo.UserRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final RfidProductsRepository rfidRepo;

    public List<CartItem> getCartItems(Long userId) {
        Cart cart = cartRepository.findByUserUserIdAndIsActiveTrue(userId)
                .orElseThrow(() -> new IllegalArgumentException("Active cart not found for user " + userId));
     
        return cart.getItems();
    }

    public Map<String, Object> getCartTotal(Long userId) {
        Cart cart = cartRepository.findByUserUserIdAndIsActiveTrue(userId)
                .orElseThrow(() -> new IllegalArgumentException("Active cart not found for user " + userId));

        BigDecimal subtotal = cart.getItems().stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int itemCount = cart.getItems().size();
        BigDecimal tax = subtotal.multiply(new BigDecimal("0.05"));
        BigDecimal total = subtotal.add(tax);

        Map<String, Object> result = new HashMap<>();
        result.put("subtotal", subtotal);
        result.put("discount", BigDecimal.ZERO);
        result.put("tax", tax);
        result.put("total", total);
        result.put("itemCount", itemCount);

        return result;
    }

    public void clearCart(Long userId) {
        Cart cart = cartRepository.findByUserUserIdAndIsActiveTrue(userId)
                .orElseThrow(() -> new IllegalArgumentException("Active cart not found for user " + userId));
        cart.getItems().clear();
        cart.setActive(false);
        cartRepository.save(cart);
    }

    public void updateCartItemQuantity(Long cartItemId, int quantity) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new IllegalArgumentException("Cart item not found: " + cartItemId));

        if (quantity < 1) throw new IllegalArgumentException("Quantity must be at least 1");

        item.setQuantity(quantity);
        item.setSubtotal(item.getProduct().getSellingPrice().multiply(BigDecimal.valueOf(quantity)));
        item.setUpdatedAt(LocalDateTime.now());
        cartItemRepository.save(item);
    }

    public void removeCartItem(Long cartItemId) {
        if (!cartItemRepository.existsById(cartItemId)) {
            throw new IllegalArgumentException("Cart item not found: " + cartItemId);
        }
        cartItemRepository.deleteById(cartItemId);
    }




	public void addProductToCart(Long userId, String rfIdTag, int quantity) {
	    if (quantity <= 0) {
	        throw new IllegalArgumentException("Quantity must be greater than 0.");
	    }
	
	    // Look up RFID record by tag


		RfidProducts scannedProduct = rfidRepo.findByRfidTag(rfIdTag);
		
		if (scannedProduct == null) {
		    throw new IllegalArgumentException("RFID record not found: " + rfIdTag);
		}
	
	    if (Boolean.FALSE.equals(scannedProduct.getIsActive())) {
	        throw new IllegalStateException("RFID tag is inactive: " + rfIdTag);
	    }
	
	    Long productId = scannedProduct.getProductId();
	
	    // Lookup user
	    User user = userRepository.findById(userId)
	            .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
	
	    // Get or create active cart for user
	    Cart cart = cartRepository.findByUserUserIdAndIsActiveTrue(userId)
	            .orElseGet(() -> {
	                Cart newCart = new Cart();
	                newCart.setUser(user);
	                newCart.setActive(true);
	                return cartRepository.save(newCart);
	            });
	
	    // Lookup product
	    Product product = productRepository.findById(productId)
	            .orElseThrow(() -> new IllegalArgumentException(
	                    "Product not found for RFID " + rfIdTag + " (productId: " + productId + ")"));
	    
	    if(product.getStockQuantity()<quantity) {
	    	  throw new IllegalArgumentException(product.getName() + "  Out Of Stock");
	    	   
	    }
	    else {
	    	
	    
	    	Product tempPro = product;
	    	tempPro.setStockQuantity(product.getStockQuantity()-quantity);
	    	productRepository.save(tempPro);
		    // Get or create cart item
		    CartItem item = cartItemRepository.findByCartAndProduct(cart, product)
		            .orElseGet(() -> {
		                CartItem newItem = new CartItem();
		                newItem.setCart(cart);
		                newItem.setProduct(product);
		                newItem.setQuantity(0);
		                newItem.setUnitPrice(product.getSellingPrice());
		                return newItem;
		            });
		
		    // Update quantity and subtotal
		    int newQty = item.getQuantity() + quantity;
		    item.setQuantity(newQty);
		
		    BigDecimal unitPrice = product.getSellingPrice();
		    item.setSubtotal(unitPrice.multiply(BigDecimal.valueOf(newQty)));
		
		    // Timestamps
		    LocalDateTime now = LocalDateTime.now();
		    if (item.getAddedAt() == null) {
		        item.setAddedAt(now);
		    }
		    item.setUpdatedAt(now);
		
		    cartItemRepository.save(item);
	    }
	
	}
}
