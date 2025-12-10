package com.example.invisiblepayments.controller;

//import com.cognizant.smartpay.entity.CartItem;
//import com.cognizant.smartpay.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import com.example.invisiblepayments.entity.CartItem;
import com.example.invisiblepayments.service.CartService;

import java.util.List;
import java.util.Map;

/**
 * REST Controller for cart operations
 */
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

   
    @GetMapping("/{userId}")
    public ResponseEntity<?> getCart(@PathVariable Long userId) {
        try {
            List<CartItem> cartItems = cartService.getCartItems(userId);
            return ResponseEntity.ok(cartItems);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Get cart total for a user
     * GET /api/cart/{userId}/total
     */
    @GetMapping("/{userId}/total")
    public ResponseEntity<?> getCartTotal(@PathVariable Long userId) {
        try {
            Map<String, Object> total = cartService.getCartTotal(userId);
            return ResponseEntity.ok(total);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Add product to cart
     * POST /api/cart/{userId}/item
     */
    @PostMapping("/{userId}/item")
    public ResponseEntity<?> addProductToCart(
            @PathVariable Long userId,
            @RequestBody Map<String, Object> request) {

        try {
            String rfId = String.valueOf(request.get("rfId").toString());
            int quantity = Integer.parseInt(request.get("quantity").toString());

            cartService.addProductToCart(userId, rfId, quantity);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Product added to cart successfully"
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Update cart item quantity
     * PUT /api/cart/{userId}/item/{cartItemId}
     */
    @PutMapping("/{userId}/item/{cartItemId}")
    public ResponseEntity<?> updateCartItem(
            @PathVariable Long userId,
            @PathVariable Long cartItemId,
            @RequestBody Map<String, Integer> request) {
        try {
            int quantity = request.get("quantity");
            cartService.updateCartItemQuantity(cartItemId, quantity);
            return ResponseEntity.ok(Map.of("success", true, "message", "Cart item updated"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Remove item from cart
     * DELETE /api/cart/{userId}/item/{cartItemId}
     */
    @DeleteMapping("/{userId}/item/{cartItemId}")
    public ResponseEntity<?> removeCartItem(
            @PathVariable Long userId,
            @PathVariable Long cartItemId) {
        try {
            cartService.removeCartItem(cartItemId);
            return ResponseEntity.ok(Map.of("success", true, "message", "Item removed from cart"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Clear cart for a user (after payment)
     * DELETE /api/cart/{userId}
     */
    @DeleteMapping("/{userId}")
    public ResponseEntity<?> clearCart(@PathVariable Long userId) {
        try {
            cartService.clearCart(userId);
            return ResponseEntity.ok(Map.of("message", "Cart cleared successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
