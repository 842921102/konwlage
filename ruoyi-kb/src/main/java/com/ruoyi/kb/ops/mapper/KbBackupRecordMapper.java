package com.ruoyi.kb.ops.mapper;
import java.util.List;
import com.ruoyi.kb.ops.domain.KbBackupRecord;
public interface KbBackupRecordMapper {
    KbBackupRecord selectKbBackupRecordById(Long id);
    List<KbBackupRecord> selectKbBackupRecordList(KbBackupRecord query);
    int insertKbBackupRecord(KbBackupRecord entity);
    int updateKbBackupRecord(KbBackupRecord entity);
    int deleteKbBackupRecordById(Long id);
    int deleteKbBackupRecordByIds(Long[] ids);
}
