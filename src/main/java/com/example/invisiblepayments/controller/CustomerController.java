package com.example.invisiblepayments.controller;

import com.example.invisiblepayments.entity.Customer;
import com.example.invisiblepayments.fingerprint.DuplicateFingerprintException;
import com.example.invisiblepayments.exception.ResourceNotFoundException;
import com.example.invisiblepayments.fingerprint.FingerprintException;
import com.example.invisiblepayments.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @PostMapping("/register")
    public ResponseEntity<?> registerCustomer(
            @RequestParam("customerName") String customerName,
            @RequestParam("walletBalance") Double walletBalance,
            @RequestParam("fingerprint") MultipartFile fingerprintImage) {

        try {
            Customer customer = new Customer();
            customer.setCustomerName(customerName);
            customer.setWalletBalance(walletBalance);
            Customer savedCustomer = customerService.registerCustomer(customer, fingerprintImage);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedCustomer);

        } catch (DuplicateFingerprintException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", e.getMessage()));

        } catch (FingerprintException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Failed to process fingerprint: " + e.getMessage()));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Registration failed: " + e.getMessage()));
        }
    }

    @PostMapping("/authenticate")
    public ResponseEntity<?> authenticateUser(
            @RequestParam("fingerprint") MultipartFile fingerprintImage) {

        try {
            String result = customerService.authenticateUser(fingerprintImage);
            return ResponseEntity.ok(Map.of("message", result));

        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));

        } catch (FingerprintException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Failed to process fingerprint: " + e.getMessage()));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Authentication failed: " + e.getMessage()));
        }
    }
}