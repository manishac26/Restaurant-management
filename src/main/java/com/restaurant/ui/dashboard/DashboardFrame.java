package com.restaurant.ui.dashboard;

import com.restaurant.model.User;
import com.restaurant.ui.customer.CustomerPanel;
import com.restaurant.ui.menu.MenuPanel;
import com.restaurant.ui.order.OrderPanel;
import com.restaurant.ui.subscription.SubscriptionPanel;
import com.restaurant.ui.report.ReportPanel;
import com.restaurant.ui.login.LoginFrame;
import com.restaurant.service.ReportService;
import com.restaurant.service.impl.ReportServiceImpl;
import com.restaurant.util.SessionManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class DashboardFrame extends JFrame {
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private final User currentUser;
    private final ReportService reportService;
    
    private JLabel lblStatRevenue, lblStatOrders, lblStatSubs;

    public DashboardFrame() {
        this.currentUser = SessionManager.getCurrentUser();
        this.reportService = new ReportServiceImpl();
        if (this.currentUser == null) {
            dispose();
            new LoginFrame().setVisible(true);
            return;
        }
        setupUI();
        refreshHomeStats();
    }

    private void setupUI() {
        setTitle("Restaurant Management System - Dashboard (" + currentUser.getRoleName() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1000, 700));

        // Main Layout
        setLayout(new BorderLayout());

        // Sidebar
        add(createSidebar(), BorderLayout.WEST);

        // Header
        add(createHeader(), BorderLayout.NORTH);

        // Content Area (CardLayout)
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(Color.WHITE);

        // Initial Home/Dashboard Panel
        contentPanel.add(createHomePanel(), "HOME");
        
        // Modules
        contentPanel.add(new CustomerPanel(), "CUSTOMERS");
        contentPanel.add(new MenuPanel(), "MENU");
        contentPanel.add(new OrderPanel(), "ORDERS");
        contentPanel.add(new SubscriptionPanel(), "SUBSCRIPTIONS");
        contentPanel.add(new ReportPanel(), "REPORTS");
        contentPanel.add(new NotificationPanel(), "NOTIFICATIONS");

        add(contentPanel, BorderLayout.CENTER);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBackground(new Color(44, 62, 80));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        String[] menuItems = {"Dashboard", "Customers", "Menu", "Orders", "Subscriptions", "Reports", "Alerts"};
        String[] cards = {"HOME", "CUSTOMERS", "MENU", "ORDERS", "SUBSCRIPTIONS", "REPORTS", "NOTIFICATIONS"};

        for (int i = 0; i < menuItems.length; i++) {
            JButton btn = createSidebarButton(menuItems[i], cards[i]);
            sidebar.add(btn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        sidebar.add(Box.createVerticalGlue());

        JButton btnLogout = new JButton("Logout");
        btnLogout.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogout.setMaximumSize(new Dimension(200, 40));
        btnLogout.setBackground(new Color(192, 57, 43));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.addActionListener(e -> handleLogout());
        sidebar.add(btnLogout);

        return sidebar;
    }

    private JButton createSidebarButton(String text, String cardName) {
        JButton btn = new JButton(text);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(200, 40));
        btn.setBackground(new Color(52, 73, 94));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        
        btn.addActionListener(e -> {
            if (cardName.equals("HOME")) refreshHomeStats();
            cardLayout.show(contentPanel, cardName);
        });
        
        // Hover effect
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(52, 152, 219));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(52, 73, 94));
            }
        });

        return btn;
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 60));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));

        JLabel lblTitle = new JLabel("  Restaurant Management System");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.add(lblTitle, BorderLayout.WEST);

        JLabel lblUser = new JLabel("Welcome, " + currentUser.getFullName() + " (" + currentUser.getRoleName() + ")  ");
        lblUser.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        header.add(lblUser, BorderLayout.EAST);

        return header;
    }

    private JPanel createHomePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel lblHeader = new JLabel("Today's Overview");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 28));
        panel.add(lblHeader, BorderLayout.NORTH);

        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 20, 0));
        statsPanel.setOpaque(false);
        
        lblStatRevenue = new JLabel("₹ 0.00", SwingConstants.CENTER);
        lblStatOrders = new JLabel("0", SwingConstants.CENTER);
        lblStatSubs = new JLabel("0", SwingConstants.CENTER);

        statsPanel.add(createStatCard("Daily Revenue", lblStatRevenue, new Color(46, 204, 113)));
        statsPanel.add(createStatCard("Today's Orders", lblStatOrders, new Color(52, 152, 219)));
        statsPanel.add(createStatCard("Active Subs", lblStatSubs, new Color(241, 196, 15)));

        panel.add(statsPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(color);
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        card.add(lblTitle, BorderLayout.NORTH);

        valueLabel.setForeground(Color.WHITE);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private void refreshHomeStats() {
        lblStatRevenue.setText("₹ " + reportService.getDailyRevenue().setScale(2).toString());
        lblStatOrders.setText(String.valueOf(reportService.getTodayOrdersCount()));
        lblStatSubs.setText(String.valueOf(reportService.getActiveSubscriptionsCount()));
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            SessionManager.logout();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}
