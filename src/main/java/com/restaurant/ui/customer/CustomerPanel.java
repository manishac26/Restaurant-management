package com.restaurant.ui.customer;

import com.restaurant.model.Customer;
import com.restaurant.service.CustomerService;
import com.restaurant.service.impl.CustomerServiceImpl;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CustomerPanel extends JPanel {
    private final CustomerService customerService;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;

    public CustomerPanel() {
        this.customerService = new CustomerServiceImpl();
        setupUI();
        loadData();
    }

    private void setupUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(Color.WHITE);

        // Top Search and Add Bar
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setOpaque(false);

        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(300, 35));
        txtSearch.setToolTipText("Search by Name or Phone");
        txtSearch.addActionListener(e -> searchData());
        
        JButton btnSearch = new JButton("Search");
        btnSearch.addActionListener(e -> searchData());

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchBar.setOpaque(false);
        searchBar.add(new JLabel("Search: "));
        searchBar.add(txtSearch);
        searchBar.add(btnSearch);

        JButton btnAdd = new JButton("Add New Customer");
        btnAdd.setBackground(new Color(46, 204, 113));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnAdd.addActionListener(e -> showCustomerDialog(null));

        topPanel.add(searchBar, BorderLayout.WEST);
        topPanel.add(btnAdd, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Name", "Phone", "Email", "Address", "Loyalty Points"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(30);
        table.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom Actions
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setOpaque(false);

        JButton btnEdit = new JButton("Edit Selected");
        btnEdit.addActionListener(e -> handleEdit());

        JButton btnDelete = new JButton("Delete Selected");
        btnDelete.setBackground(new Color(231, 76, 60));
        btnDelete.setForeground(Color.WHITE);
        btnDelete.addActionListener(e -> handleDelete());

        bottomPanel.add(btnEdit);
        bottomPanel.add(btnDelete);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void loadData() {
        tableModel.setRowCount(0);
        List<Customer> customers = customerService.getAllCustomers();
        for (Customer c : customers) {
            tableModel.addRow(new Object[]{
                c.getId(), c.getName(), c.getPhone(), c.getEmail(), c.getAddress(), c.getLoyaltyPoints()
            });
        }
    }

    private void searchData() {
        String query = txtSearch.getText().trim();
        tableModel.setRowCount(0);
        List<Customer> customers = customerService.searchCustomers(query);
        for (Customer c : customers) {
            tableModel.addRow(new Object[]{
                c.getId(), c.getName(), c.getPhone(), c.getEmail(), c.getAddress(), c.getLoyaltyPoints()
            });
        }
    }

    private void handleEdit() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a customer to edit.");
            return;
        }
        int id = (int) table.getValueAt(row, 0);
        List<Customer> customers = customerService.getAllCustomers(); // Or fetch by ID
        Customer customer = customers.stream().filter(c -> c.getId() == id).findFirst().orElse(null);
        if (customer != null) {
            showCustomerDialog(customer);
        }
    }

    private void handleDelete() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a customer to delete.");
            return;
        }
        int id = (int) table.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this customer?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (customerService.deleteCustomer(id)) {
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "Error deleting customer.");
            }
        }
    }

    private void showCustomerDialog(Customer customer) {
        boolean isEdit = customer != null;
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), isEdit ? "Edit Customer" : "Add Customer", true);
        dialog.setSize(400, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtName = new JTextField(isEdit ? customer.getName() : "");
        JTextField txtPhone = new JTextField(isEdit ? customer.getPhone() : "");
        JTextField txtEmail = new JTextField(isEdit ? customer.getEmail() : "");
        JTextArea txtAddress = new JTextArea(3, 20);
        txtAddress.setText(isEdit ? customer.getAddress() : "");
        JScrollPane addrScroll = new JScrollPane(txtAddress);

        gbc.gridx = 0; gbc.gridy = 0; dialog.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; dialog.add(txtName, gbc);

        gbc.gridx = 0; gbc.gridy = 1; dialog.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1; dialog.add(txtPhone, gbc);

        gbc.gridx = 0; gbc.gridy = 2; dialog.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; dialog.add(txtEmail, gbc);

        gbc.gridx = 0; gbc.gridy = 3; dialog.add(new JLabel("Address:"), gbc);
        gbc.gridx = 1; dialog.add(addrScroll, gbc);

        JButton btnSave = new JButton("Save");
        btnSave.addActionListener(e -> {
            if (txtName.getText().isEmpty() || txtPhone.getText().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Name and Phone are required.");
                return;
            }
            Customer c = isEdit ? customer : new Customer();
            c.setName(txtName.getText());
            c.setPhone(txtPhone.getText());
            c.setEmail(txtEmail.getText());
            c.setAddress(txtAddress.getText());

            boolean success = isEdit ? customerService.updateCustomer(c) : customerService.addCustomer(c);
            if (success) {
                dialog.dispose();
                loadData();
            } else {
                JOptionPane.showMessageDialog(dialog, "Error saving customer. Check if phone already exists.");
            }
        });

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        dialog.add(btnSave, gbc);

        dialog.setVisible(true);
    }
}
