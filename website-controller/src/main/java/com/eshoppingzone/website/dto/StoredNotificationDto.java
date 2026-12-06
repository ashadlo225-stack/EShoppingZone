package com.eshoppingzone.website.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** A notification as stored by notification-service. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StoredNotificationDto {
    private Long notificationId;
    private Long userId;
    private String type;
    private String title;
    private String message;
    private Long referenceId;
    private String link;
    private boolean read;
    private LocalDateTime createdAt;
}
