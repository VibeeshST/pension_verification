package com.pension.verification.service;

import com.pension.verification.entity.Notification;
import com.pension.verification.entity.NotificationType;
import com.pension.verification.entity.User;
import com.pension.verification.repository.NotificationRepository;
import com.pension.verification.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Transactional
    public void notifyApproval(Long userId, Long requestId, String schemeName) {
        save(userId, NotificationType.APPROVAL, requestId, "Your enrolment request for " + schemeName + " has been approved.");
    }

    @Transactional
    public void notifyRejection(Long userId, Long requestId, String schemeName, String reason) {
        save(userId, NotificationType.REJECTION, requestId, "Your enrolment request for " + schemeName + " was rejected." + (reason != null ? " Reason: " + reason : ""));
    }

    @Transactional
    public void notifyDuplicate(Long userId, Long duplicateReportId, String schemeName) {
        save(userId, NotificationType.DUPLICATE_NOTIFICATION, duplicateReportId, "Possible duplicate enrolment detected for " + schemeName + ". Please respond.");
    }

    @Transactional
    public void notifyQueryResponse(Long userId, Long queryId, String message) {
        save(userId, NotificationType.QUERY_RESPONSE, queryId, message);
    }

    private void save(Long userId, NotificationType type, Long referenceId, String message) {
        User user = userRepository.findById(userId).orElseThrow();
        Notification n = Notification.builder()
                .user(user)
                .type(type)
                .referenceId(referenceId)
                .message(message)
                .build();
        notificationRepository.save(n);
    }

    public List<NotificationDto> listByUser(Long userId) {
        User user = userRepository.findById(userId).orElseThrow();
        return notificationRepository.findByUserOrderByCreatedAtDesc(user).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public void markRead(Long notificationId, Long userId) {
        Notification n = notificationRepository.findById(notificationId).orElseThrow();
        if (!n.getUser().getId().equals(userId)) throw new IllegalArgumentException("Not your notification");
        n.setReadAt(java.time.Instant.now());
        notificationRepository.save(n);
    }

    public long countUnread(Long userId) {
        User user = userRepository.findById(userId).orElseThrow();
        return notificationRepository.countByUserAndReadAtIsNull(user);
    }

    private NotificationDto toDto(Notification n) {
        return NotificationDto.builder()
                .id(n.getId())
                .type(n.getType().name())
                .referenceId(n.getReferenceId())
                .message(n.getMessage())
                .readAt(n.getReadAt())
                .createdAt(n.getCreatedAt())
                .build();
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class NotificationDto {
        private Long id;
        private String type;
        private Long referenceId;
        private String message;
        private java.time.Instant readAt;
        private java.time.Instant createdAt;
    }
}
