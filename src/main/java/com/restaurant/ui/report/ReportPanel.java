package com.restaurant.ui.report;

import com.restaurant.service.ReportService;
import com.restaurant.service.impl.ReportServiceImpl;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.Map;

public class ReportPanel extends JPanel {
    private final ReportService reportService;
    
    private JLabel lblDailyRev, lblWeeklyRev, lblMonthlyRev, lblActiveSubs;
    private JTable topItemsTable, categoryRevTable;
    private DefaultTableModel topItemsModel, categoryRevModel;

    public ReportPanel() {
        this.reportService = new ReportServiceImpl();
        setupUI();
        refreshData();
    }

    private void setupUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top Metrics Panel
        JPanel metricsPanel = new JPanel(new GridLayout(1, 4, 20, 0));
        metricsPanel.setOpaque(false);

        lblDailyRev = createMetricLabel("Daily Revenue");
        lblWeeklyRev = createMetricLabel("Weekly Revenue");
        lblMonthlyRev = createMetricLabel("Monthly Revenue");
        lblActiveSubs = createMetricLabel("Active Subscriptions");

        metricsPanel.add(createMetricCard("Daily Revenue", lblDailyRev, new Color(41, 128, 185)));
        metricsPanel.add(createMetricCard("Weekly Revenue", lblWeeklyRev, new Color(39, 174, 96)));
        metricsPanel.add(createMetricCard("Monthly Revenue", lblMonthlyRev, new Color(142, 68, 173)));
        metricsPanel.add(createMetricCard("Active Subs", lblActiveSubs, new Color(230, 126, 34)));

        add(metricsPanel, BorderLayout.NORTH);

        // Center Tables Panel
        JPanel tablesPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        tablesPanel.setOpaque(false);

        // Top Selling Items
        JPanel topItemsPanel = new JPanel(new BorderLayout(10, 10));
        topItemsPanel.setOpaque(false);
        topItemsPanel.add(new JLabel("Top Selling Items", SwingConstants.CENTER), BorderLayout.NORTH);
        topItemsModel = new DefaultTableModel(new String[]{"Item Name", "Quantity Sold"}, 0);
        topItemsTable = new JTable(topItemsModel);
        topItemsPanel.add(new JScrollPane(topItemsTable), BorderLayout.CENTER);

        // Revenue by Category
        JPanel categoryRevPanel = new JPanel(new BorderLayout(10, 10));
        categoryRevPanel.setOpaque(false);
        categoryRevPanel.add(new JLabel("Revenue by Category", SwingConstants.CENTER), BorderLayout.NORTH);
        categoryRevModel = new DefaultTableModel(new String[]{"Category", "Revenue"}, 0);
        categoryRevTable = new JTable(categoryRevModel);
        categoryRevPanel.add(new JScrollPane(categoryRevTable), BorderLayout.CENTER);

        tablesPanel.add(topItemsPanel);
        tablesPanel.add(categoryRevPanel);

        add(tablesPanel, BorderLayout.CENTER);

        JButton btnRefresh = new JButton("Refresh Reports");
        btnRefresh.addActionListener(e -> refreshData());
        add(btnRefresh, BorderLayout.SOUTH);
    }

    private JPanel createMetricCard(String title, JLabel valueLabel, Color color) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(color);
        card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JLabel lblTitle = new JLabel(title);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JLabel createMetricLabel(String text) {
        JLabel label = new JLabel("₹ 0.00");
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Segoe UI", Font.BOLD, 22));
        return label;
    }

    private void refreshData() {
        lblDailyRev.setText("₹ " + reportService.getDailyRevenue().setScale(2).toString());
        lblWeeklyRev.setText("₹ " + reportService.getWeeklyRevenue().setScale(2).toString());
        lblMonthlyRev.setText("₹ " + reportService.getMonthlyRevenue().setScale(2).toString());
        lblActiveSubs.setText(String.valueOf(reportService.getActiveSubscriptionsCount()));

        topItemsModel.setRowCount(0);
        Map<String, Integer> topItems = reportService.getTopSellingItems(10);
        topItems.forEach((name, qty) -> topItemsModel.addRow(new Object[]{name, qty}));

        categoryRevModel.setRowCount(0);
        Map<String, BigDecimal> catRev = reportService.getRevenueByCategory();
        catRev.forEach((name, rev) -> categoryRevModel.addRow(new Object[]{name, "₹ " + rev.setScale(2).toString()}));
    }
}
