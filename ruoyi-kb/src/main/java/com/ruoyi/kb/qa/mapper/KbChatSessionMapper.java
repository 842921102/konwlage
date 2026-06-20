package com.ruoyi.kb.qa.mapper;
import java.util.List;
import com.ruoyi.kb.qa.domain.KbChatSession;
public interface KbChatSessionMapper {
    KbChatSession selectKbChatSessionById(Long id);
    List<KbChatSession> selectKbChatSessionList(KbChatSession query);
    int insertKbChatSession(KbChatSession entity);
    int updateKbChatSession(KbChatSession entity);
    int deleteKbChatSessionById(Long id);
    int deleteKbChatSessionByIds(Long[] ids);
}
