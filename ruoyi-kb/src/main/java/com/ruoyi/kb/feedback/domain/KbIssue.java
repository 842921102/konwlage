package com.ruoyi.kb.feedback.domain;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/** 问题池 */
public class KbIssue extends BaseEntity {
    private static final long serialVersionUID = 1L;

    @Excel(name = "主键")
    private Long id;

    /** 问题标题 */
    @Excel(name = "问题标题")
    private String issueTitle;

    /** 问题内容 */
    @Excel(name = "问题内容")
    private String issueContent;

    /** 来源类型 */
    @Excel(name = "来源类型")
    private String sourceType;

    /** 来源ID */
    @Excel(name = "来源ID")
    private Long sourceId;

    /** 知识空间ID */
    @Excel(name = "知识空间ID")
    private Long spaceId;

    /** 优先级 */
    @Excel(name = "优先级")
    private String priority;

    /** 负责人ID */
    @Excel(name = "负责人ID")
    private Long ownerUserId;

    /** 状态 */
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    private String status;

    /** 处理结果 */
    @Excel(name = "处理结果")
    private String handleResult;

    /** 关联文档ID */
    @Excel(name = "关联文档ID")
    private Long relatedDocumentId;

    /** 关联FAQ ID */
    private Long relatedFaqId;

    @Excel(name = "删除标志", readConverterExp = "0=存在,2=删除")
    private String delFlag;
    public String getDelFlag() { return delFlag; }
    public void setDelFlag(String delFlag) { this.delFlag = delFlag; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getIssueTitle() { return issueTitle; }
    public void setIssueTitle(String issueTitle) { this.issueTitle = issueTitle; }
    public String getIssueContent() { return issueContent; }
    public void setIssueContent(String issueContent) { this.issueContent = issueContent; }
    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }
    public Long getSourceId() { return sourceId; }
    public void setSourceId(Long sourceId) { this.sourceId = sourceId; }
    public Long getSpaceId() { return spaceId; }
    public void setSpaceId(Long spaceId) { this.spaceId = spaceId; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public Long getOwnerUserId() { return ownerUserId; }
    public void setOwnerUserId(Long ownerUserId) { this.ownerUserId = ownerUserId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getHandleResult() { return handleResult; }
    public void setHandleResult(String handleResult) { this.handleResult = handleResult; }
    public Long getRelatedDocumentId() { return relatedDocumentId; }
    public void setRelatedDocumentId(Long relatedDocumentId) { this.relatedDocumentId = relatedDocumentId; }
    public Long getRelatedFaqId() { return relatedFaqId; }
    public void setRelatedFaqId(Long relatedFaqId) { this.relatedFaqId = relatedFaqId; }

}
