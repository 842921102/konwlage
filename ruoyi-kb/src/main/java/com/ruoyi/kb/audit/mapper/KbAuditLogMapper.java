package com.ruoyi.kb.audit.mapper;
import java.util.List;
import com.ruoyi.kb.audit.domain.KbAuditLog;
public interface KbAuditLogMapper {
    KbAuditLog selectKbAuditLogById(Long id);
    List<KbAuditLog> selectKbAuditLogList(KbAuditLog query);
    int insertKbAuditLog(KbAuditLog entity);
    int updateKbAuditLog(KbAuditLog entity);
    int deleteKbAuditLogById(Long id);
    int deleteKbAuditLogByIds(Long[] ids);
}
