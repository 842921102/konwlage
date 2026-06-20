package com.ruoyi.kb.publish.service.impl;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.kb.publish.domain.KbPublishRecord;
import com.ruoyi.kb.publish.mapper.KbPublishRecordMapper;
import com.ruoyi.kb.publish.service.IKbPublishRecordService;
@Service
public class KbPublishRecordServiceImpl implements IKbPublishRecordService {
    @Autowired private KbPublishRecordMapper kbPublishRecordMapper;
    public KbPublishRecord selectKbPublishRecordById(Long id) { return kbPublishRecordMapper.selectKbPublishRecordById(id); }
    public List<KbPublishRecord> selectKbPublishRecordList(KbPublishRecord q) { return kbPublishRecordMapper.selectKbPublishRecordList(q); }
    public int insertKbPublishRecord(KbPublishRecord e) { return kbPublishRecordMapper.insertKbPublishRecord(e); }
    public int updateKbPublishRecord(KbPublishRecord e) { return kbPublishRecordMapper.updateKbPublishRecord(e); }
    public int deleteKbPublishRecordByIds(Long[] ids) { return kbPublishRecordMapper.deleteKbPublishRecordByIds(ids); }
}
