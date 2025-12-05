package com.example.invisiblepayments.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "customers")
@SequenceGenerator(
		name = "customer_seq",
		sequenceName = "customer_seq",
		initialValue = 10000000,
		allocationSize = 1
)
public class Customer {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "customer_seq")
	@Column(name = "customer_id", updatable = false, nullable = false)
	private Long customerId;

	@NotBlank(message = "Customer name is required")
	@Size(max = 100, message = "Customer name must not exceed 100 characters")
	@Column(name = "customer_name", nullable = false, length = 100)
	private String customerName;

	@NotNull(message = "Fingerprint template is required")
	@Lob
	@Column(name = "fingerprint_template", nullable = false, columnDefinition = "BLOB")
	@JsonIgnore                   // Don't expose fingerprint template in JSON responses for security
	private byte[] fingerprintTemplate;

	@NotNull(message = "Wallet balance is required")
	@DecimalMin(value = "0.0", inclusive = true, message = "Wallet balance must be positive")
	@Column(name = "wallet_balance", nullable = false)
	private Double walletBalance;


	public Long getCustomerId() {
		return customerId;
	}

	public void setCustomerId(Long customerId) {
		this.customerId = customerId;
	}

	public String getCustomerName() {
		return customerName;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public Double getWalletBalance() {
		return walletBalance;
	}

	public void setWalletBalance(Double walletBalance) {
		this.walletBalance = walletBalance;
	}

	public byte[] getFingerprintTemplate() {
		return fingerprintTemplate;
	}

	public void setFingerprintTemplate(byte[] fingerprintTemplate) {
		this.fingerprintTemplate = fingerprintTemplate;
	}
}
