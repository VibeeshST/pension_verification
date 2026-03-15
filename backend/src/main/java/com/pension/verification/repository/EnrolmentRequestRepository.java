package com.pension.verification.repository;

import com.pension.verification.entity.EnrolmentRequest;
import com.pension.verification.entity.RequestStatus;
import com.pension.verification.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EnrolmentRequestRepository extends JpaRepository<EnrolmentRequest, Long> {
    List<EnrolmentRequest> findByUserOrderByCreatedAtDesc(User user);
    List<EnrolmentRequest> findByStatusOrderByCreatedAtDesc(RequestStatus status);
}
