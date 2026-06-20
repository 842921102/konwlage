package com.ruoyi.kb.system.domain;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/** 企业信息 */
public class KbEnterprise extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long id;

    @Excel(name = "企业名称")
    private String enterpriseName;

    @Excel(name = "统一社会信用代码")
    private String creditCode;

    @Excel(name = "联系人")
    private String contactName;

    @Excel(name = "联系电话")
    private String contactPhone;

    @Excel(name = "企业Logo")
    private String logoUrl;

    @Excel(name = "系统名称")
    private String systemName;

    private String loginTitle;
    private String copyrightInfo;
    private String loginBgUrl;
    private String themeColor;
    private String homeDesc;

    /** 登录页底部说明 */
    private String loginFooterTip;

    @Excel(name = "部署类型")
    private String deploymentType;

    @Excel(name = "状态")
    private String status;

    private String delFlag;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getEnterpriseName() { return enterpriseName; }
    public void setEnterpriseName(String enterpriseName) { this.enterpriseName = enterpriseName; }
    public String getCreditCode() { return creditCode; }
    public void setCreditCode(String creditCode) { this.creditCode = creditCode; }
    public String getContactName() { return contactName; }
    public void setContactName(String contactName) { this.contactName = contactName; }
    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }
    public String getLogoUrl() { return logoUrl; }
    public void setLogoUrl(String logoUrl) { this.logoUrl = logoUrl; }
    public String getSystemName() { return systemName; }
    public void setSystemName(String systemName) { this.systemName = systemName; }
    public String getLoginTitle() { return loginTitle; }
    public void setLoginTitle(String loginTitle) { this.loginTitle = loginTitle; }
    public String getCopyrightInfo() { return copyrightInfo; }
    public void setCopyrightInfo(String copyrightInfo) { this.copyrightInfo = copyrightInfo; }
    public String getLoginBgUrl() { return loginBgUrl; }
    public void setLoginBgUrl(String loginBgUrl) { this.loginBgUrl = loginBgUrl; }
    public String getThemeColor() { return themeColor; }
    public void setThemeColor(String themeColor) { this.themeColor = themeColor; }
    public String getHomeDesc() { return homeDesc; }
    public void setHomeDesc(String homeDesc) { this.homeDesc = homeDesc; }
    public String getLoginFooterTip() { return loginFooterTip; }
    public void setLoginFooterTip(String loginFooterTip) { this.loginFooterTip = loginFooterTip; }
    public String getDeploymentType() { return deploymentType; }
    public void setDeploymentType(String deploymentType) { this.deploymentType = deploymentType; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDelFlag() { return delFlag; }
    public void setDelFlag(String delFlag) { this.delFlag = delFlag; }
}
