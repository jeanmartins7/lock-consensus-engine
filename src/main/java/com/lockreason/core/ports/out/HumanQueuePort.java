package com.lockreason.core.ports.out;

import com.lockreason.core.domain.AuditLog;

public interface HumanQueuePort {
    void sendToHumanReview(AuditLog auditLog);
}
