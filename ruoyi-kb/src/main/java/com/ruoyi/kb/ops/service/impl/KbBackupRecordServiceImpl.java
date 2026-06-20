package com.ruoyi.kb.ops.service.impl;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.kb.ops.domain.KbBackupRecord;
import com.ruoyi.kb.ops.mapper.KbBackupRecordMapper;
import com.ruoyi.kb.ops.service.IKbBackupRecordService;
@Service
public class KbBackupRecordServiceImpl implements IKbBackupRecordService {
    @Autowired private KbBackupRecordMapper kbBackupRecordMapper;
    public KbBackupRecord selectKbBackupRecordById(Long id) { return kbBackupRecordMapper.selectKbBackupRecordById(id); }
    public List<KbBackupRecord> selectKbBackupRecordList(KbBackupRecord q) { return kbBackupRecordMapper.selectKbBackupRecordList(q); }
    public int insertKbBackupRecord(KbBackupRecord e) { return kbBackupRecordMapper.insertKbBackupRecord(e); }
    public int updateKbBackupRecord(KbBackupRecord e) { return kbBackupRecordMapper.updateKbBackupRecord(e); }
    public int deleteKbBackupRecordByIds(Long[] ids) { return kbBackupRecordMapper.deleteKbBackupRecordByIds(ids); }
}
