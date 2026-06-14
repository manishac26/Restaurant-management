package com.restaurant.ui.menu;

import com.restaurant.model.Category;
import com.restaurant.model.MenuItem;
import com.restaurant.service.MenuService;
import com.restaurant.service.impl.MenuServiceImpl;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class MenuPanel extends JPanel {
    private final MenuService menuService;
    private JTable itemTable;
    private DefaultTableModel itemTableModel;
    private JTable categoryTable;
    private DefaultTableModel categoryTableModel;
    private JComboBox<Category> comboCategoryFilter;

    public MenuPanel() {
        this.menuService = new MenuServiceImpl();
        setupUI();
        loadCategories();
        loadMenuItems();
    }

    private void setupUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));

        tabbedPane.addTab("Menu Items", createMenuItemsPanel());
        tabbedPane.addTab("Categories", createCategoriesPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createMenuItemsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);

        // Top Filter Bar
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topBar.setOpaque(false);

        comboCategoryFilter = new JComboBox<>();
        comboCategoryFilter.addItem(new Category(0, "All Categories"));
        comboCategoryFilter.setPreferredSize(new Dimension(200, 30));
        comboCategoryFilter.addActionListener(e -> filterMenuItems());

        JButton btnAdd = new JButton("Add Item");
        btnAdd.setBackground(new Color(46, 204, 113));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.addActionListener(e -> showMenuItemDialog(null));

        topBar.add(new JLabel("Category: "));
        topBar.add(comboCategoryFilter);
        topBar.add(Box.createRigidArea(new Dimension(20, 0)));
        topBar.add(btnAdd);

        panel.add(topBar, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Name", "Category", "Price", "Available", "Description"};
        itemTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 4) return Boolean.class;
                return super.getColumnClass(columnIndex);
            }
        };
        itemTable = new JTable(itemTableModel);
        itemTable.setRowHeight(30);
        
        panel.add(new JScrollPane(itemTable), BorderLayout.CENTER);

        // Actions
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);

        JButton btnEdit = new JButton("Edit Item");
        btnEdit.addActionListener(e -> handleEditItem());

        JButton btnDelete = new JButton("Delete Item");
        btnDelete.setBackground(new Color(231, 76, 60));
        btnDelete.setForeground(Color.WHITE);
        btnDelete.addActionListener(e -> handleDeleteItem());

        actions.add(btnEdit);
        actions.add(btnDelete);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createCategoriesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topBar.setOpaque(false);

        JButton btnAdd = new JButton("Add Category");
        btnAdd.setBackground(new Color(46, 204, 113));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.addActionListener(e -> showCategoryDialog(null));
        topBar.add(btnAdd);

        panel.add(topBar, BorderLayout.NORTH);

        String[] columns = {"ID", "Category Name", "Description"};
        categoryTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        categoryTable = new JTable(categoryTableModel);
        categoryTable.setRowHeight(30);

        panel.add(new JScrollPane(categoryTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);

        JButton btnEdit = new JButton("Edit Category");
        btnEdit.addActionListener(e -> handleEditCategory());

        JButton btnDelete = new JButton("Delete Category");
        btnDelete.setBackground(new Color(231, 76, 60));
        btnDelete.setForeground(Color.WHITE);
        btnDelete.addActionListener(e -> handleDeleteCategory());

        actions.add(btnEdit);
        actions.add(btnDelete);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    private void loadCategories() {
        categoryTableModel.setRowCount(0);
        comboCategoryFilter.removeAllItems();
        comboCategoryFilter.addItem(new Category(0, "All Categories"));
        
        List<Category> categories = menuService.getAllCategories();
        for (Category c : categories) {
            categoryTableModel.addRow(new Object[]{c.getId(), c.getName(), c.getDescription()});
            comboCategoryFilter.addItem(c);
        }
    }

    private void loadMenuItems() {
        itemTableModel.setRowCount(0);
        List<MenuItem> items = menuService.getAllMenuItems();
        for (MenuItem m : items) {
            itemTableModel.addRow(new Object[]{
                m.getId(), m.getName(), m.getCategoryName(), m.getPrice(), m.isAvailable(), m.getDescription()
            });
        }
    }

    private void filterMenuItems() {
        Category selected = (Category) comboCategoryFilter.getSelectedItem();
        if (selected == null) return;

        itemTableModel.setRowCount(0);
        List<MenuItem> items;
        if (selected.getId() == 0) {
            items = menuService.getAllMenuItems();
        } else {
            items = menuService.getMenuItemsByCategory(selected.getId());
        }

        for (MenuItem m : items) {
            itemTableModel.addRow(new Object[]{
                m.getId(), m.getName(), m.getCategoryName(), m.getPrice(), m.isAvailable(), m.getDescription()
            });
        }
    }

    private void handleEditItem() {
        int row = itemTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an item to edit.");
            return;
        }
        int id = (int) itemTable.getValueAt(row, 0);
        MenuItem item = menuService.getAllMenuItems().stream().filter(m -> m.getId() == id).findFirst().orElse(null);
        if (item != null) showMenuItemDialog(item);
    }

    private void handleDeleteItem() {
        int row = itemTable.getSelectedRow();
        if (row == -1) return;
        int id = (int) itemTable.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete this item?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            if (menuService.deleteMenuItem(id)) loadMenuItems();
        }
    }

    private void handleEditCategory() {
        int row = categoryTable.getSelectedRow();
        if (row == -1) return;
        int id = (int) categoryTable.getValueAt(row, 0);
        Category category = menuService.getAllCategories().stream().filter(c -> c.getId() == id).findFirst().orElse(null);
        if (category != null) showCategoryDialog(category);
    }

    private void handleDeleteCategory() {
        int row = categoryTable.getSelectedRow();
        if (row == -1) return;
        int id = (int) categoryTable.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete this category? Items in this category might be affected.", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            if (menuService.deleteCategory(id)) loadCategories();
        }
    }

    private void showMenuItemDialog(MenuItem item) {
        boolean isEdit = item != null;
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), isEdit ? "Edit Item" : "Add Item", true);
        dialog.setSize(400, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtName = new JTextField(isEdit ? item.getName() : "");
        JComboBox<Category> comboCategory = new JComboBox<>();
        List<Category> cats = menuService.getAllCategories();
        for (Category c : cats) {
            comboCategory.addItem(c);
            if (isEdit && c.getId() == item.getCategoryId()) comboCategory.setSelectedItem(c);
        }

        JTextField txtPrice = new JTextField(isEdit ? item.getPrice().toString() : "");
        JCheckBox chkAvailable = new JCheckBox("Available", isEdit ? item.isAvailable() : true);
        JTextArea txtDesc = new JTextArea(3, 20);
        txtDesc.setText(isEdit ? item.getDescription() : "");

        gbc.gridx = 0; gbc.gridy = 0; dialog.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; dialog.add(txtName, gbc);
        gbc.gridx = 0; gbc.gridy = 1; dialog.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1; dialog.add(comboCategory, gbc);
        gbc.gridx = 0; gbc.gridy = 2; dialog.add(new JLabel("Price:"), gbc);
        gbc.gridx = 1; dialog.add(txtPrice, gbc);
        gbc.gridx = 0; gbc.gridy = 3; dialog.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1; dialog.add(chkAvailable, gbc);
        gbc.gridx = 0; gbc.gridy = 4; dialog.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1; dialog.add(new JScrollPane(txtDesc), gbc);

        JButton btnSave = new JButton("Save");
        btnSave.addActionListener(e -> {
            try {
                MenuItem m = isEdit ? item : new MenuItem();
                m.setName(txtName.getText());
                m.setCategoryId(((Category) comboCategory.getSelectedItem()).getId());
                m.setPrice(new BigDecimal(txtPrice.getText()));
                m.setAvailable(chkAvailable.isSelected());
                m.setDescription(txtDesc.getText());

                if (isEdit ? menuService.updateMenuItem(m) : menuService.addMenuItem(m)) {
                    dialog.dispose();
                    loadMenuItems();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid input. Price must be numeric.");
            }
        });

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        dialog.add(btnSave, gbc);
        dialog.setVisible(true);
    }

    private void showCategoryDialog(Category category) {
        boolean isEdit = category != null;
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), isEdit ? "Edit Category" : "Add Category", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtName = new JTextField(isEdit ? category.getName() : "");
        JTextArea txtDesc = new JTextArea(3, 20);
        txtDesc.setText(isEdit ? category.getDescription() : "");

        gbc.gridx = 0; gbc.gridy = 0; dialog.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; dialog.add(txtName, gbc);
        gbc.gridx = 0; gbc.gridy = 1; dialog.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1; dialog.add(new JScrollPane(txtDesc), gbc);

        JButton btnSave = new JButton("Save");
        btnSave.addActionListener(e -> {
            Category c = isEdit ? category : new Category();
            c.setName(txtName.getText());
            c.setDescription(txtDesc.getText());
            if (isEdit ? menuService.updateCategory(c) : menuService.addCategory(c)) {
                dialog.dispose();
                loadCategories();
            }
        });

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        dialog.add(btnSave, gbc);
        dialog.setVisible(true);
    }
}
