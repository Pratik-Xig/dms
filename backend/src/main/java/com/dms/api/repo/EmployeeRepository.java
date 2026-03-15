package com.dms.api.repo;

import com.dms.api.model.Employee;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    List<Employee> findByDealerId(Long dealerId);
    Optional<Employee> findByEmail(String email);
}
