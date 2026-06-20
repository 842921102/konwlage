package com.ruoyi.kb.license.domain;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/** 授权信息 */
public class KbLicense extends BaseEntity {
    private static final long serialVersionUID = 1L;

    @Excel(name = "主键")
    private Long id;

    /** 授权编号 */
    @Excel(name = "授权编号")
    private String licenseNo;

    /** 企业名称 */
    @Excel(name = "企业名称")
    private String enterpriseName;

    /** 统一社会信用代码 */
    @Excel(name = "统一社会信用代码")
    private String creditCode;

    /** 授权版本 */
    @Excel(name = "授权版本")
    private String licenseVersion;

    /** 最大用户数 */
    @Excel(name = "最大用户数")
    private Integer maxUsers;

    /** 最大空间数 */
    @Excel(name = "最大空间数")
    private Integer maxSpaces;

    /** 最大文档数 */
    @Excel(name = "最大文档数")
    private Integer maxDocuments;

    /** 机器码 */
    @Excel(name = "机器码")
    private String machineCode;

    /** License内容 */
    @Excel(name = "License内容")
    private String licenseContent;

    /** 授权状态 */
    @Excel(name = "授权状态")
    private String licenseStatus;

    /** 授权开始时间 */
    private java.util.Date startTime;

    /** 授权到期时间 */
    private java.util.Date expireTime;


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getLicenseNo() { return licenseNo; }
    public void setLicenseNo(String licenseNo) { this.licenseNo = licenseNo; }
    public String getEnterpriseName() { return enterpriseName; }
    public void setEnterpriseName(String enterpriseName) { this.enterpriseName = enterpriseName; }
    public String getCreditCode() { return creditCode; }
    public void setCreditCode(String creditCode) { this.creditCode = creditCode; }
    public String getLicenseVersion() { return licenseVersion; }
    public void setLicenseVersion(String licenseVersion) { this.licenseVersion = licenseVersion; }
    public Integer getMaxUsers() { return maxUsers; }
    public void setMaxUsers(Integer maxUsers) { this.maxUsers = maxUsers; }
    public Integer getMaxSpaces() { return maxSpaces; }
    public void setMaxSpaces(Integer maxSpaces) { this.maxSpaces = maxSpaces; }
    public Integer getMaxDocuments() { return maxDocuments; }
    public void setMaxDocuments(Integer maxDocuments) { this.maxDocuments = maxDocuments; }
    public String getMachineCode() { return machineCode; }
    public void setMachineCode(String machineCode) { this.machineCode = machineCode; }
    public String getLicenseContent() { return licenseContent; }
    public void setLicenseContent(String licenseContent) { this.licenseContent = licenseContent; }
    public String getLicenseStatus() { return licenseStatus; }
    public void setLicenseStatus(String licenseStatus) { this.licenseStatus = licenseStatus; }
    public java.util.Date getStartTime() { return startTime; }
    public void setStartTime(java.util.Date startTime) { this.startTime = startTime; }
    public java.util.Date getExpireTime() { return expireTime; }
    public void setExpireTime(java.util.Date expireTime) { this.expireTime = expireTime; }

}
