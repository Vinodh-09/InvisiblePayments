package com.example.invisiblepayments.service;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.invisiblepayments.Dto.AddToCartRequest;
import com.example.invisiblepayments.Dto.InvoiceResponse;
import com.example.invisiblepayments.entity.Cart;
import com.example.invisiblepayments.entity.CartItem;
import com.example.invisiblepayments.entity.Product;
import com.example.invisiblepayments.exception.NotFoundException;
import com.example.invisiblepayments.repo.CartRepository;

@Service
public class CartService {

    private static final Log log = LogFactory.getLog(CartService.class);

    private final CartRepository cartRepository;
    private final ProductService productService;

    public CartService(CartRepository cartRepository, ProductService productService) {
        this.cartRepository = cartRepository;
        this.productService = productService;
    }

    @Transactional
    public InvoiceResponse addProductToCart(AddToCartRequest request) {

        log.info("Adding product to cart. CustomerId=" + request.getCustomerId() +
                ", RFID=" + request.getRfidCode() +
                ", qty=" + request.getQuantity());

        Product product = productService.findByRfidOrThrow(request.getRfidCode());

        productService.decreaseStock(product, request.getQuantity());

        Cart cart = cartRepository.findByCustomerId(request.getCustomerId())
                .orElse(new Cart(request.getCustomerId()));

        CartItem item = new CartItem();
        item.setCustomerId(request.getCustomerId());
        item.setProductName(product.getProductName());
        item.setProductDescription("Description for " + product.getProductName());
        item.setProductPrice(product.getPrice());
        item.setSelectedQuantity(request.getQuantity());

        cart.addItem(item);

        cartRepository.save(cart);

        return new InvoiceResponse(cart.getCustomerId(), cart.getItems(), cart.getTotalAmount());
    }

    public InvoiceResponse getInvoice(Long customerId) {

        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseThrow(() ->
                        new NotFoundException("Cart for customer " + customerId + " not found"));

        return new InvoiceResponse(cart.getCustomerId(), cart.getItems(), cart.getTotalAmount());
    }
}

