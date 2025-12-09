package com.example.invisiblepayments.controller;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.web.bind.annotation.*;

import com.example.invisiblepayments.entity.Product;
import com.example.invisiblepayments.service.ProductService;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private static final Log log = LogFactory.getLog(ProductController.class);

    private final ProductService productService;

   
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<Product> getAllProducts() {
        log.info("GET /api/products called");
        return productService.getAllProducts();
    }
}

