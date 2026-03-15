package com.pension.verification.repository;

import com.pension.verification.entity.CitizenProfile;
import com.pension.verification.entity.EligibilityResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EligibilityResultRepository extends JpaRepository<EligibilityResult, Long> {
    List<EligibilityResult> findByCitizenProfileOrderByCheckedAtDesc(CitizenProfile profile);
    void deleteByCitizenProfile(CitizenProfile profile);
}
