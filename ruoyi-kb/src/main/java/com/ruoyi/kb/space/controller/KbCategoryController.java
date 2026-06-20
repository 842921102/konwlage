package com.ruoyi.kb.space.controller;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.kb.space.domain.KbCategory;
import com.ruoyi.kb.space.service.IKbCategoryService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
@RestController
@RequestMapping("/kb/space/category")
public class KbCategoryController extends BaseController {
    @Autowired private IKbCategoryService service;
    @PreAuthorize("@ss.hasPermi('kb:category:list')")
    @GetMapping("/list")
    public TableDataInfo list(KbCategory query) { startPage(); return getDataTable(service.selectKbCategoryList(query)); }
    @PreAuthorize("@ss.hasPermi('kb:category:export')")
    @Log(title = "知识分类", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, KbCategory query) {
        ExcelUtil<KbCategory> util = new ExcelUtil<>(KbCategory.class);
        util.exportExcel(response, service.selectKbCategoryList(query), "知识分类");
    }
    @PreAuthorize("@ss.hasPermi('kb:category:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) { return success(service.selectKbCategoryById(id)); }
    @PreAuthorize("@ss.hasPermi('kb:category:add')")
    @Log(title = "知识分类", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody KbCategory entity) { entity.setCreateBy(getUsername()); return toAjax(service.insertKbCategory(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:category:edit')")
    @Log(title = "知识分类", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody KbCategory entity) { entity.setUpdateBy(getUsername()); return toAjax(service.updateKbCategory(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:category:remove')")
    @Log(title = "知识分类", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) { return toAjax(service.deleteKbCategoryByIds(ids)); }
}
