package com.eshoppingzone.notification.controller;

import com.eshoppingzone.notification.dto.ApiResponse;
import com.eshoppingzone.notification.dto.NotificationRequest;
import com.eshoppingzone.notification.dto.NotificationResponse;
import com.eshoppingzone.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "In-app notification inbox")
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping
    @Operation(summary = "Create a notification manually (system and admin use)")
    public ResponseEntity<ApiResponse<NotificationResponse>> create(@Valid @RequestBody NotificationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Notification created", notificationService.create(request)));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "List notifications of a user, newest first")
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> forUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "false") boolean unreadOnly) {
        return ResponseEntity.ok(ApiResponse.ok(notificationService.getForUser(userId, unreadOnly)));
    }

    @GetMapping("/user/{userId}/unread-count")
    @Operation(summary = "Number of unread notifications of a user")
    public ResponseEntity<ApiResponse<Long>> unreadCount(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.ok(notificationService.countUnread(userId)));
    }

    @PutMapping("/{notificationId}/read")
    @Operation(summary = "Mark one notification as read")
    public ResponseEntity<ApiResponse<NotificationResponse>> markRead(@PathVariable Long notificationId) {
        return ResponseEntity.ok(ApiResponse.ok("Marked as read", notificationService.markRead(notificationId)));
    }

    @PutMapping("/user/{userId}/read-all")
    @Operation(summary = "Mark every notification of a user as read")
    public ResponseEntity<ApiResponse<Integer>> markAllRead(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.ok("All notifications marked as read", notificationService.markAllRead(userId)));
    }

    @DeleteMapping("/{notificationId}")
    @Operation(summary = "Delete a notification")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long notificationId) {
        notificationService.delete(notificationId);
        return ResponseEntity.ok(ApiResponse.ok("Notification deleted", null));
    }
}
