package com.restaurant.dao;

import com.restaurant.model.MenuItem;
import java.util.List;
import java.util.Optional;

public interface MenuItemDAO {
    Optional<MenuItem> findById(int id);
    List<MenuItem> findAll();
    List<MenuItem> findByCategory(int categoryId);
    List<MenuItem> searchByName(String name);
    boolean save(MenuItem item);
    boolean update(MenuItem item);
    boolean delete(int id);
    boolean updateAvailability(int id, boolean isAvailable);
}
