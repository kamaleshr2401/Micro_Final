package com.urbanissue.tracker.service.impl;
 
import com.urbanissue.tracker.entity.Notification;

import com.urbanissue.tracker.entity.User;

import com.urbanissue.tracker.exception.ResourceNotFoundException;

import com.urbanissue.tracker.repository.NotificationRepository;

import com.urbanissue.tracker.repository.UserRepository;

import org.springframework.stereotype.Service;

import java.util.List;
 
@Service

public class NotificationServiceImpl {
 
    private final NotificationRepository notificationRepository;

    private final UserRepository userRepository;
 
    public NotificationServiceImpl(NotificationRepository notificationRepository,

                                    UserRepository userRepository) {

        this.notificationRepository = notificationRepository;

        this.userRepository = userRepository;

    }
 
    public void createNotification(Long userId, String message, Long issueId) {

        User user = userRepository.findById(userId)

            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Notification notification = Notification.builder()

            .user(user)

            .message(message)

            .issueId(issueId)

            .isRead(false)

            .build();

        notificationRepository.save(notification);

    }
 
    public List<Notification> getNotifications(Long userId) {

        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);

    }
 
    public long getUnreadCount(Long userId) {

        return notificationRepository.countByUserIdAndIsReadFalse(userId);

    }
 
    public void markAsRead(Long notificationId) {

        Notification n = notificationRepository.findById(notificationId)

            .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));

        n.setIsRead(true);

        notificationRepository.save(n);

    }
 
    public void markAllAsRead(Long userId) {

        List<Notification> list = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);

        list.forEach(n -> n.setIsRead(true));

        notificationRepository.saveAll(list);

    }

}
 