package com.pension.verification.repository;

import com.pension.verification.entity.Query;
import com.pension.verification.entity.QueryStatus;
import com.pension.verification.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QueryRepository extends JpaRepository<Query, Long> {
    List<Query> findByUserOrderByCreatedAtDesc(User user);
    List<Query> findByStatusOrderByCreatedAtDesc(QueryStatus status);
    List<Query> findByAssignedOfficialOrderByCreatedAtDesc(User official);
}
