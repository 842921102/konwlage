package com.ruoyi.kb.space.domain;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/** 知识空间 */
public class KbSpace extends BaseEntity {
    private static final long serialVersionUID = 1L;

    @Excel(name = "主键")
    private Long id;

    /** 空间名称 */
    @Excel(name = "空间名称")
    private String spaceName;

    /** 空间编码 */
    @Excel(name = "空间编码")
    private String spaceCode;

    /** 空间描述 */
    @Excel(name = "空间描述")
    private String spaceDesc;

    /** 分类ID */
    @Excel(name = "分类ID")
    private Long categoryId;

    /** 负责人ID */
    @Excel(name = "负责人ID")
    private Long ownerUserId;

    /** 可见范围 */
    @Excel(name = "可见范围")
    private String visibleScope;

    /** Dify知识库ID */
    @Excel(name = "Dify知识库ID")
    private String difyDatasetId;

    /** 同步状态 */
    private String syncStatus;

    /** 同步失败原因 */
    private String syncError;

    /** 同步时间 */
    private java.util.Date syncTime;

    /** 状态 */
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    private String status;

    /** 排序 */
    @Excel(name = "排序")
    private Integer sortOrder;

    @Excel(name = "删除标志", readConverterExp = "0=存在,2=删除")
    private String delFlag;
    public String getDelFlag() { return delFlag; }
    public void setDelFlag(String delFlag) { this.delFlag = delFlag; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSpaceName() { return spaceName; }
    public void setSpaceName(String spaceName) { this.spaceName = spaceName; }
    public String getSpaceCode() { return spaceCode; }
    public void setSpaceCode(String spaceCode) { this.spaceCode = spaceCode; }
    public String getSpaceDesc() { return spaceDesc; }
    public void setSpaceDesc(String spaceDesc) { this.spaceDesc = spaceDesc; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public Long getOwnerUserId() { return ownerUserId; }
    public void setOwnerUserId(Long ownerUserId) { this.ownerUserId = ownerUserId; }
    public String getVisibleScope() { return visibleScope; }
    public void setVisibleScope(String visibleScope) { this.visibleScope = visibleScope; }
    public String getDifyDatasetId() { return difyDatasetId; }
    public void setDifyDatasetId(String difyDatasetId) { this.difyDatasetId = difyDatasetId; }
    public String getSyncStatus() { return syncStatus; }
    public void setSyncStatus(String syncStatus) { this.syncStatus = syncStatus; }
    public String getSyncError() { return syncError; }
    public void setSyncError(String syncError) { this.syncError = syncError; }
    public java.util.Date getSyncTime() { return syncTime; }
    public void setSyncTime(java.util.Date syncTime) { this.syncTime = syncTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }

}
