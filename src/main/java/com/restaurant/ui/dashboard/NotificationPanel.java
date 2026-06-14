package com.restaurant.ui.dashboard;

import com.restaurant.model.Notification;
import com.restaurant.service.NotificationService;
import com.restaurant.service.impl.NotificationServiceImpl;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class NotificationPanel extends JPanel {
    private final NotificationService notificationService;
    private JTable table;
    private DefaultTableModel tableModel;

    public NotificationPanel() {
        this.notificationService = new NotificationServiceImpl();
        setupUI();
        loadData();
    }

    private void setupUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel lblTitle = new JLabel("System Alerts & Notifications");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(lblTitle, BorderLayout.NORTH);

        String[] columns = {"ID", "Date", "Type", "Message", "Customer"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(30);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomBar.setOpaque(false);
        
        JButton btnRead = new JButton("Mark as Read");
        btnRead.addActionListener(e -> handleMarkRead());
        
        JButton btnCheck = new JButton("Scan for Alerts");
        btnCheck.setBackground(new Color(52, 152, 219));
        btnCheck.setForeground(Color.WHITE);
        btnCheck.addActionListener(e -> {
            notificationService.checkAndGenerateNotifications();
            loadData();
        });

        bottomBar.add(btnCheck);
        bottomBar.add(btnRead);
        add(bottomBar, BorderLayout.SOUTH);
    }

    private void loadData() {
        tableModel.setRowCount(0);
        List<Notification> list = notificationService.getUnreadNotifications();
        for (Notification n : list) {
            tableModel.addRow(new Object[]{
                n.getId(), n.getCreatedAt(), n.getNotificationType(), n.getMessage(), n.getCustomerName()
            });
        }
    }

    private void handleMarkRead() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        int id = (int) table.getValueAt(row, 0);
        if (notificationService.markAsRead(id)) {
            loadData();
        }
    }
}
