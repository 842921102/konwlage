package com.ruoyi.kb.audit.controller;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.kb.audit.domain.KbAuditLog;
import com.ruoyi.kb.audit.service.IKbAuditLogService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
@RestController
@RequestMapping("/kb/audit/log")
public class KbAuditLogController extends BaseController {
    @Autowired private IKbAuditLogService service;
    @PreAuthorize("@ss.hasPermi('kb:auditLog:list')")
    @GetMapping("/list")
    public TableDataInfo list(KbAuditLog query) { startPage(); return getDataTable(service.selectKbAuditLogList(query)); }
    @PreAuthorize("@ss.hasPermi('kb:auditLog:export')")
    @Log(title = "扩展审计日志", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, KbAuditLog query) {
        ExcelUtil<KbAuditLog> util = new ExcelUtil<>(KbAuditLog.class);
        util.exportExcel(response, service.selectKbAuditLogList(query), "扩展审计日志");
    }
    @PreAuthorize("@ss.hasPermi('kb:auditLog:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) { return success(service.selectKbAuditLogById(id)); }
    @PreAuthorize("@ss.hasPermi('kb:auditLog:add')")
    @Log(title = "扩展审计日志", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody KbAuditLog entity) { entity.setCreateBy(getUsername()); return toAjax(service.insertKbAuditLog(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:auditLog:edit')")
    @Log(title = "扩展审计日志", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody KbAuditLog entity) { entity.setUpdateBy(getUsername()); return toAjax(service.updateKbAuditLog(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:auditLog:remove')")
    @Log(title = "扩展审计日志", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) { return toAjax(service.deleteKbAuditLogByIds(ids)); }
}
