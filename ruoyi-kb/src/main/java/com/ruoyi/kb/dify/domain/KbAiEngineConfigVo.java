package com.ruoyi.kb.dify.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/** AI engine config view (no API keys exposed). */
public class KbAiEngineConfigVo {
    private Long id;
    private String serviceAddress;
    private boolean chatApiKeyConfigured;
    private boolean datasetApiKeyConfigured;
    private String appId;
    private String datasetId;
    private String status;
    private String remark;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
    private boolean ready;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getServiceAddress() { return serviceAddress; }
    public void setServiceAddress(String serviceAddress) { this.serviceAddress = serviceAddress; }
    public boolean isChatApiKeyConfigured() { return chatApiKeyConfigured; }
    public void setChatApiKeyConfigured(boolean chatApiKeyConfigured) { this.chatApiKeyConfigured = chatApiKeyConfigured; }
    public boolean isDatasetApiKeyConfigured() { return datasetApiKeyConfigured; }
    public void setDatasetApiKeyConfigured(boolean datasetApiKeyConfigured) { this.datasetApiKeyConfigured = datasetApiKeyConfigured; }
    /** @deprecated use chatApiKeyConfigured */
    public boolean isApiKeyConfigured() { return chatApiKeyConfigured; }
    public String getAppId() { return appId; }
    public void setAppId(String appId) { this.appId = appId; }
    public String getDatasetId() { return datasetId; }
    public void setDatasetId(String datasetId) { this.datasetId = datasetId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
    public boolean isReady() { return ready; }
    public void setReady(boolean ready) { this.ready = ready; }
}
