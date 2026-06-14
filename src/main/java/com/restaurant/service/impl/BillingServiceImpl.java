package com.restaurant.service.impl;

import com.restaurant.dao.PaymentDAO;
import com.restaurant.dao.impl.PaymentDAOImpl;
import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import com.restaurant.model.Payment;
import com.restaurant.service.BillingService;

import java.text.SimpleDateFormat;
import java.util.Date;

public class BillingServiceImpl implements BillingService {
    private final PaymentDAO paymentDAO;

    public BillingServiceImpl() {
        this.paymentDAO = new PaymentDAOImpl();
    }

    @Override
    public boolean processPayment(Payment payment) {
        return paymentDAO.save(payment);
    }

    @Override
    public String generateInvoice(Order order, Payment payment) {
        StringBuilder sb = new StringBuilder();
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");

        sb.append("------------------------------------------\n");
        sb.append("       RESTAURANT MANAGEMENT SYSTEM       \n");
        sb.append("------------------------------------------\n");
        sb.append("Invoice No: ").append(order.getId()).append("\n");
        sb.append("Date      : ").append(sdf.format(new Date())).append("\n");
        sb.append("Customer  : ").append(order.getCustomerName() != null ? order.getCustomerName() : "Walk-in").append("\n");
        sb.append("------------------------------------------\n");
        sb.append(String.format("%-20s %3s %8s %8s\n", "Item", "Qty", "Price", "Total"));
        sb.append("------------------------------------------\n");

        for (OrderItem item : order.getOrderItems()) {
            sb.append(String.format("%-20s %3d %8.2f %8.2f\n", 
                item.getMenuItemName(), 
                item.getQuantity(), 
                item.getUnitPrice(), 
                item.getSubtotal()));
        }

        sb.append("------------------------------------------\n");
        sb.append(String.format("%-33s: %8.2f\n", "Subtotal", order.getSubtotal()));
        sb.append(String.format("%-33s: %8.2f\n", "Discount", order.getDiscountAmount()));
        sb.append(String.format("%-33s: %8.2f\n", "GST (5%)", order.getGstAmount()));
        sb.append("------------------------------------------\n");
        sb.append(String.format("%-33s: %8.2f\n", "GRAND TOTAL", order.getGrandTotal()));
        sb.append("------------------------------------------\n");
        sb.append("Payment Method: ").append(payment.getPaymentMethod()).append("\n");
        sb.append("Status        : ").append(payment.getPaymentStatus()).append("\n");
        sb.append("------------------------------------------\n");
        sb.append("          Thank you! Visit again.         \n");
        sb.append("------------------------------------------\n");

        return sb.toString();
    }
}
