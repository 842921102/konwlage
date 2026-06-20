package com.ruoyi.kb.auth.controller;

import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.kb.auth.domain.KbLoginConfig;
import com.ruoyi.kb.auth.service.KbLoginConfigService;

@RestController
@RequestMapping("/kb/login-config")
public class KbLoginConfigController extends BaseController {
    @Autowired
    private KbLoginConfigService loginConfigService;

    @PreAuthorize("@ss.hasPermi('kb:loginConfig:list')")
    @GetMapping("/list")
    public AjaxResult list() {
        return success(loginConfigService.listConfigs());
    }

    @PreAuthorize("@ss.hasPermi('kb:loginConfig:list')")
    @GetMapping("/{provider}")
    public AjaxResult get(@PathVariable String provider) {
        return success(loginConfigService.getConfig(provider));
    }

    @PreAuthorize("@ss.hasPermi('kb:loginConfig:edit')")
    @Log(title = "Login config", businessType = BusinessType.UPDATE, excludeParamNames = { "clientSecret" })
    @PutMapping
    public AjaxResult update(@RequestBody KbLoginConfig config) {
        return toAjax(loginConfigService.updateConfig(config, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('kb:loginConfig:edit')")
    @PostMapping("/test/{provider}")
    public AjaxResult test(@PathVariable String provider) {
        Map<String, Object> result = loginConfigService.testConfig(provider);
        return success(result);
    }
}
