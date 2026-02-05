package com.lockreason.core.ports.out;

import com.lockreason.core.domain.AuditLog;

public interface AuditPort {
    void save(AuditLog auditLog);
}
