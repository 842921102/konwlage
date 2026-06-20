package com.ruoyi.kb.model.controller;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.kb.model.domain.KbModelConfig;
import com.ruoyi.kb.model.service.IKbModelConfigService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
@RestController
@RequestMapping("/kb/model/config")
public class KbModelConfigController extends BaseController {
    @Autowired private IKbModelConfigService service;
    @PreAuthorize("@ss.hasPermi('kb:modelConfig:list')")
    @GetMapping("/list")
    public TableDataInfo list(KbModelConfig query) { startPage(); return getDataTable(service.selectKbModelConfigList(query)); }
    @PreAuthorize("@ss.hasPermi('kb:modelConfig:export')")
    @Log(title = "模型配置", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, KbModelConfig query) {
        ExcelUtil<KbModelConfig> util = new ExcelUtil<>(KbModelConfig.class);
        util.exportExcel(response, service.selectKbModelConfigList(query), "模型配置");
    }
    @PreAuthorize("@ss.hasPermi('kb:modelConfig:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) { return success(service.selectKbModelConfigById(id)); }
    @PreAuthorize("@ss.hasPermi('kb:modelConfig:add')")
    @Log(title = "模型配置", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody KbModelConfig entity) { entity.setCreateBy(getUsername()); return toAjax(service.insertKbModelConfig(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:modelConfig:edit')")
    @Log(title = "模型配置", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody KbModelConfig entity) { entity.setUpdateBy(getUsername()); return toAjax(service.updateKbModelConfig(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:modelConfig:remove')")
    @Log(title = "模型配置", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) { return toAjax(service.deleteKbModelConfigByIds(ids)); }
}
