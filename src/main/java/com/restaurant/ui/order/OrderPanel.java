package com.restaurant.ui.order;

import com.restaurant.model.*;
import com.restaurant.service.CustomerService;
import com.restaurant.service.MenuService;
import com.restaurant.service.OrderService;
import com.restaurant.service.BillingService;
import com.restaurant.service.impl.CustomerServiceImpl;
import com.restaurant.service.impl.MenuServiceImpl;
import com.restaurant.service.impl.OrderServiceImpl;
import com.restaurant.service.impl.BillingServiceImpl;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class OrderPanel extends JPanel {
    private final MenuService menuService;
    private final CustomerService customerService;
    private final OrderService orderService;
    private final BillingService billingService;
    
    private JComboBox<Customer> comboCustomer;
    private JComboBox<MenuItem> comboItems;
    private JComboBox<Payment.PaymentMethod> comboPaymentMethod;
    private JSpinner spinQuantity;
    private JTable cartTable;
    private DefaultTableModel cartModel;
    
    private JLabel lblSubtotal, lblDiscount, lblGST, lblGrandTotal;
    private List<OrderItem> currentItems = new ArrayList<>();

    public OrderPanel() {
        this.menuService = new MenuServiceImpl();
        this.customerService = new CustomerServiceImpl();
        this.orderService = new OrderServiceImpl();
        this.billingService = new BillingServiceImpl();
        setupUI();
        loadInitialData();
    }

    private void setupUI() {
        setLayout(new BorderLayout(15, 15));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Left Side: Order Construction
        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setOpaque(false);
        leftPanel.setPreferredSize(new Dimension(500, 0));

        // Top: Customer & Item Selection
        JPanel selectionPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        selectionPanel.setOpaque(false);

        comboCustomer = new JComboBox<>();
        comboItems = new JComboBox<>();
        comboPaymentMethod = new JComboBox<>(Payment.PaymentMethod.values());
        spinQuantity = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        
        JButton btnAddItem = new JButton("Add to Cart");
        btnAddItem.setBackground(new Color(52, 152, 219));
        btnAddItem.setForeground(Color.WHITE);
        btnAddItem.addActionListener(e -> addToCart());

        selectionPanel.add(new JLabel("Select Customer:"));
        selectionPanel.add(comboCustomer);
        selectionPanel.add(new JLabel("Select Menu Item:"));
        selectionPanel.add(comboItems);
        selectionPanel.add(new JLabel("Quantity:"));
        selectionPanel.add(spinQuantity);
        selectionPanel.add(new JLabel("Payment Method:"));
        selectionPanel.add(comboPaymentMethod);

        leftPanel.add(selectionPanel, BorderLayout.NORTH);
        leftPanel.add(btnAddItem, BorderLayout.CENTER);

        // Center: Cart Table
        String[] columns = {"Item", "Price", "Qty", "Total"};
        cartModel = new DefaultTableModel(columns, 0);
        cartTable = new JTable(cartModel);
        leftPanel.add(new JScrollPane(cartTable), BorderLayout.SOUTH);

        add(leftPanel, BorderLayout.WEST);

        // Right Side: Summary & Checkout
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBackground(new Color(248, 249, 250));
        rightPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JPanel summaryPanel = new JPanel(new GridLayout(4, 2, 10, 20));
        summaryPanel.setOpaque(false);

        lblSubtotal = new JLabel("₹ 0.00", SwingConstants.RIGHT);
        lblDiscount = new JLabel("₹ 0.00", SwingConstants.RIGHT);
        lblGST = new JLabel("₹ 0.00", SwingConstants.RIGHT);
        lblGrandTotal = new JLabel("₹ 0.00", SwingConstants.RIGHT);
        lblGrandTotal.setFont(new Font("Segoe UI", Font.BOLD, 22));

        summaryPanel.add(new JLabel("Subtotal:")); summaryPanel.add(lblSubtotal);
        summaryPanel.add(new JLabel("Discount:")); summaryPanel.add(lblDiscount);
        summaryPanel.add(new JLabel("GST (5%):")); summaryPanel.add(lblGST);
        summaryPanel.add(new JLabel("Grand Total:")); summaryPanel.add(lblGrandTotal);

        JButton btnCheckout = new JButton("Place Order & Pay");
        btnCheckout.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnCheckout.setBackground(new Color(46, 204, 113));
        btnCheckout.setForeground(Color.WHITE);
        btnCheckout.setPreferredSize(new Dimension(0, 60));
        btnCheckout.addActionListener(e -> placeOrder());

        rightPanel.add(summaryPanel, BorderLayout.NORTH);
        rightPanel.add(btnCheckout, BorderLayout.SOUTH);

        add(rightPanel, BorderLayout.CENTER);
    }

    private void loadInitialData() {
        comboCustomer.removeAllItems();
        comboCustomer.addItem(null); // Walk-in
        customerService.getAllCustomers().forEach(comboCustomer::addItem);

        comboItems.removeAllItems();
        menuService.getAllMenuItems().stream()
            .filter(MenuItem::isAvailable)
            .forEach(comboItems::addItem);
    }

    private void addToCart() {
        MenuItem item = (MenuItem) comboItems.getSelectedItem();
        if (item == null) return;

        int qty = (int) spinQuantity.getValue();
        BigDecimal total = item.getPrice().multiply(new BigDecimal(qty));

        OrderItem oi = new OrderItem();
        oi.setMenuItemId(item.getId());
        oi.setMenuItemName(item.getName());
        oi.setQuantity(qty);
        oi.setUnitPrice(item.getPrice());
        oi.setSubtotal(total);

        currentItems.add(oi);
        cartModel.addRow(new Object[]{item.getName(), item.getPrice(), qty, total});
        updateTotals();
    }

    private void updateTotals() {
        BigDecimal subtotal = currentItems.stream()
            .map(OrderItem::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        lblSubtotal.setText("₹ " + subtotal.setScale(2).toString());
    }

    private void placeOrder() {
        if (currentItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty!");
            return;
        }

        Order order = new Order();
        Customer customer = (Customer) comboCustomer.getSelectedItem();
        if (customer != null) {
            order.setCustomerId(customer.getId());
            order.setCustomerName(customer.getName());
        }
        
        BigDecimal subtotal = currentItems.stream()
            .map(OrderItem::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        order.setSubtotal(subtotal);
        order.setOrderItems(currentItems);

        // For simplicity, 0 points redeemed here
        Order processed = orderService.processOrder(order, 0);

        if (processed.getId() != -1) {
            // Process Payment
            Payment payment = new Payment();
            payment.setOrderId(processed.getId());
            payment.setAmount(processed.getGrandTotal());
            payment.setPaymentMethod((Payment.PaymentMethod) comboPaymentMethod.getSelectedItem());
            payment.setPaymentStatus(Payment.PaymentStatus.SUCCESS);
            payment.setTransactionId("TRX" + System.currentTimeMillis());

            if (billingService.processPayment(payment)) {
                String invoice = billingService.generateInvoice(processed, payment);
                
                JTextArea invoiceArea = new JTextArea(invoice);
                invoiceArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
                invoiceArea.setEditable(false);
                
                JOptionPane.showMessageDialog(this, new JScrollPane(invoiceArea), "Invoice", JOptionPane.INFORMATION_MESSAGE);
                resetOrder();
            }
        }
    }

    private void resetOrder() {
        currentItems.clear();
        cartModel.setRowCount(0);
        lblSubtotal.setText("₹ 0.00");
        lblDiscount.setText("₹ 0.00");
        lblGST.setText("₹ 0.00");
        lblGrandTotal.setText("₹ 0.00");
    }
}
