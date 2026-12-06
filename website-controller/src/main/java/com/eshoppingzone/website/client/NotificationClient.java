package com.eshoppingzone.website.client;

import com.eshoppingzone.website.dto.ApiResponse;
import com.eshoppingzone.website.dto.StoredNotificationDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "notification-client", url = "${services.notification-service.url:http://localhost:8086}")
public interface NotificationClient {

    @GetMapping("/api/notifications/user/{userId}")
    ApiResponse<List<StoredNotificationDto>> getForUser(@PathVariable("userId") Long userId,
                                                        @RequestParam(value = "unreadOnly", defaultValue = "false") boolean unreadOnly);

    @GetMapping("/api/notifications/user/{userId}/unread-count")
    ApiResponse<Long> getUnreadCount(@PathVariable("userId") Long userId);

    @PutMapping("/api/notifications/{notificationId}/read")
    ApiResponse<StoredNotificationDto> markRead(@PathVariable("notificationId") Long notificationId);

    @PutMapping("/api/notifications/user/{userId}/read-all")
    ApiResponse<Integer> markAllRead(@PathVariable("userId") Long userId);
}
