package com.ruoyi.kb.qa.service.impl;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.kb.qa.domain.KbChatReference;
import com.ruoyi.kb.qa.mapper.KbChatReferenceMapper;
import com.ruoyi.kb.qa.service.IKbChatReferenceService;
@Service
public class KbChatReferenceServiceImpl implements IKbChatReferenceService {
    @Autowired private KbChatReferenceMapper kbChatReferenceMapper;
    public KbChatReference selectKbChatReferenceById(Long id) { return kbChatReferenceMapper.selectKbChatReferenceById(id); }
    public List<KbChatReference> selectKbChatReferenceList(KbChatReference q) { return kbChatReferenceMapper.selectKbChatReferenceList(q); }
    public int insertKbChatReference(KbChatReference e) { return kbChatReferenceMapper.insertKbChatReference(e); }
    public int updateKbChatReference(KbChatReference e) { return kbChatReferenceMapper.updateKbChatReference(e); }
    public int deleteKbChatReferenceByIds(Long[] ids) { return kbChatReferenceMapper.deleteKbChatReferenceByIds(ids); }
}
