package com.eshoppingzone.notification.service.impl;

import com.eshoppingzone.notification.dto.NotificationRequest;
import com.eshoppingzone.notification.dto.NotificationResponse;
import com.eshoppingzone.notification.entity.Notification;
import com.eshoppingzone.notification.entity.NotificationType;
import com.eshoppingzone.notification.exception.InvalidRequestException;
import com.eshoppingzone.notification.exception.ResourceNotFoundException;
import com.eshoppingzone.notification.repository.NotificationRepository;
import com.eshoppingzone.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository repository;

    @Override
    @Transactional
    public NotificationResponse create(NotificationRequest request) {
        Notification saved = repository.save(Notification.builder()
                .userId(request.getUserId())
                .type(parseType(request.getType()))
                .title(request.getTitle().trim())
                .message(request.getMessage().trim())
                .referenceId(request.getReferenceId())
                .link(request.getLink())
                .build());
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> getForUser(Long userId, boolean unreadOnly) {
        List<Notification> items = unreadOnly
                ? repository.findByUserIdAndReadFalseOrderByCreatedAtDesc(userId)
                : repository.findByUserIdOrderByCreatedAtDesc(userId);
        return items.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long countUnread(Long userId) {
        return repository.countByUserIdAndReadFalse(userId);
    }

    @Override
    @Transactional
    public NotificationResponse markRead(Long notificationId) {
        Notification n = find(notificationId);
        n.setRead(true);
        return toResponse(repository.save(n));
    }

    @Override
    @Transactional
    public int markAllRead(Long userId) {
        return repository.markAllRead(userId);
    }

    @Override
    @Transactional
    public void delete(Long notificationId) {
        repository.delete(find(notificationId));
    }

    private Notification find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification #" + id + " not found"));
    }

    private NotificationType parseType(String value) {
        if (value == null || value.isBlank()) {
            return NotificationType.SYSTEM;
        }
        try {
            return NotificationType.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new InvalidRequestException("Unknown notification type: " + value);
        }
    }

    private NotificationResponse toResponse(Notification n) {
        return NotificationResponse.builder()
                .notificationId(n.getNotificationId())
                .userId(n.getUserId())
                .type(n.getType().name())
                .title(n.getTitle())
                .message(n.getMessage())
                .referenceId(n.getReferenceId())
                .link(n.getLink())
                .read(n.isRead())
                .createdAt(n.getCreatedAt())
                .build();
    }
}
