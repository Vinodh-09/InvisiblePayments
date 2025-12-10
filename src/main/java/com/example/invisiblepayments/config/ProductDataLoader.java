//package com.example.invisiblepayments.config;
//
//import org.springframework.stereotype.Component;
//import com.example.invisiblepayments.entity.Product;
//import com.example.invisiblepayments.repo.ProductRepository;
//import jakarta.annotation.PostConstruct;
//
//@Component
//public class ProductDataLoader {
//
//    private final ProductRepository repo;
//
//    public ProductDataLoader(ProductRepository repo) {
//        this.repo = repo;
//    }
//
////    @PostConstruct
////    public void load() {
////
////        if (repo.count() == 0) {
////
////            repo.save(new Product("Laptop", "RFID1001", 75000.0, "ACTIVE", 10));
////            repo.save(new Product("Smartphone", "RFID1002", 35000.0, "ACTIVE", 20));
////            repo.save(new Product("Headphones", "RFID1003", 2000.0, "ACTIVE", 50));
////            repo.save(new Product("Smartwatch", "RFID1004", 12000.0, "ACTIVE", 15));
////            repo.save(new Product("Keyboard", "RFID1005", 1500.0, "ACTIVE", 30));
////        }
////    }
//}
