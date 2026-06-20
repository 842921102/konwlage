package com.ruoyi.kb.qa.mapper;
import java.util.List;
import com.ruoyi.kb.qa.domain.KbChatMessage;
public interface KbChatMessageMapper {
    KbChatMessage selectKbChatMessageById(Long id);
    List<KbChatMessage> selectKbChatMessageList(KbChatMessage query);
    int insertKbChatMessage(KbChatMessage entity);
    int updateKbChatMessage(KbChatMessage entity);
    int deleteKbChatMessageById(Long id);
    int deleteKbChatMessageByIds(Long[] ids);
}
