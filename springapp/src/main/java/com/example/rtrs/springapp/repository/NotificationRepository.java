package com.example.rtrs.springapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.rtrs.springapp.model.Notification;
import com.example.rtrs.springapp.model.User;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserAndIsReadFalse(User user);
}
