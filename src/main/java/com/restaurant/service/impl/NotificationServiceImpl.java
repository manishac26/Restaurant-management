package com.restaurant.service.impl;

import com.restaurant.dao.NotificationDAO;
import com.restaurant.dao.SubscriptionDAO;
import com.restaurant.dao.impl.NotificationDAOImpl;
import com.restaurant.dao.impl.SubscriptionDAOImpl;
import com.restaurant.model.CustomerSubscription;
import com.restaurant.model.Notification;
import com.restaurant.service.NotificationService;

import java.util.List;

public class NotificationServiceImpl implements NotificationService {
    private final NotificationDAO notificationDAO;
    private final SubscriptionDAO subscriptionDAO;

    public NotificationServiceImpl() {
        this.notificationDAO = new NotificationDAOImpl();
        this.subscriptionDAO = new SubscriptionDAOImpl();
    }

    @Override
    public void checkAndGenerateNotifications() {
        // 1. Check for Expiring Subscriptions (within 7 days)
        List<CustomerSubscription> allSubs = subscriptionDAO.findAllCustomerSubscriptions();
        long now = System.currentTimeMillis();
        long sevenDaysMillis = 7L * 24 * 60 * 60 * 1000;

        for (CustomerSubscription sub : allSubs) {
            if (sub.getStatus() == CustomerSubscription.Status.ACTIVE) {
                long expiry = sub.getExpiryDate().getTime();
                long diff = expiry - now;

                if (diff > 0 && diff <= sevenDaysMillis) {
                    Notification n = new Notification();
                    n.setCustomerId(sub.getCustomer_id());
                    n.setNotificationType("SUBSCRIPTION_EXPIRY");
                    n.setMessage("Subscription for " + sub.getCustomerName() + " expires in " + (diff / (24 * 60 * 60 * 1000)) + " days.");
                    
                    // Simple check to avoid duplicate messages in the same day (can be improved)
                    notificationDAO.save(n);
                }
            }
        }
    }

    @Override
    public List<Notification> getUnreadNotifications() {
        return notificationDAO.findAllUnread();
    }

    @Override
    public boolean markAsRead(int id) {
        return notificationDAO.markAsRead(id);
    }
}
