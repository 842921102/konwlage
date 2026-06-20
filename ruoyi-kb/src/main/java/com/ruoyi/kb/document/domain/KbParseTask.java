package com.ruoyi.kb.document.domain;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/** 解析任务 */
public class KbParseTask extends BaseEntity {
    private static final long serialVersionUID = 1L;

    @Excel(name = "主键")
    private Long id;

    /** 文档ID */
    @Excel(name = "文档ID")
    private Long documentId;

    /** 知识空间ID */
    @Excel(name = "知识空间ID")
    private Long spaceId;

    /** 任务状态 */
    @Excel(name = "任务状态")
    private String taskStatus;

    /** 进度 */
    @Excel(name = "进度")
    private Integer progress;

    /** Dify任务ID */
    @Excel(name = "Dify任务ID")
    private String difyTaskId;

    /** 失败原因 */
    @Excel(name = "失败原因")
    private String failReason;


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getDocumentId() { return documentId; }
    public void setDocumentId(Long documentId) { this.documentId = documentId; }
    public Long getSpaceId() { return spaceId; }
    public void setSpaceId(Long spaceId) { this.spaceId = spaceId; }
    public String getTaskStatus() { return taskStatus; }
    public void setTaskStatus(String taskStatus) { this.taskStatus = taskStatus; }
    public Integer getProgress() { return progress; }
    public void setProgress(Integer progress) { this.progress = progress; }
    public String getDifyTaskId() { return difyTaskId; }
    public void setDifyTaskId(String difyTaskId) { this.difyTaskId = difyTaskId; }
    public String getFailReason() { return failReason; }
    public void setFailReason(String failReason) { this.failReason = failReason; }

}
