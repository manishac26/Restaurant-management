package com.restaurant.dao;

import com.restaurant.model.Notification;
import java.util.List;

public interface NotificationDAO {
    boolean save(Notification notification);
    List<Notification> findAllUnread();
    boolean markAsRead(int id);
    void deleteOldNotifications(int days);
}
