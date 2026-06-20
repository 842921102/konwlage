package com.ruoyi.kb.audit.domain;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/** 扩展审计日志 */
public class KbAuditLog extends BaseEntity {
    private static final long serialVersionUID = 1L;

    @Excel(name = "主键")
    private Long id;

    /** 日志类型 */
    @Excel(name = "日志类型")
    private String logType;

    /** 业务ID */
    @Excel(name = "业务ID")
    private Long businessId;

    /** 业务名称 */
    @Excel(name = "业务名称")
    private String businessName;

    /** 用户ID */
    @Excel(name = "用户ID")
    private Long userId;

    /** 用户名称 */
    @Excel(name = "用户名称")
    private String userName;

    /** 部门ID */
    @Excel(name = "部门ID")
    private Long deptId;

    /** 操作内容 */
    @Excel(name = "操作内容")
    private String operation;

    /** IP地址 */
    @Excel(name = "IP地址")
    private String ipaddr;

    /** 浏览器信息 */
    @Excel(name = "浏览器信息")
    private String userAgent;


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getLogType() { return logType; }
    public void setLogType(String logType) { this.logType = logType; }
    public Long getBusinessId() { return businessId; }
    public void setBusinessId(Long businessId) { this.businessId = businessId; }
    public String getBusinessName() { return businessName; }
    public void setBusinessName(String businessName) { this.businessName = businessName; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public Long getDeptId() { return deptId; }
    public void setDeptId(Long deptId) { this.deptId = deptId; }
    public String getOperation() { return operation; }
    public void setOperation(String operation) { this.operation = operation; }
    public String getIpaddr() { return ipaddr; }
    public void setIpaddr(String ipaddr) { this.ipaddr = ipaddr; }
    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }

}
