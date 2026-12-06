package com.eshoppingzone.notification.service;

import com.eshoppingzone.notification.dto.NotificationRequest;
import com.eshoppingzone.notification.dto.NotificationResponse;

import java.util.List;

public interface NotificationService {

    NotificationResponse create(NotificationRequest request);

    List<NotificationResponse> getForUser(Long userId, boolean unreadOnly);

    long countUnread(Long userId);

    NotificationResponse markRead(Long notificationId);

    int markAllRead(Long userId);

    void delete(Long notificationId);
}
