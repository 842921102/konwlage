package com.ruoyi.kb.qa.controller;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.kb.qa.domain.KbChatReference;
import com.ruoyi.kb.qa.service.IKbChatReferenceService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
@RestController
@RequestMapping("/kb/qa/reference")
public class KbChatReferenceController extends BaseController {
    @Autowired private IKbChatReferenceService service;
    @PreAuthorize("@ss.hasPermi('kb:chatReference:list')")
    @GetMapping("/list")
    public TableDataInfo list(KbChatReference query) { startPage(); return getDataTable(service.selectKbChatReferenceList(query)); }
    @PreAuthorize("@ss.hasPermi('kb:chatReference:export')")
    @Log(title = "引用来源", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, KbChatReference query) {
        ExcelUtil<KbChatReference> util = new ExcelUtil<>(KbChatReference.class);
        util.exportExcel(response, service.selectKbChatReferenceList(query), "引用来源");
    }
    @PreAuthorize("@ss.hasPermi('kb:chatReference:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) { return success(service.selectKbChatReferenceById(id)); }
    @PreAuthorize("@ss.hasPermi('kb:chatReference:add')")
    @Log(title = "引用来源", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody KbChatReference entity) { entity.setCreateBy(getUsername()); return toAjax(service.insertKbChatReference(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:chatReference:edit')")
    @Log(title = "引用来源", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody KbChatReference entity) { entity.setUpdateBy(getUsername()); return toAjax(service.updateKbChatReference(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:chatReference:remove')")
    @Log(title = "引用来源", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) { return toAjax(service.deleteKbChatReferenceByIds(ids)); }
}
