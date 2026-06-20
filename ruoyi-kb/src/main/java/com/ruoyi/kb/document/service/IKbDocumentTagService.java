package com.ruoyi.kb.document.service;
import java.util.List;
import com.ruoyi.kb.document.domain.KbDocumentTag;
public interface IKbDocumentTagService {
    KbDocumentTag selectKbDocumentTagById(Long id);
    List<KbDocumentTag> selectKbDocumentTagList(KbDocumentTag query);
    int insertKbDocumentTag(KbDocumentTag entity);
    int updateKbDocumentTag(KbDocumentTag entity);
    int deleteKbDocumentTagByIds(Long[] ids);
}
