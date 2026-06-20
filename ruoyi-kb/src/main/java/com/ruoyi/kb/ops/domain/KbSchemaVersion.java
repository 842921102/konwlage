package com.ruoyi.kb.ops.domain;

public class KbSchemaVersion {
    private Long id;
    private String versionNo;
    private String scriptName;
    private String executeStatus;
    private java.util.Date executeTime;
    private String errorMessage;
    private String remark;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getVersionNo() { return versionNo; }
    public void setVersionNo(String versionNo) { this.versionNo = versionNo; }
    public String getScriptName() { return scriptName; }
    public void setScriptName(String scriptName) { this.scriptName = scriptName; }
    public String getExecuteStatus() { return executeStatus; }
    public void setExecuteStatus(String executeStatus) { this.executeStatus = executeStatus; }
    public java.util.Date getExecuteTime() { return executeTime; }
    public void setExecuteTime(java.util.Date executeTime) { this.executeTime = executeTime; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
