package com.dms.api.repo;

import com.dms.api.model.DiscountRule;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiscountRuleRepository extends JpaRepository<DiscountRule, Long> {
    List<DiscountRule> findByDealerId(Long dealerId);
}
