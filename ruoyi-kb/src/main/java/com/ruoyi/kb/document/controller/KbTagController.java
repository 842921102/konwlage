package com.ruoyi.kb.document.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.kb.document.domain.KbDocumentTag;
import com.ruoyi.kb.document.service.IKbDocumentTagService;
import com.ruoyi.kb.space.domain.KbCategory;
import com.ruoyi.kb.space.service.IKbCategoryService;

@RestController
@RequestMapping("/kb/tag")
public class KbTagController extends BaseController {
    @Autowired
    private IKbDocumentTagService tagService;
    @Autowired
    private IKbCategoryService categoryService;

    @PreAuthorize("@ss.hasPermi('kb:documentTag:list')")
    @GetMapping("/list")
    public TableDataInfo tagList(KbDocumentTag query) {
        startPage();
        return getDataTable(tagService.selectKbDocumentTagList(query));
    }

    @PreAuthorize("@ss.hasPermi('kb:documentTag:query')")
    @GetMapping("/{id}")
    public AjaxResult getTag(@PathVariable Long id) {
        return success(tagService.selectKbDocumentTagById(id));
    }

    @PreAuthorize("@ss.hasPermi('kb:documentTag:add')")
    @Log(title = "文档标签", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult addTag(@RequestBody KbDocumentTag entity) {
        entity.setCreateBy(getUsername());
        return toAjax(tagService.insertKbDocumentTag(entity));
    }

    @PreAuthorize("@ss.hasPermi('kb:documentTag:edit')")
    @Log(title = "文档标签", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult editTag(@RequestBody KbDocumentTag entity) {
        entity.setUpdateBy(getUsername());
        return toAjax(tagService.updateKbDocumentTag(entity));
    }

    @PreAuthorize("@ss.hasPermi('kb:documentTag:remove')")
    @Log(title = "文档标签", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult removeTag(@PathVariable Long[] ids) {
        return toAjax(tagService.deleteKbDocumentTagByIds(ids));
    }

    @GetMapping("/category/list")
    public TableDataInfo categoryList(KbCategory query) {
        startPage();
        return getDataTable(categoryService.selectKbCategoryList(query));
    }

    @GetMapping("/overview")
    public AjaxResult overview() {
        Map<String, Object> data = new HashMap<>();
        data.put("tags", tagService.selectKbDocumentTagList(new KbDocumentTag()));
        data.put("categories", categoryService.selectKbCategoryList(new KbCategory()));
        return success(data);
    }
}
