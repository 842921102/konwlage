package com.ruoyi.kb.permission.mapper;

import java.util.List;
import com.ruoyi.kb.permission.domain.KbDocumentPermission;

public interface KbDocumentPermissionMapper {
    KbDocumentPermission selectKbDocumentPermissionById(Long id);

    List<KbDocumentPermission> selectKbDocumentPermissionList(KbDocumentPermission query);

    List<KbDocumentPermission> selectByDocumentId(Long documentId);

    int insertKbDocumentPermission(KbDocumentPermission entity);

    int deleteKbDocumentPermissionById(Long id);

    int deleteByDocumentId(Long documentId);
}
