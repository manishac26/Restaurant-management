package com.restaurant.service;

import com.restaurant.model.Category;
import com.restaurant.model.MenuItem;
import java.util.List;

public interface MenuService {
    // Category Methods
    List<Category> getAllCategories();
    boolean addCategory(Category category);
    boolean updateCategory(Category category);
    boolean deleteCategory(int id);

    // MenuItem Methods
    List<MenuItem> getAllMenuItems();
    List<MenuItem> getMenuItemsByCategory(int categoryId);
    List<MenuItem> searchMenuItems(String name);
    boolean addMenuItem(MenuItem item);
    boolean updateMenuItem(MenuItem item);
    boolean deleteMenuItem(int id);
    boolean toggleMenuItemAvailability(int id, boolean isAvailable);
}
