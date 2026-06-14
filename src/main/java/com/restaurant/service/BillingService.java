package com.restaurant.service;

import com.restaurant.model.Order;
import com.restaurant.model.Payment;

public interface BillingService {
    boolean processPayment(Payment payment);
    String generateInvoice(Order order, Payment payment);
}
