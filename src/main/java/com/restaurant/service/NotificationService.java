package com.restaurant.service;

import com.restaurant.model.Notification;
import java.util.List;

public interface NotificationService {
    void checkAndGenerateNotifications();
    List<Notification> getUnreadNotifications();
    boolean markAsRead(int id);
}
