package com.ruoyi.kb.ops.mapper;

import java.util.List;
import com.ruoyi.kb.ops.domain.KbUpgradeRecord;

public interface KbUpgradeRecordMapper {
    KbUpgradeRecord selectKbUpgradeRecordById(Long id);
    List<KbUpgradeRecord> selectKbUpgradeRecordList(KbUpgradeRecord query);
    int insertKbUpgradeRecord(KbUpgradeRecord entity);
    int updateKbUpgradeRecord(KbUpgradeRecord entity);
    int deleteKbUpgradeRecordById(Long id);
    int deleteKbUpgradeRecordByIds(Long[] ids);
}
