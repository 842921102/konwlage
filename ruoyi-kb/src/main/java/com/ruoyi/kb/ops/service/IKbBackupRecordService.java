package com.ruoyi.kb.ops.service;
import java.util.List;
import com.ruoyi.kb.ops.domain.KbBackupRecord;
public interface IKbBackupRecordService {
    KbBackupRecord selectKbBackupRecordById(Long id);
    List<KbBackupRecord> selectKbBackupRecordList(KbBackupRecord query);
    int insertKbBackupRecord(KbBackupRecord entity);
    int updateKbBackupRecord(KbBackupRecord entity);
    int deleteKbBackupRecordByIds(Long[] ids);
}
