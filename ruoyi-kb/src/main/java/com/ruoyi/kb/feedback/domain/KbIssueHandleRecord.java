package com.ruoyi.kb.feedback.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.Date;

public class KbIssueHandleRecord {
    private Long id;
    private Long issueId;
    private String handleType;
    private String handleContent;
    private Long handlerUserId;
    private String handlerName;
    private Long relatedDocumentId;
    private Long relatedFaqId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getIssueId() { return issueId; }
    public void setIssueId(Long issueId) { this.issueId = issueId; }
    public String getHandleType() { return handleType; }
    public void setHandleType(String handleType) { this.handleType = handleType; }
    public String getHandleContent() { return handleContent; }
    public void setHandleContent(String handleContent) { this.handleContent = handleContent; }
    public Long getHandlerUserId() { return handlerUserId; }
    public void setHandlerUserId(Long handlerUserId) { this.handlerUserId = handlerUserId; }
    public String getHandlerName() { return handlerName; }
    public void setHandlerName(String handlerName) { this.handlerName = handlerName; }
    public Long getRelatedDocumentId() { return relatedDocumentId; }
    public void setRelatedDocumentId(Long relatedDocumentId) { this.relatedDocumentId = relatedDocumentId; }
    public Long getRelatedFaqId() { return relatedFaqId; }
    public void setRelatedFaqId(Long relatedFaqId) { this.relatedFaqId = relatedFaqId; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
}
