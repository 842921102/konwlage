package com.ruoyi.kb.audit.service.impl;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.kb.audit.domain.KbAuditLog;
import com.ruoyi.kb.audit.mapper.KbAuditLogMapper;
import com.ruoyi.kb.audit.service.IKbAuditLogService;
@Service
public class KbAuditLogServiceImpl implements IKbAuditLogService {
    @Autowired private KbAuditLogMapper kbAuditLogMapper;
    public KbAuditLog selectKbAuditLogById(Long id) { return kbAuditLogMapper.selectKbAuditLogById(id); }
    public List<KbAuditLog> selectKbAuditLogList(KbAuditLog q) { return kbAuditLogMapper.selectKbAuditLogList(q); }
    public int insertKbAuditLog(KbAuditLog e) { return kbAuditLogMapper.insertKbAuditLog(e); }
    public int updateKbAuditLog(KbAuditLog e) { return kbAuditLogMapper.updateKbAuditLog(e); }
    public int deleteKbAuditLogByIds(Long[] ids) { return kbAuditLogMapper.deleteKbAuditLogByIds(ids); }
}
