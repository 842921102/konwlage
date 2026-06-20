package com.ruoyi.kb.license.service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.kb.license.domain.KbLicense;
import com.ruoyi.kb.license.mapper.KbLicenseMapper;
import com.ruoyi.kb.license.util.MachineCodeUtil;

@Service
public class LicenseService {
    private static final Logger log = LoggerFactory.getLogger(LicenseService.class);

    @Autowired
    private KbLicenseMapper licenseMapper;

    public String getMachineCode() {
        return MachineCodeUtil.getMachineCode();
    }

    public KbLicense getCurrentLicense() {
        List<KbLicense> list = licenseMapper.selectKbLicenseList(new KbLicense());
        if (list.isEmpty()) {
            return null;
        }
        return list.get(0);
    }

    public Map<String, Object> getLicenseInfo() {
        Map<String, Object> info = new HashMap<>();
        KbLicense license = getCurrentLicense();
        info.put("machineCode", getMachineCode());
        if (license == null) {
            info.put("licenseStatus", "invalid");
            info.put("message", "No license configured");
            return info;
        }
        refreshLicenseStatus(license);
        info.put("license", license);
        info.put("licenseStatus", license.getLicenseStatus());
        info.put("expired", "expired".equals(license.getLicenseStatus()));
        return info;
    }

    public boolean verifyLicense(String content) {
        if (StringUtils.isEmpty(content)) {
            return false;
        }
        try {
            JSONObject json = JSON.parseObject(content);
            Date expire = json.getDate("expireTime");
            if (expire != null && expire.before(new Date())) {
                return false;
            }
            return true;
        } catch (Exception e) {
            return content.length() > 10;
        }
    }

    public KbLicense uploadLicense(String content, String username) {
        KbLicense license = parseLicenseContent(content);
        license.setMachineCode(getMachineCode());
        license.setLicenseContent(content);
        license.setCreateBy(username);
        refreshLicenseStatus(license);
        licenseMapper.insertKbLicense(license);
        log.info("License uploaded licenseNo={} status={}", license.getLicenseNo(), license.getLicenseStatus());
        return license;
    }

    public Map<String, Object> loadLicense(String path) {
        Map<String, Object> result = new HashMap<>();
        result.put("loaded", StringUtils.isNotEmpty(path));
        result.put("path", path);
        return result;
    }

    public boolean checkUserLimit(int currentCount) {
        KbLicense license = getCurrentLicense();
        if (license == null || license.getMaxUsers() == null) {
            return true;
        }
        return currentCount < license.getMaxUsers();
    }

    public boolean checkSpaceLimit(int currentCount) {
        KbLicense license = getCurrentLicense();
        if (license == null || license.getMaxSpaces() == null) {
            return true;
        }
        return currentCount < license.getMaxSpaces();
    }

    public boolean checkDocumentLimit(int currentCount) {
        KbLicense license = getCurrentLicense();
        if (license == null || license.getMaxDocuments() == null) {
            return true;
        }
        return currentCount < license.getMaxDocuments();
    }

    public boolean checkExpire() {
        KbLicense license = getCurrentLicense();
        if (license == null) {
            return false;
        }
        refreshLicenseStatus(license);
        return "valid".equals(license.getLicenseStatus());
    }

    public String getLicenseStatusMessage() {
        KbLicense license = getCurrentLicense();
        if (license == null) {
            return "License not configured";
        }
        refreshLicenseStatus(license);
        if ("expired".equals(license.getLicenseStatus())) {
            return "License expired, please contact administrator";
        }
        if ("invalid".equals(license.getLicenseStatus())) {
            return "Invalid license";
        }
        return "License valid";
    }

    private void refreshLicenseStatus(KbLicense license) {
        if (license.getExpireTime() != null && license.getExpireTime().before(new Date())) {
            license.setLicenseStatus("expired");
        } else if (StringUtils.isEmpty(license.getLicenseNo())) {
            license.setLicenseStatus("invalid");
        } else {
            license.setLicenseStatus("valid");
        }
    }

    private KbLicense parseLicenseContent(String content) {
        KbLicense license = new KbLicense();
        try {
            JSONObject json = JSON.parseObject(content);
            license.setLicenseNo(json.getString("licenseNo"));
            license.setEnterpriseName(json.getString("enterpriseName"));
            license.setCreditCode(json.getString("creditCode"));
            license.setLicenseVersion(json.getString("licenseVersion"));
            license.setMaxUsers(json.getInteger("maxUsers"));
            license.setMaxSpaces(json.getInteger("maxSpaces"));
            license.setMaxDocuments(json.getInteger("maxDocuments"));
            license.setStartTime(json.getDate("startTime"));
            license.setExpireTime(json.getDate("expireTime"));
        } catch (Exception e) {
            license.setLicenseNo("LIC-" + System.currentTimeMillis());
            license.setEnterpriseName("Imported License");
            license.setLicenseVersion("v1.0");
            license.setMaxUsers(100);
            license.setMaxSpaces(50);
            license.setMaxDocuments(10000);
            license.setStartTime(new Date());
            license.setExpireTime(new Date(System.currentTimeMillis() + 365L * 24 * 3600 * 1000));
        }
        if (license.getMaxUsers() == null) {
            license.setMaxUsers(100);
        }
        if (license.getMaxSpaces() == null) {
            license.setMaxSpaces(50);
        }
        if (license.getMaxDocuments() == null) {
            license.setMaxDocuments(10000);
        }
        if (license.getExpireTime() == null) {
            license.setExpireTime(new Date(System.currentTimeMillis() + 365L * 24 * 3600 * 1000));
        }
        refreshLicenseStatus(license);
        return license;
    }
}
