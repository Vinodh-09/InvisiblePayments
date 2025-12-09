package com.example.invisiblepayments.Dto;

import java.util.List;

import com.example.invisiblepayments.entity.CartItem;

public class InvoiceResponse {

    private Long customerId;
    private List<CartItem> items;
    private double totalAmount;
	public Long getCustomerId() {
		return customerId;
	}
	public void setCustomerId(Long customerId) {
		this.customerId = customerId;
	}
	public List<CartItem> getItems() {
		return items;
	}
	public void setItems(List<CartItem> items) {
		this.items = items;
	}
	public double getTotalAmount() {
		return totalAmount;
	}
	public void setTotalAmount(double totalAmount) {
		this.totalAmount = totalAmount;
	}
	public InvoiceResponse(Long customerId, List<CartItem> items, double totalAmount) {
		super();
		this.customerId = customerId;
		this.items = items;
		this.totalAmount = totalAmount;
	}
	
	public InvoiceResponse() {
		
	}
	
}

