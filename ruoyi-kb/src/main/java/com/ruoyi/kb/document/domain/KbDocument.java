package com.ruoyi.kb.document.domain;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/** 文档 */
public class KbDocument extends BaseEntity {
    private static final long serialVersionUID = 1L;

    @Excel(name = "主键")
    private Long id;

    /** 知识空间ID */
    @Excel(name = "知识空间ID")
    private Long spaceId;

    /** 分类ID */
    @Excel(name = "分类ID")
    private Long categoryId;

    /** 文档名称 */
    @Excel(name = "文档名称")
    private String docName;

    /** 文档类型 */
    @Excel(name = "文档类型")
    private String docType;

    /** 文件地址 */
    @Excel(name = "文件地址")
    private String fileUrl;

    /** 文件大小 */
    @Excel(name = "文件大小")
    private Long fileSize;

    /** 文件Hash */
    @Excel(name = "文件Hash")
    private String fileHash;

    /** 版本号 */
    @Excel(name = "版本号")
    private String versionNo;

    /** 负责人ID */
    @Excel(name = "负责人ID")
    private Long ownerUserId;

    /** 标签 */
    @Excel(name = "标签")
    private String tags;

    /** Dify文档ID */
    private String difyDocumentId;

    /** 生效时间 */
    private java.util.Date effectiveTime;

    /** 过期时间 */
    private java.util.Date expireTime;

    /** 解析状态 */
    @Excel(name = "解析状态")
    private String parseStatus;

    /** 发布状态 */
    @Excel(name = "发布状态")
    private String publishStatus;

    /** 权限模式 inherit/private/custom/all */
    private String permissionMode;

    /** 上传人ID */
    private Long uploadUserId;

    /** 是否公开 */
    private String isPublic;

    /** 失败原因 */
    @Excel(name = "失败原因")
    private String failReason;

    @Excel(name = "删除标志", readConverterExp = "0=存在,2=删除")
    private String delFlag;

    /** 展示字段（非表列） */
    private transient String visibleScopeLabel;
    private transient String uploadUserName;
    private transient Boolean canManageFlag;
    private transient Integer parseProgress;
    private transient String parseStage;
    private transient String parseStageLabel;
    public String getDelFlag() { return delFlag; }
    public void setDelFlag(String delFlag) { this.delFlag = delFlag; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getSpaceId() { return spaceId; }
    public void setSpaceId(Long spaceId) { this.spaceId = spaceId; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public String getDocName() { return docName; }
    public void setDocName(String docName) { this.docName = docName; }
    public String getDocType() { return docType; }
    public void setDocType(String docType) { this.docType = docType; }
    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }
    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }
    public String getFileHash() { return fileHash; }
    public void setFileHash(String fileHash) { this.fileHash = fileHash; }
    public String getVersionNo() { return versionNo; }
    public void setVersionNo(String versionNo) { this.versionNo = versionNo; }
    public Long getOwnerUserId() { return ownerUserId; }
    public void setOwnerUserId(Long ownerUserId) { this.ownerUserId = ownerUserId; }
    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }
    public String getDifyDocumentId() { return difyDocumentId; }
    public void setDifyDocumentId(String difyDocumentId) { this.difyDocumentId = difyDocumentId; }
    public java.util.Date getEffectiveTime() { return effectiveTime; }
    public void setEffectiveTime(java.util.Date effectiveTime) { this.effectiveTime = effectiveTime; }
    public java.util.Date getExpireTime() { return expireTime; }
    public void setExpireTime(java.util.Date expireTime) { this.expireTime = expireTime; }
    public String getParseStatus() { return parseStatus; }
    public void setParseStatus(String parseStatus) { this.parseStatus = parseStatus; }
    public String getPublishStatus() { return publishStatus; }
    public void setPublishStatus(String publishStatus) { this.publishStatus = publishStatus; }
    public String getPermissionMode() { return permissionMode; }
    public void setPermissionMode(String permissionMode) { this.permissionMode = permissionMode; }
    public Long getUploadUserId() { return uploadUserId; }
    public void setUploadUserId(Long uploadUserId) { this.uploadUserId = uploadUserId; }
    public String getIsPublic() { return isPublic; }
    public void setIsPublic(String isPublic) { this.isPublic = isPublic; }
    public String getFailReason() { return failReason; }
    public void setFailReason(String failReason) { this.failReason = failReason; }
    public String getVisibleScopeLabel() { return visibleScopeLabel; }
    public void setVisibleScopeLabel(String visibleScopeLabel) { this.visibleScopeLabel = visibleScopeLabel; }
    public String getUploadUserName() { return uploadUserName; }
    public void setUploadUserName(String uploadUserName) { this.uploadUserName = uploadUserName; }
    public Boolean getCanManageFlag() { return canManageFlag; }
    public void setCanManageFlag(Boolean canManageFlag) { this.canManageFlag = canManageFlag; }
    public Integer getParseProgress() { return parseProgress; }
    public void setParseProgress(Integer parseProgress) { this.parseProgress = parseProgress; }
    public String getParseStage() { return parseStage; }
    public void setParseStage(String parseStage) { this.parseStage = parseStage; }
    public String getParseStageLabel() { return parseStageLabel; }
    public void setParseStageLabel(String parseStageLabel) { this.parseStageLabel = parseStageLabel; }

}
