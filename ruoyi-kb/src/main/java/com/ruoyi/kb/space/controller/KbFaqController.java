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
import com.ruoyi.kb.space.domain.KbFaq;
import com.ruoyi.kb.space.service.IKbFaqService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
@RestController
@RequestMapping("/kb/space/faq")
public class KbFaqController extends BaseController {
    @Autowired private IKbFaqService service;
    @PreAuthorize("@ss.hasPermi('kb:faq:list')")
    @GetMapping("/list")
    public TableDataInfo list(KbFaq query) { startPage(); return getDataTable(service.selectKbFaqList(query)); }
    @PreAuthorize("@ss.hasPermi('kb:faq:export')")
    @Log(title = "FAQ", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, KbFaq query) {
        ExcelUtil<KbFaq> util = new ExcelUtil<>(KbFaq.class);
        util.exportExcel(response, service.selectKbFaqList(query), "FAQ");
    }
    @PreAuthorize("@ss.hasPermi('kb:faq:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) { return success(service.selectKbFaqById(id)); }
    @PreAuthorize("@ss.hasPermi('kb:faq:add')")
    @Log(title = "FAQ", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody KbFaq entity) { entity.setCreateBy(getUsername()); return toAjax(service.insertKbFaq(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:faq:edit')")
    @Log(title = "FAQ", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody KbFaq entity) { entity.setUpdateBy(getUsername()); return toAjax(service.updateKbFaq(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:faq:remove')")
    @Log(title = "FAQ", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) { return toAjax(service.deleteKbFaqByIds(ids)); }
}
