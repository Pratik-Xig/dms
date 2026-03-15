package com.dms.api.service;

import com.dms.api.model.ActivityLog;
import com.dms.api.repo.ActivityLogRepository;
import org.springframework.stereotype.Service;

@Service
public class AuditService {
    private final ActivityLogRepository activityLogRepository;

    public AuditService(ActivityLogRepository activityLogRepository) {
        this.activityLogRepository = activityLogRepository;
    }

    public void log(Long userId, String action, String entityType, String entityId, String metadata) {
        ActivityLog log = new ActivityLog();
        log.setUserId(userId);
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setMetadata(metadata);
        activityLogRepository.save(log);
    }
}
