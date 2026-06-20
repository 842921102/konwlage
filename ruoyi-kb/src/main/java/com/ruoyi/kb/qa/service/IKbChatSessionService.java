package com.ruoyi.kb.qa.service;
import java.util.List;
import com.ruoyi.kb.qa.domain.KbChatSession;
public interface IKbChatSessionService {
    KbChatSession selectKbChatSessionById(Long id);
    List<KbChatSession> selectKbChatSessionList(KbChatSession query);
    int insertKbChatSession(KbChatSession entity);
    int updateKbChatSession(KbChatSession entity);
    int deleteKbChatSessionByIds(Long[] ids);
}
