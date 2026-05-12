package com.digambarsoftwaresolutions.notification.service;

import com.digambarsoftwaresolutions.notification.entity.Notification;
import com.digambarsoftwaresolutions.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository notificationRepository;

    public Notification sendNotification(Long userId, String title, String message) {
        Notification notification = Notification.builder()
                .userId(userId)
                .title(title)
                .message(message)
                .isRead(false)
                .build();
        return notificationRepository.save(notification);
    }

    public Notification broadcast(String title, String message) {
        Notification notification = Notification.builder()
                .userId(null)
                .title(title)
                .message(message)
                .isRead(false)
                .build();
        return notificationRepository.save(notification);
    }

    public List<Notification> getUserNotifications(Long userId) {
        List<Notification> personal = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
        List<Notification> global = notificationRepository.findByUserIdIsNullOrderByCreatedAtDesc();
        List<Notification> all = new ArrayList<>();
        all.addAll(personal);
        all.addAll(global);
        all.sort((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()));
        return all;
    }

    public void markAsRead(Long id) {
        notificationRepository.findById(id).ifPresent(n -> {
            n.setRead(true);
            notificationRepository.save(n);
        });
    }
    public List<Notification> getAllNotifications() {
        return notificationRepository.findAllByOrderByCreatedAtDesc();
    }
}
