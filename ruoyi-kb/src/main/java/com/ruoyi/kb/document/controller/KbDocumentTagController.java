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
import com.ruoyi.kb.document.domain.KbDocumentTag;
import com.ruoyi.kb.document.service.IKbDocumentTagService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
@RestController
@RequestMapping("/kb/document/tag")
public class KbDocumentTagController extends BaseController {
    @Autowired private IKbDocumentTagService service;
    @PreAuthorize("@ss.hasPermi('kb:documentTag:list')")
    @GetMapping("/list")
    public TableDataInfo list(KbDocumentTag query) { startPage(); return getDataTable(service.selectKbDocumentTagList(query)); }
    @PreAuthorize("@ss.hasPermi('kb:documentTag:export')")
    @Log(title = "文档标签", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, KbDocumentTag query) {
        ExcelUtil<KbDocumentTag> util = new ExcelUtil<>(KbDocumentTag.class);
        util.exportExcel(response, service.selectKbDocumentTagList(query), "文档标签");
    }
    @PreAuthorize("@ss.hasPermi('kb:documentTag:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) { return success(service.selectKbDocumentTagById(id)); }
    @PreAuthorize("@ss.hasPermi('kb:documentTag:add')")
    @Log(title = "文档标签", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody KbDocumentTag entity) { entity.setCreateBy(getUsername()); return toAjax(service.insertKbDocumentTag(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:documentTag:edit')")
    @Log(title = "文档标签", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody KbDocumentTag entity) { entity.setUpdateBy(getUsername()); return toAjax(service.updateKbDocumentTag(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:documentTag:remove')")
    @Log(title = "文档标签", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) { return toAjax(service.deleteKbDocumentTagByIds(ids)); }
}
