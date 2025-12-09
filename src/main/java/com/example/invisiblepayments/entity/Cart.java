package com.example.invisiblepayments.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "cart")

public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cartId;
    
    private Long customerId;

    

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItem> items = new ArrayList<>();

    public double getTotalAmount() {
        return items.stream()
                .mapToDouble(i -> i.getProductPrice() * i.getSelectedQuantity())
                .sum();
    }

    public void addItem(CartItem item) {
        item.setCart(this);   // ✅ ensures FK is set
        this.items.add(item);
    }

    public Cart() {}

    public Cart(Long customerId) {
        this.customerId = customerId;
    }

    public Long getCartId() {
        return cartId;
    }

    public void setCartId(Long cartId) {
        this.cartId = cartId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public void setItems(List<CartItem> items) {
        this.items = items;
    }

    public Cart(Long cartId, Long customerId, List<CartItem> items) {
        this.cartId = cartId;
        this.customerId = customerId;
        this.items = items;
    }
}

