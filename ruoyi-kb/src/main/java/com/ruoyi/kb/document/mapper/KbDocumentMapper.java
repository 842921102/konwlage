package com.ruoyi.kb.document.mapper;
import java.util.List;
import com.ruoyi.kb.document.domain.KbDocument;
public interface KbDocumentMapper {
    KbDocument selectKbDocumentById(Long id);
    List<KbDocument> selectKbDocumentList(KbDocument query);
    int insertKbDocument(KbDocument entity);
    int updateKbDocument(KbDocument entity);
    int deleteKbDocumentById(Long id);
    int deleteKbDocumentByIds(Long[] ids);
}
