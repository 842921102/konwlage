package com.ruoyi.kb.qa.service.impl;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.kb.qa.domain.KbChatSession;
import com.ruoyi.kb.qa.mapper.KbChatSessionMapper;
import com.ruoyi.kb.qa.service.IKbChatSessionService;
@Service
public class KbChatSessionServiceImpl implements IKbChatSessionService {
    @Autowired private KbChatSessionMapper kbChatSessionMapper;
    public KbChatSession selectKbChatSessionById(Long id) { return kbChatSessionMapper.selectKbChatSessionById(id); }
    public List<KbChatSession> selectKbChatSessionList(KbChatSession q) { return kbChatSessionMapper.selectKbChatSessionList(q); }
    public int insertKbChatSession(KbChatSession e) { return kbChatSessionMapper.insertKbChatSession(e); }
    public int updateKbChatSession(KbChatSession e) { return kbChatSessionMapper.updateKbChatSession(e); }
    public int deleteKbChatSessionByIds(Long[] ids) { return kbChatSessionMapper.deleteKbChatSessionByIds(ids); }
}
