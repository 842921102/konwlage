package com.ruoyi.kb.system.domain;

import com.ruoyi.common.core.domain.BaseEntity;

public class KbStorageConfig extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String storageType;
    private String localPath;
    private String minioEndpoint;
    private String minioBucket;
    private String minioAccessKey;
    private String minioSecretKey;
    private Long maxFileSize;
    private String allowFileTypes;
    private String status;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getStorageType() { return storageType; }
    public void setStorageType(String storageType) { this.storageType = storageType; }
    public String getLocalPath() { return localPath; }
    public void setLocalPath(String localPath) { this.localPath = localPath; }
    public String getMinioEndpoint() { return minioEndpoint; }
    public void setMinioEndpoint(String minioEndpoint) { this.minioEndpoint = minioEndpoint; }
    public String getMinioBucket() { return minioBucket; }
    public void setMinioBucket(String minioBucket) { this.minioBucket = minioBucket; }
    public String getMinioAccessKey() { return minioAccessKey; }
    public void setMinioAccessKey(String minioAccessKey) { this.minioAccessKey = minioAccessKey; }
    public String getMinioSecretKey() { return minioSecretKey; }
    public void setMinioSecretKey(String minioSecretKey) { this.minioSecretKey = minioSecretKey; }
    public Long getMaxFileSize() { return maxFileSize; }
    public void setMaxFileSize(Long maxFileSize) { this.maxFileSize = maxFileSize; }
    public String getAllowFileTypes() { return allowFileTypes; }
    public void setAllowFileTypes(String allowFileTypes) { this.allowFileTypes = allowFileTypes; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
