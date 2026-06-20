package com.ruoyi.kb.qa.domain;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/** 问答记录 */
public class KbChatMessage extends BaseEntity {
    private static final long serialVersionUID = 1L;

    @Excel(name = "主键")
    private Long id;

    /** 会话ID */
    @Excel(name = "会话ID")
    private Long sessionId;

    /** 知识空间ID */
    @Excel(name = "知识空间ID")
    private Long spaceId;

    /** 用户ID */
    @Excel(name = "用户ID")
    private Long userId;

    /** 问题内容 */
    @Excel(name = "问题内容")
    private String questionContent;

    /** 回答内容 */
    @Excel(name = "回答内容")
    private String answerContent;

    /** Dify消息ID */
    @Excel(name = "Dify消息ID")
    private String difyMessageId;

    /** 命中知识库 */
    @Excel(name = "命中知识库")
    private String hitKnowledge;

    /** 有引用来源 */
    @Excel(name = "有引用来源")
    private String hasReference;

    /** 反馈状态 */
    @Excel(name = "反馈状态")
    private String feedbackStatus;


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }
    public Long getSpaceId() { return spaceId; }
    public void setSpaceId(Long spaceId) { this.spaceId = spaceId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getQuestionContent() { return questionContent; }
    public void setQuestionContent(String questionContent) { this.questionContent = questionContent; }
    public String getAnswerContent() { return answerContent; }
    public void setAnswerContent(String answerContent) { this.answerContent = answerContent; }
    public String getDifyMessageId() { return difyMessageId; }
    public void setDifyMessageId(String difyMessageId) { this.difyMessageId = difyMessageId; }
    public String getHitKnowledge() { return hitKnowledge; }
    public void setHitKnowledge(String hitKnowledge) { this.hitKnowledge = hitKnowledge; }
    public String getHasReference() { return hasReference; }
    public void setHasReference(String hasReference) { this.hasReference = hasReference; }
    public String getFeedbackStatus() { return feedbackStatus; }
    public void setFeedbackStatus(String feedbackStatus) { this.feedbackStatus = feedbackStatus; }

}
