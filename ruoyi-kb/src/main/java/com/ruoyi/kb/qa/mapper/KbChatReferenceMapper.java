package com.ruoyi.kb.qa.mapper;
import java.util.List;
import com.ruoyi.kb.qa.domain.KbChatReference;
public interface KbChatReferenceMapper {
    KbChatReference selectKbChatReferenceById(Long id);
    List<KbChatReference> selectKbChatReferenceList(KbChatReference query);
    int insertKbChatReference(KbChatReference entity);
    int updateKbChatReference(KbChatReference entity);
    int deleteKbChatReferenceById(Long id);
    int deleteKbChatReferenceByIds(Long[] ids);
}
