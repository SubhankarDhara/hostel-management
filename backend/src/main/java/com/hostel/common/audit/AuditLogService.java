package com.hostel.common.audit;

import com.hostel.security.SecurityContextUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(Long hostelId, String module, String action, String entityType, Long entityId, String summary) {
        AuditLog entry = AuditLog.builder()
                .hostelId(hostelId)
                .userId(SecurityContextUtils.getCurrentUserIdOrNull())
                .username(SecurityContextUtils.getCurrentUsernameOrNull())
                .module(module)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .summary(summary)
                .createdAt(Instant.now())
                .build();
        auditLogRepository.save(entry);
    }
}
