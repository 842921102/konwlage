package com.ruoyi.kb.ops.controller;

import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.kb.license.service.LicenseService;
import com.ruoyi.kb.ops.domain.KbVersionInfo;
import com.ruoyi.kb.ops.mapper.KbVersionInfoMapper;
import com.ruoyi.kb.system.domain.KbEnterprise;
import com.ruoyi.kb.system.service.IKbEnterpriseService;

@RestController
@RequestMapping("/kb/ops/version")
public class KbVersionController extends BaseController {
    @Autowired
    private KbVersionInfoMapper versionInfoMapper;
    @Autowired
    private IKbEnterpriseService enterpriseService;
    @Autowired
    private LicenseService licenseService;

    @GetMapping("/info")
    public AjaxResult info() {
        KbVersionInfo version = versionInfoMapper.selectCurrentKbVersionInfo();
        KbEnterprise enterprise = enterpriseService.selectKbEnterpriseFirst();
        Map<String, Object> data = new HashMap<>();
        data.put("version", version);
        data.put("enterprise", enterprise);
        data.put("javaVersion", System.getProperty("java.version"));
        data.put("licenseStatus", licenseService.getLicenseInfo().get("licenseStatus"));
        data.put("deploymentDesc", deploymentDesc(enterprise != null ? enterprise.getDeploymentType() : null));
        return success(data);
    }

    @PreAuthorize("@ss.hasPermi('kb:version:query')")
    @GetMapping("/current")
    public AjaxResult current() {
        return success(versionInfoMapper.selectCurrentKbVersionInfo());
    }

    private String deploymentDesc(String type) {
        if ("intranet".equals(type)) {
            return "Intranet deployment";
        }
        if ("offline".equals(type)) {
            return "Fully offline deployment";
        }
        return "Customer cloud private deployment";
    }
}
