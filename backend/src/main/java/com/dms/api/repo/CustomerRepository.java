package com.dms.api.repo;

import com.dms.api.model.Customer;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    List<Customer> findByDealerId(Long dealerId);
    List<Customer> findByEmployeeId(Long employeeId);
}
