package com.example.invisiblepayments.service;

import com.example.invisiblepayments.entity.Customer;
import com.example.invisiblepayments.fingerprint.DuplicateFingerprintException;
import com.example.invisiblepayments.exception.ResourceNotFoundException;
import com.example.invisiblepayments.fingerprint.FingerprintException;
import com.example.invisiblepayments.repo.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class CustomerService {

    private static final Logger log = LoggerFactory.getLogger(CustomerService.class);

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private FingerprintService fingerprintService;

    /**
     * Authenticates a user using fingerprint matching.
     */
    public String authenticateUser(MultipartFile fingerprintImage) throws FingerprintException {
        log.info("Attempting fingerprint authentication");

        byte[] probeTemplate = fingerprintService.extractTemplate(fingerprintImage);

        List<Customer> allCustomers = customerRepository.findAll();

        if (allCustomers.isEmpty()) {
            log.warn("No customers found in database");
            throw new ResourceNotFoundException("No registered customers found");
        }

        Customer matchedCustomer = null;
        double bestScore = -1;

        for (Customer customer : allCustomers) {
            if (customer.getFingerprintTemplate() != null) {

                boolean isMatch = fingerprintService.matchTemplates(
                        probeTemplate,
                        customer.getFingerprintTemplate()
                );

                if (isMatch) {
                    double score = fingerprintService.findBestMatch(
                            probeTemplate,
                            customer.getFingerprintTemplate()
                    );

                    if (score > bestScore) {
                        bestScore = score;
                        matchedCustomer = customer;
                    }
                }
            }
        }

        if (matchedCustomer == null) {
            log.warn("Fingerprint authentication failed - no match found");
            throw new ResourceNotFoundException("Fingerprint authentication failed. No matching customer found.");
        }

        log.info("Fingerprint authentication successful for customerId={}, matchScore={}",
                matchedCustomer.getCustomerId(), bestScore);

        return "Authentication successful for user: " + matchedCustomer.getCustomerName();
    }

    /**
     * Registers a new customer with fingerprint template.
     * Includes duplicate fingerprint detection.
     */
    public Customer registerCustomer(Customer customer, MultipartFile fingerprintImage) throws FingerprintException {
        log.info("Registering new customer: {}", customer.getCustomerName());

        // Extract fingerprint template
        byte[] newTemplate = fingerprintService.extractTemplate(fingerprintImage);

        // Duplicate fingerprint check
        List<Customer> allCustomers = customerRepository.findAll();

        for (Customer existing : allCustomers) {
            if (existing.getFingerprintTemplate() != null) {

                boolean isMatch = fingerprintService.matchTemplates(
                        newTemplate,
                        existing.getFingerprintTemplate()
                );

                if (isMatch) {
                    log.warn("Duplicate fingerprint detected for existing customerId={}", existing.getCustomerId());
                    throw new DuplicateFingerprintException(
                            "Fingerprint already registered for another customer: " + existing.getCustomerName()
                    );
                }
            }
        }

        // Save new customer
        customer.setFingerprintTemplate(newTemplate);
        Customer savedCustomer = customerRepository.save(customer);

        log.info("Customer registered successfully with customerId={}", savedCustomer.getCustomerId());
        return savedCustomer;
    }

    /**
     * Legacy method for backward compatibility.
     */
    public Customer registerCustomer(Customer customer) {
        log.warn("Registering customer without fingerprint template (legacy method)");
        return customerRepository.save(customer);
    }
}
