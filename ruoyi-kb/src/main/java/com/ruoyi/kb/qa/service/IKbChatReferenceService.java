package com.ruoyi.kb.qa.service;
import java.util.List;
import com.ruoyi.kb.qa.domain.KbChatReference;
public interface IKbChatReferenceService {
    KbChatReference selectKbChatReferenceById(Long id);
    List<KbChatReference> selectKbChatReferenceList(KbChatReference query);
    int insertKbChatReference(KbChatReference entity);
    int updateKbChatReference(KbChatReference entity);
    int deleteKbChatReferenceByIds(Long[] ids);
}
