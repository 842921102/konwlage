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
import com.ruoyi.kb.model.domain.KbModelProvider;
import com.ruoyi.kb.model.service.IKbModelProviderService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
@RestController
@RequestMapping("/kb/model/provider")
public class KbModelProviderController extends BaseController {
    @Autowired private IKbModelProviderService service;
    @PreAuthorize("@ss.hasPermi('kb:modelProvider:list')")
    @GetMapping("/list")
    public TableDataInfo list(KbModelProvider query) { startPage(); return getDataTable(service.selectKbModelProviderList(query)); }
    @PreAuthorize("@ss.hasPermi('kb:modelProvider:export')")
    @Log(title = "模型供应商", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, KbModelProvider query) {
        ExcelUtil<KbModelProvider> util = new ExcelUtil<>(KbModelProvider.class);
        util.exportExcel(response, service.selectKbModelProviderList(query), "模型供应商");
    }
    @PreAuthorize("@ss.hasPermi('kb:modelProvider:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) { return success(service.selectKbModelProviderById(id)); }
    @PreAuthorize("@ss.hasPermi('kb:modelProvider:add')")
    @Log(title = "模型供应商", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody KbModelProvider entity) { entity.setCreateBy(getUsername()); return toAjax(service.insertKbModelProvider(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:modelProvider:edit')")
    @Log(title = "模型供应商", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody KbModelProvider entity) { entity.setUpdateBy(getUsername()); return toAjax(service.updateKbModelProvider(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:modelProvider:remove')")
    @Log(title = "模型供应商", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) { return toAjax(service.deleteKbModelProviderByIds(ids)); }
}
