package com.ruoyi.kb.ops.domain;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/** 备份记录 */
public class KbBackupRecord extends BaseEntity {
    private static final long serialVersionUID = 1L;

    @Excel(name = "主键")
    private Long id;

    /** 备份名称 */
    @Excel(name = "备份名称")
    private String backupName;

    /** 备份类型 */
    @Excel(name = "备份类型")
    private String backupType;

    /** 备份范围 */
    @Excel(name = "备份范围")
    private String backupScope;

    /** 文件地址 */
    @Excel(name = "文件地址")
    private String fileUrl;

    /** 备份状态 */
    @Excel(name = "备份状态")
    private String backupStatus;

    /** 文件大小 */
    @Excel(name = "文件大小")
    private Long fileSize;

    /** 失败原因 */
    @Excel(name = "失败原因")
    private String failReason;


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getBackupName() { return backupName; }
    public void setBackupName(String backupName) { this.backupName = backupName; }
    public String getBackupType() { return backupType; }
    public void setBackupType(String backupType) { this.backupType = backupType; }
    public String getBackupScope() { return backupScope; }
    public void setBackupScope(String backupScope) { this.backupScope = backupScope; }
    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }
    public String getBackupStatus() { return backupStatus; }
    public void setBackupStatus(String backupStatus) { this.backupStatus = backupStatus; }
    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }
    public String getFailReason() { return failReason; }
    public void setFailReason(String failReason) { this.failReason = failReason; }

}
