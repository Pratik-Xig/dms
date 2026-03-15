package com.dms.api.repo;

import com.dms.api.model.ExchangeRecord;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExchangeRecordRepository extends JpaRepository<ExchangeRecord, Long> {
    List<ExchangeRecord> findByCustomerId(Long customerId);
}
