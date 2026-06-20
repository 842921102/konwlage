package com.ruoyi.kb.permission.domain;

/** Permission grant target */
public class PermissionTarget {
    private String permissionType;
    private Long targetId;
    private String canView;
    private String canDownload;
    private String canAsk;
    private String canUpload;
    private String canManage;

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
    public String getCanUpload() { return canUpload; }
    public void setCanUpload(String canUpload) { this.canUpload = canUpload; }
    public String getCanManage() { return canManage; }
    public void setCanManage(String canManage) { this.canManage = canManage; }
}
