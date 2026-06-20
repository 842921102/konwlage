package com.ruoyi.kb.audit.service;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.common.utils.ip.IpUtils;
import com.ruoyi.kb.audit.domain.KbAuditLog;
import com.ruoyi.kb.audit.mapper.KbAuditLogMapper;

@Service
public class KbAuditService {
    @Autowired
    private KbAuditLogMapper auditLogMapper;

    public void logDocumentAccess(String logType, Long documentId, String documentName,
                                  Long userId, String userName, Long deptId, HttpServletRequest request) {
        KbAuditLog log = new KbAuditLog();
        log.setLogType(logType);
        log.setBusinessId(documentId);
        log.setBusinessName(documentName);
        log.setUserId(userId);
        log.setUserName(userName);
        log.setDeptId(deptId);
        log.setOperation(logType);
        HttpServletRequest req = request != null ? request : ServletUtils.getRequest();
        if (req != null) {
            log.setIpaddr(IpUtils.getIpAddr(req));
            log.setUserAgent(req.getHeader("User-Agent"));
        }
        log.setCreateBy(userName);
        auditLogMapper.insertKbAuditLog(log);
    }

    public void logPermissionChange(String targetType, Long businessId, String businessName,
                                    Long userId, String userName, String beforeSummary, String afterSummary) {
        KbAuditLog log = new KbAuditLog();
        log.setLogType("permission_change");
        log.setBusinessId(businessId);
        log.setBusinessName(businessName);
        log.setUserId(userId);
        log.setUserName(userName);
        log.setOperation(targetType + " permission: " + beforeSummary + " -> " + afterSummary);
        log.setRemark("before=" + beforeSummary + ";after=" + afterSummary);
        try {
            log.setDeptId(com.ruoyi.common.utils.SecurityUtils.getDeptId());
        } catch (Exception ignored) {
        }
        HttpServletRequest req = ServletUtils.getRequest();
        if (req != null) {
            log.setIpaddr(IpUtils.getIpAddr(req));
            log.setUserAgent(req.getHeader("User-Agent"));
        }
        log.setCreateBy(userName);
        auditLogMapper.insertKbAuditLog(log);
    }

    public void logSocialAuth(String logType, String provider, Long userId, String userName, String detail) {
        KbAuditLog log = new KbAuditLog();
        log.setLogType(logType);
        log.setBusinessName(provider);
        log.setUserId(userId);
        log.setUserName(userName);
        log.setOperation(detail);
        try {
            log.setDeptId(com.ruoyi.common.utils.SecurityUtils.getDeptId());
        } catch (Exception ignored) {
        }
        HttpServletRequest req = ServletUtils.getRequest();
        if (req != null) {
            log.setIpaddr(IpUtils.getIpAddr(req));
            log.setUserAgent(req.getHeader("User-Agent"));
        }
        log.setCreateBy(userName);
        auditLogMapper.insertKbAuditLog(log);
    }
}
