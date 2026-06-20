package com.ruoyi.kb.qa.service.impl;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.kb.qa.domain.KbChatMessage;
import com.ruoyi.kb.qa.mapper.KbChatMessageMapper;
import com.ruoyi.kb.qa.service.IKbChatMessageService;
@Service
public class KbChatMessageServiceImpl implements IKbChatMessageService {
    @Autowired private KbChatMessageMapper kbChatMessageMapper;
    public KbChatMessage selectKbChatMessageById(Long id) { return kbChatMessageMapper.selectKbChatMessageById(id); }
    public List<KbChatMessage> selectKbChatMessageList(KbChatMessage q) { return kbChatMessageMapper.selectKbChatMessageList(q); }
    public int insertKbChatMessage(KbChatMessage e) { return kbChatMessageMapper.insertKbChatMessage(e); }
    public int updateKbChatMessage(KbChatMessage e) { return kbChatMessageMapper.updateKbChatMessage(e); }
    public int deleteKbChatMessageByIds(Long[] ids) { return kbChatMessageMapper.deleteKbChatMessageByIds(ids); }
}
