package com.restaurant.ui.subscription;

import com.restaurant.model.Customer;
import com.restaurant.model.CustomerSubscription;
import com.restaurant.model.SubscriptionPlan;
import com.restaurant.service.CustomerService;
import com.restaurant.service.SubscriptionService;
import com.restaurant.service.impl.CustomerServiceImpl;
import com.restaurant.service.impl.SubscriptionServiceImpl;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SubscriptionPanel extends JPanel {
    private final SubscriptionService subService;
    private final CustomerService customerService;
    private JTable subTable;
    private DefaultTableModel subTableModel;
    private JTable planTable;
    private DefaultTableModel planTableModel;

    public SubscriptionPanel() {
        this.subService = new SubscriptionServiceImpl();
        this.customerService = new CustomerServiceImpl();
        setupUI();
        loadPlans();
        loadSubscriptions();
    }

    private void setupUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));

        tabbedPane.addTab("Customer Subscriptions", createSubscriptionListPanel());
        tabbedPane.addTab("Subscription Plans", createPlanListPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createSubscriptionListPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topBar.setOpaque(false);
        JButton btnNewSub = new JButton("New Enrollment");
        btnNewSub.setBackground(new Color(46, 204, 113));
        btnNewSub.setForeground(Color.WHITE);
        btnNewSub.addActionListener(e -> showEnrollmentDialog());
        topBar.add(btnNewSub);
        panel.add(topBar, BorderLayout.NORTH);

        String[] columns = {"ID", "Customer", "Plan", "Start Date", "Expiry Date", "Status"};
        subTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        subTable = new JTable(subTableModel);
        subTable.setRowHeight(30);
        panel.add(new JScrollPane(subTable), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createPlanListPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);

        String[] columns = {"ID", "Plan Name", "Price", "Discount %", "Reward Mult.", "Validity (Days)"};
        planTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        planTable = new JTable(planTableModel);
        planTable.setRowHeight(30);
        panel.add(new JScrollPane(planTable), BorderLayout.CENTER);

        return panel;
    }

    private void loadPlans() {
        planTableModel.setRowCount(0);
        List<SubscriptionPlan> plans = subService.getAllPlans();
        for (SubscriptionPlan p : plans) {
            planTableModel.addRow(new Object[]{
                p.getId(), p.getName(), p.getMonthlyPrice(), p.getDiscountPercentage(), p.getRewardMultiplier(), p.getValidityDays()
            });
        }
    }

    private void loadSubscriptions() {
        subTableModel.setRowCount(0);
        List<CustomerSubscription> subs = subService.getAllCustomerSubscriptions();
        for (CustomerSubscription s : subs) {
            subTableModel.addRow(new Object[]{
                s.getId(), s.getCustomerName(), s.getPlanName(), s.getStartDate(), s.getExpiryDate(), s.getStatus()
            });
        }
    }

    private void showEnrollmentDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "New Subscription Enrollment", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JComboBox<CustomerWrapper> comboCustomer = new JComboBox<>();
        List<Customer> customers = customerService.getAllCustomers();
        for (Customer c : customers) comboCustomer.addItem(new CustomerWrapper(c));

        JComboBox<SubscriptionPlan> comboPlan = new JComboBox<>();
        List<SubscriptionPlan> plans = subService.getAllPlans();
        for (SubscriptionPlan p : plans) comboPlan.addItem(p);

        gbc.gridx = 0; gbc.gridy = 0; dialog.add(new JLabel("Customer:"), gbc);
        gbc.gridx = 1; dialog.add(comboCustomer, gbc);
        gbc.gridx = 0; gbc.gridy = 1; dialog.add(new JLabel("Plan:"), gbc);
        gbc.gridx = 1; dialog.add(comboPlan, gbc);

        JButton btnEnroll = new JButton("Enroll Now");
        btnEnroll.addActionListener(e -> {
            CustomerWrapper cw = (CustomerWrapper) comboCustomer.getSelectedItem();
            SubscriptionPlan plan = (SubscriptionPlan) comboPlan.getSelectedItem();
            if (cw != null && plan != null) {
                if (subService.subscribeCustomer(cw.customer.getId(), plan.getId())) {
                    dialog.dispose();
                    loadSubscriptions();
                }
            }
        });

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        dialog.add(btnEnroll, gbc);
        dialog.setVisible(true);
    }

    // Helper class for combo box display
    private static class CustomerWrapper {
        Customer customer;
        CustomerWrapper(Customer c) { this.customer = c; }
        @Override public String toString() { return customer.getName() + " (" + customer.getPhone() + ")"; }
    }
}
