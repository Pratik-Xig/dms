package com.dms.api.repo;

import com.dms.api.model.TestDrive;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TestDriveRepository extends JpaRepository<TestDrive, Long> {
    List<TestDrive> findByEmployeeId(Long employeeId);
    List<TestDrive> findByCustomerId(Long customerId);
}
