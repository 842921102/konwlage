package com.ruoyi.kb.permission.domain;

import com.ruoyi.common.core.domain.BaseEntity;

/** Document-level permission row */
public class KbDocumentPermission extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long documentId;
    private Long spaceId;
    private String permissionType;
    private Long targetId;
    private String canView;
    private String canDownload;
    private String canAsk;
    private String canManage;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getDocumentId() { return documentId; }
    public void setDocumentId(Long documentId) { this.documentId = documentId; }
    public Long getSpaceId() { return spaceId; }
    public void setSpaceId(Long spaceId) { this.spaceId = spaceId; }
    public String getPermissionType() { return permissionType; }
    public void setPermissionType(String permissionType) { this.permissionType = permissionType; }
    public Long getTargetId() { return targetId; }
    public void setTargetId(Long targetId) { this.targetId = targetId; }
    public String getCanView() { return canView; }
    public void setCanView(String canView) { this.canView = canView; }
    public String getCanDownload() { return canDownload; }
    public void setCanDownload(String canDownload) { this.canDownload = canDownload; }
    public String getCanAsk() { return canAsk; }
    public void setCanAsk(String canAsk) { this.canAsk = canAsk; }
    public String getCanManage() { return canManage; }
    public void setCanManage(String canManage) { this.canManage = canManage; }
}
