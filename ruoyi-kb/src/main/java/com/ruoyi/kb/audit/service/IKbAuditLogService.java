package com.ruoyi.kb.audit.service;
import java.util.List;
import com.ruoyi.kb.audit.domain.KbAuditLog;
public interface IKbAuditLogService {
    KbAuditLog selectKbAuditLogById(Long id);
    List<KbAuditLog> selectKbAuditLogList(KbAuditLog query);
    int insertKbAuditLog(KbAuditLog entity);
    int updateKbAuditLog(KbAuditLog entity);
    int deleteKbAuditLogByIds(Long[] ids);
}
