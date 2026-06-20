package com.ruoyi.kb.ops.domain;

import com.ruoyi.common.core.domain.BaseEntity;

public class KbUpgradeRecord extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String fromVersion;
    private String toVersion;
    private String upgradeType;
    private String packageName;
    private String packagePath;
    private String backupPath;
    private String upgradeStatus;
    private String failReason;
    private String operator;
    private java.util.Date startTime;
    private java.util.Date finishTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFromVersion() { return fromVersion; }
    public void setFromVersion(String fromVersion) { this.fromVersion = fromVersion; }
    public String getToVersion() { return toVersion; }
    public void setToVersion(String toVersion) { this.toVersion = toVersion; }
    public String getUpgradeType() { return upgradeType; }
    public void setUpgradeType(String upgradeType) { this.upgradeType = upgradeType; }
    public String getPackageName() { return packageName; }
    public void setPackageName(String packageName) { this.packageName = packageName; }
    public String getPackagePath() { return packagePath; }
    public void setPackagePath(String packagePath) { this.packagePath = packagePath; }
    public String getBackupPath() { return backupPath; }
    public void setBackupPath(String backupPath) { this.backupPath = backupPath; }
    public String getUpgradeStatus() { return upgradeStatus; }
    public void setUpgradeStatus(String upgradeStatus) { this.upgradeStatus = upgradeStatus; }
    public String getFailReason() { return failReason; }
    public void setFailReason(String failReason) { this.failReason = failReason; }
    public String getOperator() { return operator; }
    public void setOperator(String operator) { this.operator = operator; }
    public java.util.Date getStartTime() { return startTime; }
    public void setStartTime(java.util.Date startTime) { this.startTime = startTime; }
    public java.util.Date getFinishTime() { return finishTime; }
    public void setFinishTime(java.util.Date finishTime) { this.finishTime = finishTime; }
}
