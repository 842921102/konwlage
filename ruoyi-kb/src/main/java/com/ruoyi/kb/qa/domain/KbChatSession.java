package com.ruoyi.kb.qa.domain;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/** 会话记录 */
public class KbChatSession extends BaseEntity {
    private static final long serialVersionUID = 1L;

    @Excel(name = "主键")
    private Long id;

    /** 会话标题 */
    @Excel(name = "会话标题")
    private String sessionTitle;

    /** 知识空间ID */
    @Excel(name = "知识空间ID")
    private Long spaceId;

    /** 用户ID */
    @Excel(name = "用户ID")
    private Long userId;

    /** Dify会话ID */
    @Excel(name = "Dify会话ID")
    private String difyConversationId;

    /** 消息数量 */
    @Excel(name = "消息数量")
    private Integer messageCount;

    /** 状态 */
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    private String status;

    @Excel(name = "删除标志", readConverterExp = "0=存在,2=删除")
    private String delFlag;
    public String getDelFlag() { return delFlag; }
    public void setDelFlag(String delFlag) { this.delFlag = delFlag; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSessionTitle() { return sessionTitle; }
    public void setSessionTitle(String sessionTitle) { this.sessionTitle = sessionTitle; }
    public Long getSpaceId() { return spaceId; }
    public void setSpaceId(Long spaceId) { this.spaceId = spaceId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getDifyConversationId() { return difyConversationId; }
    public void setDifyConversationId(String difyConversationId) { this.difyConversationId = difyConversationId; }
    public Integer getMessageCount() { return messageCount; }
    public void setMessageCount(Integer messageCount) { this.messageCount = messageCount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

}
