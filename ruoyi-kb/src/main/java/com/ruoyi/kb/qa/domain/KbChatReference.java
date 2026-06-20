package com.ruoyi.kb.qa.domain;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/** 引用来源 */
public class KbChatReference extends BaseEntity {
    private static final long serialVersionUID = 1L;

    @Excel(name = "主键")
    private Long id;

    /** 消息ID */
    @Excel(name = "消息ID")
    private Long messageId;

    /** 文档ID */
    @Excel(name = "文档ID")
    private Long documentId;

    /** 知识空间ID */
    @Excel(name = "知识空间ID")
    private Long spaceId;

    /** 文档名称 */
    @Excel(name = "文档名称")
    private String documentName;

    /** 引用片段 */
    @Excel(name = "引用片段")
    private String quoteContent;

    /** 匹配分数 */
    @Excel(name = "匹配分数")
    private java.math.BigDecimal score;

    /** 页码 */
    @Excel(name = "页码")
    private Integer pageNo;

    /** 章节标题 */
    @Excel(name = "章节标题")
    private String sectionTitle;

    /** Dify片段ID */
    @Excel(name = "Dify片段ID")
    private String difySegmentId;


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getMessageId() { return messageId; }
    public void setMessageId(Long messageId) { this.messageId = messageId; }
    public Long getDocumentId() { return documentId; }
    public void setDocumentId(Long documentId) { this.documentId = documentId; }
    public Long getSpaceId() { return spaceId; }
    public void setSpaceId(Long spaceId) { this.spaceId = spaceId; }
    public String getDocumentName() { return documentName; }
    public void setDocumentName(String documentName) { this.documentName = documentName; }
    public String getQuoteContent() { return quoteContent; }
    public void setQuoteContent(String quoteContent) { this.quoteContent = quoteContent; }
    public java.math.BigDecimal getScore() { return score; }
    public void setScore(java.math.BigDecimal score) { this.score = score; }
    public Integer getPageNo() { return pageNo; }
    public void setPageNo(Integer pageNo) { this.pageNo = pageNo; }
    public String getSectionTitle() { return sectionTitle; }
    public void setSectionTitle(String sectionTitle) { this.sectionTitle = sectionTitle; }
    public String getDifySegmentId() { return difySegmentId; }
    public void setDifySegmentId(String difySegmentId) { this.difySegmentId = difySegmentId; }

}
