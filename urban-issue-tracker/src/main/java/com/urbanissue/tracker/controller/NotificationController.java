package com.urbanissue.tracker.controller;
 
import com.urbanissue.tracker.dto.response.ApiResponse;

import com.urbanissue.tracker.entity.Notification;

import com.urbanissue.tracker.service.impl.NotificationServiceImpl;

import com.urbanissue.tracker.util.SecurityUtils;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;
 
@RestController

@RequestMapping("/api/notifications")

public class NotificationController {
 
    private final NotificationServiceImpl notificationService;
 
    public NotificationController(NotificationServiceImpl notificationService) {

        this.notificationService = notificationService;

    }
 
    @GetMapping

    public ResponseEntity<ApiResponse<List<Notification>>> getAll() {

        return ResponseEntity.ok(ApiResponse.success("Notifications fetched",

            notificationService.getNotifications(SecurityUtils.getCurrentUserId())));

    }
 
    @GetMapping("/unread-count")

    public ResponseEntity<ApiResponse<Long>> unreadCount() {

        return ResponseEntity.ok(ApiResponse.success("Unread count",

            notificationService.getUnreadCount(SecurityUtils.getCurrentUserId())));

    }
 
    @PutMapping("/{id}/read")

    public ResponseEntity<ApiResponse<Void>> markRead(@PathVariable Long id) {

        notificationService.markAsRead(id);

        return ResponseEntity.ok(ApiResponse.success("Marked as read", null));

    }
 
    @PutMapping("/read-all")

    public ResponseEntity<ApiResponse<Void>> markAllRead() {

        notificationService.markAllAsRead(SecurityUtils.getCurrentUserId());

        return ResponseEntity.ok(ApiResponse.success("All marked as read", null));

    }

}
 