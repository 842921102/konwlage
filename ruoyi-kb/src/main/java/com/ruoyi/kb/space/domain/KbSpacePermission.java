package com.ruoyi.kb.space.domain;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/** 空间权限 */
public class KbSpacePermission extends BaseEntity {
    private static final long serialVersionUID = 1L;

    @Excel(name = "主键")
    private Long id;

    /** 知识空间ID */
    @Excel(name = "知识空间ID")
    private Long spaceId;

    /** 授权类型 */
    @Excel(name = "授权类型")
    private String permissionType;

    /** 授权对象ID */
    @Excel(name = "授权对象ID")
    private Long targetId;

    /** 可查看 */
    @Excel(name = "可查看")
    private String canView;

    /** 可提问 */
    @Excel(name = "可提问")
    private String canAsk;

    /** 可上传 */
    @Excel(name = "可上传")
    private String canUpload;

    /** 可管理 */
    @Excel(name = "可管理")
    private String canManage;


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getSpaceId() { return spaceId; }
    public void setSpaceId(Long spaceId) { this.spaceId = spaceId; }
    public String getPermissionType() { return permissionType; }
    public void setPermissionType(String permissionType) { this.permissionType = permissionType; }
    public Long getTargetId() { return targetId; }
    public void setTargetId(Long targetId) { this.targetId = targetId; }
    public String getCanView() { return canView; }
    public void setCanView(String canView) { this.canView = canView; }
    public String getCanAsk() { return canAsk; }
    public void setCanAsk(String canAsk) { this.canAsk = canAsk; }
    public String getCanUpload() { return canUpload; }
    public void setCanUpload(String canUpload) { this.canUpload = canUpload; }
    public String getCanManage() { return canManage; }
    public void setCanManage(String canManage) { this.canManage = canManage; }

}
