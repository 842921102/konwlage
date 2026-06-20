package com.ruoyi.kb.system.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.kb.system.domain.KbStorageConfig;
import com.ruoyi.kb.system.service.IKbStorageConfigService;

@RestController
@RequestMapping("/kb/system/storage")
public class KbStorageConfigController extends BaseController {
    @Autowired
    private IKbStorageConfigService storageConfigService;

    @PreAuthorize("@ss.hasPermi('kb:storage:query')")
    @GetMapping("/config")
    public AjaxResult getConfig() {
        return success(storageConfigService.getActiveConfigMasked());
    }

    @PreAuthorize("@ss.hasPermi('kb:storage:edit')")
    @Log(title = "Storage config", businessType = BusinessType.UPDATE)
    @PutMapping("/config")
    public AjaxResult saveConfig(@RequestBody KbStorageConfig config) {
        return toAjax(storageConfigService.saveConfig(config, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('kb:storage:edit')")
    @PostMapping("/test")
    public AjaxResult test(@RequestBody KbStorageConfig config) {
        return storageConfigService.testConnection(config) ? success("Connection OK") : error("Connection failed");
    }
}
