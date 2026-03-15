package com.dms.api.repo;

import com.dms.api.model.Lead;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeadRepository extends JpaRepository<Lead, Long> {
    List<Lead> findByDealerId(Long dealerId);
    List<Lead> findByEmployeeId(Long employeeId);
}
