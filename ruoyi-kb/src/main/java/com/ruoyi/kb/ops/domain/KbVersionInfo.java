package com.ruoyi.kb.ops.domain;

import com.ruoyi.common.core.domain.BaseEntity;

public class KbVersionInfo extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String productName;
    private String currentVersion;
    private String buildNo;
    private java.util.Date releaseDate;
    private String deploymentType;
    private String javaVersion;
    private String dbVersion;
    private String difyVersion;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getCurrentVersion() { return currentVersion; }
    public void setCurrentVersion(String currentVersion) { this.currentVersion = currentVersion; }
    public String getBuildNo() { return buildNo; }
    public void setBuildNo(String buildNo) { this.buildNo = buildNo; }
    public java.util.Date getReleaseDate() { return releaseDate; }
    public void setReleaseDate(java.util.Date releaseDate) { this.releaseDate = releaseDate; }
    public String getDeploymentType() { return deploymentType; }
    public void setDeploymentType(String deploymentType) { this.deploymentType = deploymentType; }
    public String getJavaVersion() { return javaVersion; }
    public void setJavaVersion(String javaVersion) { this.javaVersion = javaVersion; }
    public String getDbVersion() { return dbVersion; }
    public void setDbVersion(String dbVersion) { this.dbVersion = dbVersion; }
    public String getDifyVersion() { return difyVersion; }
    public void setDifyVersion(String difyVersion) { this.difyVersion = difyVersion; }
}
