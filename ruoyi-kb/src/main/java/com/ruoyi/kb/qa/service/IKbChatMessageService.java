package com.ruoyi.kb.qa.service;
import java.util.List;
import com.ruoyi.kb.qa.domain.KbChatMessage;
public interface IKbChatMessageService {
    KbChatMessage selectKbChatMessageById(Long id);
    List<KbChatMessage> selectKbChatMessageList(KbChatMessage query);
    int insertKbChatMessage(KbChatMessage entity);
    int updateKbChatMessage(KbChatMessage entity);
    int deleteKbChatMessageByIds(Long[] ids);
}
