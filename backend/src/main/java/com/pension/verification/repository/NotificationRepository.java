package com.pension.verification.repository;

import com.pension.verification.entity.Notification;
import com.pension.verification.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserOrderByCreatedAtDesc(User user);
    long countByUserAndReadAtIsNull(User user);
}
