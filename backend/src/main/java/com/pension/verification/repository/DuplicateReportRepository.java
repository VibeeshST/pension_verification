package com.pension.verification.repository;

import com.pension.verification.entity.DuplicateReport;
import com.pension.verification.entity.DuplicateReportStatus;
import com.pension.verification.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DuplicateReportRepository extends JpaRepository<DuplicateReport, Long> {
    List<DuplicateReport> findByUserOrderByCreatedAtDesc(User user);
    List<DuplicateReport> findByStatusOrderByCreatedAtDesc(DuplicateReportStatus status);
}
