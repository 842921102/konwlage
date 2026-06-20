package com.ruoyi.kb.publish.mapper;
import java.util.List;
import com.ruoyi.kb.publish.domain.KbPublishRecord;
public interface KbPublishRecordMapper {
    KbPublishRecord selectKbPublishRecordById(Long id);
    List<KbPublishRecord> selectKbPublishRecordList(KbPublishRecord query);
    int insertKbPublishRecord(KbPublishRecord entity);
    int updateKbPublishRecord(KbPublishRecord entity);
    int deleteKbPublishRecordById(Long id);
    int deleteKbPublishRecordByIds(Long[] ids);
}
