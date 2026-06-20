package com.ruoyi.kb.dify.controller;

import java.util.List;
import java.util.stream.Collectors;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.kb.dify.domain.KbAiEngineConfigVo;
import com.ruoyi.kb.dify.service.DifyConfigService;
import com.ruoyi.kb.model.domain.KbDifyConfig;
import com.ruoyi.kb.model.service.IKbDifyConfigService;

/**
 * AI engine config API. Keys are stored server-side only.
 */
@RestController
@RequestMapping({"/kb/ai-engine/config", "/kb/dify/config"})
public class KbAiEngineConfigController extends BaseController {
    @Autowired
    private IKbDifyConfigService configService;
    @Autowired
    private DifyConfigService aiEngineConfigService;

    @PreAuthorize("@ss.hasPermi('kb:difyConfig:list')")
    @GetMapping("/list")
    public TableDataInfo list(KbDifyConfig query) {
        startPage();
        List<KbDifyConfig> list = configService.selectKbDifyConfigList(query);
        List<KbAiEngineConfigVo> views = list.stream()
            .map(aiEngineConfigService::toView)
            .collect(Collectors.toList());
        return getDataTable(views);
    }

    @PreAuthorize("@ss.hasPermi('kb:difyConfig:export')")
    @Log(title = "AI engine config", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, KbDifyConfig query) {
        List<KbDifyConfig> list = configService.selectKbDifyConfigList(query);
        for (KbDifyConfig item : list) {
            item.setApiKey(StringUtils.isNotEmpty(item.getApiKey()) ? "******" : "");
            item.setDatasetApiKey(StringUtils.isNotEmpty(item.getDatasetApiKey()) ? "******" : "");
        }
        ExcelUtil<KbDifyConfig> util = new ExcelUtil<>(KbDifyConfig.class);
        util.exportExcel(response, list, "AI engine config");
    }

    @GetMapping("/active")
    public AjaxResult active() {
        return success(aiEngineConfigService.getEnabledConfigView());
    }

    @PreAuthorize("@ss.hasPermi('kb:difyConfig:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(aiEngineConfigService.toView(configService.selectKbDifyConfigById(id)));
    }

    @PreAuthorize("@ss.hasPermi('kb:difyConfig:add')")
    @Log(title = "AI engine config", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody KbDifyConfig entity) {
        if (StringUtils.isEmpty(entity.getApiKey())) {
            return error("\u8bf7\u586b\u5199 Chat \u5e94\u7528 API Key");
        }
        if (StringUtils.isEmpty(entity.getDatasetApiKey())) {
            return error("\u8bf7\u586b\u5199\u77e5\u8bc6\u5e93 Service API Key");
        }
        entity.setCreateBy(getUsername());
        if (entity.getStatus() == null) {
            entity.setStatus("1");
        }
        return toAjax(configService.insertKbDifyConfig(entity));
    }

    @PreAuthorize("@ss.hasPermi('kb:difyConfig:edit')")
    @Log(title = "AI engine config", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody KbDifyConfig entity) {
        aiEngineConfigService.preserveApiKeyOnUpdate(entity);
        entity.setUpdateBy(getUsername());
        return toAjax(configService.updateKbDifyConfig(entity));
    }

    @PreAuthorize("@ss.hasPermi('kb:difyConfig:remove')")
    @Log(title = "AI engine config", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(configService.deleteKbDifyConfigByIds(ids));
    }

    @PreAuthorize("@ss.hasPermi('kb:difyConfig:edit')")
    @PostMapping("/test/{id}")
    public AjaxResult testConnection(@PathVariable Long id) {
        String message = aiEngineConfigService.testConnection(id);
        return success(message);
    }

    @PreAuthorize("@ss.hasPermi('kb:difyConfig:edit')")
    @PutMapping("/enable/{id}")
    public AjaxResult enable(@PathVariable Long id) {
        aiEngineConfigService.enableConfig(id, getUsername());
        return success("\u5df2\u542f\u7528\u8be5\u914d\u7f6e");
    }
}
