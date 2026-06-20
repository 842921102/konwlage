package com.ruoyi.kb.feedback.controller;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.kb.feedback.domain.KbIssue;
import com.ruoyi.kb.feedback.service.IKbIssueService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
@RestController
@RequestMapping("/kb/feedback/issue")
public class KbIssueController extends BaseController {
    @Autowired private IKbIssueService service;
    @PreAuthorize("@ss.hasPermi('kb:issue:list')")
    @GetMapping("/list")
    public TableDataInfo list(KbIssue query) { startPage(); return getDataTable(service.selectKbIssueList(query)); }
    @PreAuthorize("@ss.hasPermi('kb:issue:export')")
    @Log(title = "问题池", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, KbIssue query) {
        ExcelUtil<KbIssue> util = new ExcelUtil<>(KbIssue.class);
        util.exportExcel(response, service.selectKbIssueList(query), "问题池");
    }
    @PreAuthorize("@ss.hasPermi('kb:issue:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) { return success(service.selectKbIssueById(id)); }
    @PreAuthorize("@ss.hasPermi('kb:issue:add')")
    @Log(title = "问题池", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody KbIssue entity) { entity.setCreateBy(getUsername()); return toAjax(service.insertKbIssue(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:issue:edit')")
    @Log(title = "问题池", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody KbIssue entity) { entity.setUpdateBy(getUsername()); return toAjax(service.updateKbIssue(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:issue:remove')")
    @Log(title = "问题池", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) { return toAjax(service.deleteKbIssueByIds(ids)); }
}
