package com.example.invisiblepayments.service;

import com.example.invisiblepayments.entity.Customer;
import com.example.invisiblepayments.repo.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CustomerService {

	@Autowired
	private CustomerRepository customerRepository;

	public String authenticateUser(String biometricId) {
		Optional<Customer> customerOpt = customerRepository.findByBiometricId(biometricId);

		if (customerOpt.isPresent()) {
			if (biometricId.startsWith("BIO")) {
				return "Authentication successful for user: " + customerOpt.get().getCustomerName();
			} else {
				return "Invalid biometric authentication. Please try again.";
			}
		} else {
			return "User not found with given biometric ID.";
		}
	}

	public Customer registerCustomer(Customer customer) {
		return customerRepository.save(customer);
	}
}
