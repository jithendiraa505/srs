package com.example.rtrs.springapp.service;

import com.example.rtrs.springapp.dto.NotificationResponse;
import com.example.rtrs.springapp.exception.ResourceNotFoundException;
import com.example.rtrs.springapp.model.Notification;
import com.example.rtrs.springapp.model.User;
import com.example.rtrs.springapp.repository.NotificationRepository;
import com.example.rtrs.springapp.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(NotificationRepository notificationRepository,
                               UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    // Send a notification
    public void sendNotification(User user, String message) {
        Notification notification = Notification.builder()
                .user(user)
                .message(message)
                .isRead(false)
                .build();
        notificationRepository.save(notification);
    }

    // Get unread notifications for logged-in user
    public List<NotificationResponse> getUnreadNotifications() {
        User user = getCurrentUser();
        return notificationRepository.findByUserAndIsReadFalse(user).stream()
                .map(n -> new NotificationResponse(n.getId(), n.getMessage(), n.isRead()))
                .collect(Collectors.toList());
    }

    // Mark a single notification as read
    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + notificationId));
        notification.setRead(true);
        notificationRepository.save(notification);
    }

    // Mark ALL notifications for current user as read
    public void markAllAsRead() {
        User user = getCurrentUser();
        List<Notification> notifications = notificationRepository.findByUserAndIsReadFalse(user);

        if (notifications.isEmpty()) {
            throw new ResourceNotFoundException("No unread notifications found for user: " + user.getEmail());
        }

        notifications.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(notifications);
    }
}
