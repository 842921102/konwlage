package com.ruoyi.kb.document.controller;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.kb.document.domain.KbParseTask;
import com.ruoyi.kb.document.service.IKbParseTaskService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
@RestController
@RequestMapping("/kb/document/parseTask")
public class KbParseTaskController extends BaseController {
    @Autowired private IKbParseTaskService service;
    @PreAuthorize("@ss.hasPermi('kb:parseTask:list')")
    @GetMapping("/list")
    public TableDataInfo list(KbParseTask query) { startPage(); return getDataTable(service.selectKbParseTaskList(query)); }
    @PreAuthorize("@ss.hasPermi('kb:parseTask:export')")
    @Log(title = "解析任务", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, KbParseTask query) {
        ExcelUtil<KbParseTask> util = new ExcelUtil<>(KbParseTask.class);
        util.exportExcel(response, service.selectKbParseTaskList(query), "解析任务");
    }
    @PreAuthorize("@ss.hasPermi('kb:parseTask:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) { return success(service.selectKbParseTaskById(id)); }
    @PreAuthorize("@ss.hasPermi('kb:parseTask:add')")
    @Log(title = "解析任务", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody KbParseTask entity) { entity.setCreateBy(getUsername()); return toAjax(service.insertKbParseTask(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:parseTask:edit')")
    @Log(title = "解析任务", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody KbParseTask entity) { entity.setUpdateBy(getUsername()); return toAjax(service.updateKbParseTask(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:parseTask:remove')")
    @Log(title = "解析任务", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) { return toAjax(service.deleteKbParseTaskByIds(ids)); }
}
