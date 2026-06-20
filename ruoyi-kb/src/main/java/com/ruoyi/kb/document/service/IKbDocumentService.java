package com.ruoyi.kb.document.service;
import java.util.List;
import java.util.Map;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.kb.document.domain.KbDocument;
import com.ruoyi.kb.permission.domain.PermissionTarget;
public interface IKbDocumentService {
    List<KbDocument> selectKbDocumentListForUser(Long userId, KbDocument query);
    KbDocument selectKbDocumentById(Long id);
    List<KbDocument> selectKbDocumentList(KbDocument query);
    int insertKbDocument(KbDocument entity);
    int updateKbDocument(KbDocument entity);
    int deleteKbDocumentByIds(Long[] ids);
    KbDocument uploadDocument(Long userId, String username, MultipartFile file, Long spaceId, Long categoryId);
    KbDocument uploadDocument(Long userId, String username, MultipartFile file, Long spaceId, Long categoryId,
                              String permissionMode, List<PermissionTarget> targets);
    Map<String, Object> refreshParseStatus(Long documentId, String username);
    KbDocument resyncDocument(Long documentId, String username);
    void publishDocument(Long documentId, String username);
    void disableDocument(Long documentId, String username);
}
