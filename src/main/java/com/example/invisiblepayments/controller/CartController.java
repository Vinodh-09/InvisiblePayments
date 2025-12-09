package com.example.invisiblepayments.controller;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.web.bind.annotation.*;

import com.example.invisiblepayments.Dto.AddToCartRequest;
import com.example.invisiblepayments.Dto.InvoiceResponse;
import com.example.invisiblepayments.service.CartService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private static final Log log = LogFactory.getLog(CartController.class);

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/add")
    public InvoiceResponse addProductToCart(@Valid @RequestBody AddToCartRequest request) {
        log.info("POST /api/cart/add called");
        return cartService.addProductToCart(request);
    }

    @GetMapping("/invoice")
    public InvoiceResponse getInvoice(@RequestParam Long customerId) {
        log.info("GET /api/cart/invoice called for customer " + customerId);
        return cartService.getInvoice(customerId);
    }
}

