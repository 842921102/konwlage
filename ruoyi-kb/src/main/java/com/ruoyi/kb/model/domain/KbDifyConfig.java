package com.ruoyi.kb.model.domain;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/** AI 引擎配置（内置 Dify 对接） */
public class KbDifyConfig extends BaseEntity {
    private static final long serialVersionUID = 1L;

    @Excel(name = "主键")
    private Long id;

    /** AI 服务地址 */
    @Excel(name = "AI服务地址")
    private String difyBaseUrl;

    /** Chat \u5e94\u7528 API Key\uff08\u4ec5\u540e\u7aef\u5b58\u50a8\uff09 */
    private String apiKey;

    /** \u77e5\u8bc6\u5e93 Service API Key\uff08\u4ec5\u540e\u7aef\u5b58\u50a8\uff09 */
    private String datasetApiKey;

    /** 应用ID */
    @Excel(name = "应用ID")
    private String appId;

    /** 知识库ID */
    @Excel(name = "知识库ID")
    private String datasetId;

    /** 状态 */
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    private String status;


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDifyBaseUrl() { return difyBaseUrl; }
    public void setDifyBaseUrl(String difyBaseUrl) { this.difyBaseUrl = difyBaseUrl; }
    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    public String getDatasetApiKey() { return datasetApiKey; }
    public void setDatasetApiKey(String datasetApiKey) { this.datasetApiKey = datasetApiKey; }
    public String getAppId() { return appId; }
    public void setAppId(String appId) { this.appId = appId; }
    public String getDatasetId() { return datasetId; }
    public void setDatasetId(String datasetId) { this.datasetId = datasetId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

}
