package com.ruoyi.kb.publish.service;
import java.util.List;
import com.ruoyi.kb.publish.domain.KbPublishRecord;
public interface IKbPublishRecordService {
    KbPublishRecord selectKbPublishRecordById(Long id);
    List<KbPublishRecord> selectKbPublishRecordList(KbPublishRecord query);
    int insertKbPublishRecord(KbPublishRecord entity);
    int updateKbPublishRecord(KbPublishRecord entity);
    int deleteKbPublishRecordByIds(Long[] ids);
}
