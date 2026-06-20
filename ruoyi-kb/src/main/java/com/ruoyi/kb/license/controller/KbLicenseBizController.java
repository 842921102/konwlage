package com.ruoyi.kb.license.controller;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.kb.license.service.LicenseService;

@RestController
@RequestMapping("/kb/license")
public class KbLicenseBizController extends BaseController {
    @Autowired
    private LicenseService licenseService;

    @PreAuthorize("@ss.hasPermi('kb:license:query')")
    @GetMapping("/current")
    public AjaxResult current() {
        return success(licenseService.getLicenseInfo());
    }

    @PreAuthorize("@ss.hasPermi('kb:license:query')")
    @GetMapping("/machine-code")
    public AjaxResult machineCode() {
        Map<String, Object> data = new HashMap<>();
        data.put("machineCode", licenseService.getMachineCode());
        return success(data);
    }

    @PreAuthorize("@ss.hasPermi('kb:license:edit')")
    @Log(title = "License upload", businessType = BusinessType.INSERT)
    @PostMapping("/upload")
    public AjaxResult upload(@RequestBody Map<String, String> body) {
        String content = body.get("content");
        return success(licenseService.uploadLicense(content, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('kb:license:edit')")
    @PostMapping("/upload-file")
    public AjaxResult uploadFile(@RequestParam("file") MultipartFile file) throws Exception {
        String content = new String(file.getBytes(), StandardCharsets.UTF_8);
        return success(licenseService.uploadLicense(content, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('kb:license:query')")
    @PostMapping("/verify")
    public AjaxResult verify(@RequestBody Map<String, String> body) {
        boolean valid = licenseService.verifyLicense(body.get("content"));
        Map<String, Object> data = new HashMap<>();
        data.put("valid", valid);
        return success(data);
    }

    @GetMapping("/status")
    public AjaxResult status() {
        Map<String, Object> data = new HashMap<>();
        data.put("valid", licenseService.checkExpire());
        data.put("message", licenseService.getLicenseStatusMessage());
        return success(data);
    }
}
