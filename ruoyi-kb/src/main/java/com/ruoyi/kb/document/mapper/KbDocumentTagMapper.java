package com.ruoyi.kb.document.mapper;
import java.util.List;
import com.ruoyi.kb.document.domain.KbDocumentTag;
public interface KbDocumentTagMapper {
    KbDocumentTag selectKbDocumentTagById(Long id);
    List<KbDocumentTag> selectKbDocumentTagList(KbDocumentTag query);
    int insertKbDocumentTag(KbDocumentTag entity);
    int updateKbDocumentTag(KbDocumentTag entity);
    int deleteKbDocumentTagById(Long id);
    int deleteKbDocumentTagByIds(Long[] ids);
}
