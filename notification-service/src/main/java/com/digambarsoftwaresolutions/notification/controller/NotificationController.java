package com.digambarsoftwaresolutions.notification.controller;

import com.digambarsoftwaresolutions.notification.entity.Notification;
import com.digambarsoftwaresolutions.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Notification>> getUserNotifications(@PathVariable Long userId) {
        return ResponseEntity.ok(notificationService.getUserNotifications(userId));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/admin/send")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Notification> sendNotification(@RequestBody Map<String, Object> payload) {
        System.out.println("Received notification request: " + payload);
        try {
            Object userIdObj = payload.get("userId");
            Long userId = null;
            if (userIdObj != null && !userIdObj.toString().isEmpty() && !userIdObj.toString().equals("null")) {
                userId = Long.valueOf(userIdObj.toString());
            }
            
            String title = payload.get("title") != null ? payload.get("title").toString() : "System Notification";
            String message = payload.get("message") != null ? payload.get("message").toString() : "";
            
            if (userId == null) {
                System.out.println("Broadcasting notification: " + title);
                return ResponseEntity.ok(notificationService.broadcast(title, message));
            } else {
                System.out.println("Sending notification to user " + userId + ": " + title);
                return ResponseEntity.ok(notificationService.sendNotification(userId, title, message));
            }
        } catch (Exception e) {
            System.err.println("Error sending notification: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }
    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Notification>> getAllNotifications() {
        return ResponseEntity.ok(notificationService.getAllNotifications());
    }
}
