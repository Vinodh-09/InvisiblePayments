package com.example.invisiblepayments.controller;

import com.example.invisiblepayments.entity.Customer;
import com.example.invisiblepayments.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

	@Autowired
	private CustomerService customerService;

	@PostMapping("/register")
	public Customer registerCustomer(@RequestBody Customer customer) {
		return customerService.registerCustomer(customer);
	}

	@PostMapping("/authenticate")
	public String authenticateUser(@RequestParam String biometricId) {
		return customerService.authenticateUser(biometricId);
	}
}
