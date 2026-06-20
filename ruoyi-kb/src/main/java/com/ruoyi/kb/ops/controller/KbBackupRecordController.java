package com.ruoyi.kb.ops.controller;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.kb.ops.domain.KbBackupRecord;
import com.ruoyi.kb.ops.service.BackupService;
import com.ruoyi.kb.ops.service.IKbBackupRecordService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
@RestController
@RequestMapping("/kb/ops/backup")
public class KbBackupRecordController extends BaseController {
    @Autowired private IKbBackupRecordService service;
    @Autowired private BackupService backupService;
    @PreAuthorize("@ss.hasPermi('kb:backupRecord:list')")
    @GetMapping("/list")
    public TableDataInfo list(KbBackupRecord query) { startPage(); return getDataTable(service.selectKbBackupRecordList(query)); }
    @PreAuthorize("@ss.hasPermi('kb:backupRecord:export')")
    @Log(title = "备份记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, KbBackupRecord query) {
        ExcelUtil<KbBackupRecord> util = new ExcelUtil<>(KbBackupRecord.class);
        util.exportExcel(response, service.selectKbBackupRecordList(query), "备份记录");
    }
    @PreAuthorize("@ss.hasPermi('kb:backupRecord:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) { return success(service.selectKbBackupRecordById(id)); }
    @PreAuthorize("@ss.hasPermi('kb:backupRecord:add')")
    @Log(title = "备份记录", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody KbBackupRecord entity) { entity.setCreateBy(getUsername()); return toAjax(service.insertKbBackupRecord(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:backupRecord:edit')")
    @Log(title = "备份记录", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody KbBackupRecord entity) { entity.setUpdateBy(getUsername()); return toAjax(service.updateKbBackupRecord(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:backupRecord:remove')")
    @Log(title = "Backup record", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) { return toAjax(service.deleteKbBackupRecordByIds(ids)); }

    @PreAuthorize("@ss.hasPermi('kb:backupRecord:add')")
    @Log(title = "Manual backup", businessType = BusinessType.INSERT)
    @PostMapping("/trigger")
    public AjaxResult trigger(@RequestBody java.util.Map<String, String> body) {
        String scope = body != null ? body.get("backupScope") : "all";
        return success(backupService.manualBackup(scope, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('kb:backupRecord:edit')")
    @PostMapping("/restore/{id}")
    public AjaxResult restore(@PathVariable Long id) {
        return success(backupService.restoreBackup(id, getUsername()));
    }
}
