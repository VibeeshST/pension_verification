package com.pension.verification.repository;

import com.pension.verification.entity.PensionRegisterFragment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PensionRegisterFragment1Repository extends JpaRepository<PensionRegisterFragment, Long> {
    List<PensionRegisterFragment> findByAadhaar(String aadhaar);
}
