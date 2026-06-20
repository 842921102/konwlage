package com.ruoyi.kb.license.controller;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.kb.license.domain.KbLicense;
import com.ruoyi.kb.license.service.IKbLicenseService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
@RestController
@RequestMapping("/kb/license/info")
public class KbLicenseController extends BaseController {
    @Autowired private IKbLicenseService service;
    @PreAuthorize("@ss.hasPermi('kb:license:list')")
    @GetMapping("/list")
    public TableDataInfo list(KbLicense query) { startPage(); return getDataTable(service.selectKbLicenseList(query)); }
    @PreAuthorize("@ss.hasPermi('kb:license:export')")
    @Log(title = "授权信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, KbLicense query) {
        ExcelUtil<KbLicense> util = new ExcelUtil<>(KbLicense.class);
        util.exportExcel(response, service.selectKbLicenseList(query), "授权信息");
    }
    @PreAuthorize("@ss.hasPermi('kb:license:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) { return success(service.selectKbLicenseById(id)); }
    @PreAuthorize("@ss.hasPermi('kb:license:add')")
    @Log(title = "授权信息", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody KbLicense entity) { entity.setCreateBy(getUsername()); return toAjax(service.insertKbLicense(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:license:edit')")
    @Log(title = "授权信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody KbLicense entity) { entity.setUpdateBy(getUsername()); return toAjax(service.updateKbLicense(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:license:remove')")
    @Log(title = "授权信息", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) { return toAjax(service.deleteKbLicenseByIds(ids)); }
}
