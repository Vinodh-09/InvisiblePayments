package com.example.invisiblepayments.service;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.stereotype.Service;

import com.example.invisiblepayments.entity.Product;
import com.example.invisiblepayments.exception.NotFoundException;
import com.example.invisiblepayments.repo.ProductRepository;

import java.util.List;

@Service
public class ProductService {

    private static final Log log = LogFactory.getLog(ProductService.class);

    private final ProductRepository productRepository;

    // Manual constructor (replaces @RequiredArgsConstructor)
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> getAllProducts() {
        log.debug("Fetching all products");
        return productRepository.findAll();
    }

    public Product findByRfidOrThrow(String rfidCode) {
        log.debug("Searching product by RFID: " + rfidCode);

        return productRepository.findByRfidCode(rfidCode)
                .orElseThrow(() ->
                        new NotFoundException("Product with RFID " + rfidCode + " not found"));
    }

    public void decreaseStock(Product product, int quantity) {

        if (product.getAvailableCount() < quantity) {
            throw new NotFoundException("Insufficient stock for product: " + product.getProductName());
        }

        int newCount = product.getAvailableCount() - quantity;
        product.setAvailableCount(newCount);

        productRepository.save(product); 

        log.info("Stock updated for product " + product.getProductName() +
                ". New count: " + newCount);
    }

}


