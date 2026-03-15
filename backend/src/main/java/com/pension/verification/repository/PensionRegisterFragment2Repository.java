package com.pension.verification.repository;

import com.pension.verification.entity.PensionRegisterFragment2;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PensionRegisterFragment2Repository extends JpaRepository<PensionRegisterFragment2, Long> {
    List<PensionRegisterFragment2> findByAadhaar(String aadhaar);
}
