package com.restaurant.service.impl;

import com.restaurant.dao.CategoryDAO;
import com.restaurant.dao.MenuItemDAO;
import com.restaurant.dao.impl.CategoryDAOImpl;
import com.restaurant.dao.impl.MenuItemDAOImpl;
import com.restaurant.model.Category;
import com.restaurant.model.MenuItem;
import com.restaurant.service.MenuService;

import java.util.List;

public class MenuServiceImpl implements MenuService {
    private final CategoryDAO categoryDAO;
    private final MenuItemDAO menuItemDAO;

    public MenuServiceImpl() {
        this.categoryDAO = new CategoryDAOImpl();
        this.menuItemDAO = new MenuItemDAOImpl();
    }

    @Override
    public List<Category> getAllCategories() {
        return categoryDAO.findAll();
    }

    @Override
    public boolean addCategory(Category category) {
        return categoryDAO.save(category);
    }

    @Override
    public boolean updateCategory(Category category) {
        return categoryDAO.update(category);
    }

    @Override
    public boolean deleteCategory(int id) {
        return categoryDAO.delete(id);
    }

    @Override
    public List<MenuItem> getAllMenuItems() {
        return menuItemDAO.findAll();
    }

    @Override
    public List<MenuItem> getMenuItemsByCategory(int categoryId) {
        return menuItemDAO.findByCategory(categoryId);
    }

    @Override
    public List<MenuItem> searchMenuItems(String name) {
        return menuItemDAO.searchByName(name);
    }

    @Override
    public boolean addMenuItem(MenuItem item) {
        return menuItemDAO.save(item);
    }

    @Override
    public boolean updateMenuItem(MenuItem item) {
        return menuItemDAO.update(item);
    }

    @Override
    public boolean deleteMenuItem(int id) {
        return menuItemDAO.delete(id);
    }

    @Override
    public boolean toggleMenuItemAvailability(int id, boolean isAvailable) {
        return menuItemDAO.updateAvailability(id, isAvailable);
    }
}
