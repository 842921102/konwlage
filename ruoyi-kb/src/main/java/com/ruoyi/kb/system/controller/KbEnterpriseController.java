package com.ruoyi.kb.system.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.kb.system.domain.KbEnterprise;
import com.ruoyi.kb.system.service.IKbEnterpriseService;

@RestController
@RequestMapping("/kb/system/enterprise")
public class KbEnterpriseController extends BaseController {
    @Autowired
    private IKbEnterpriseService service;

    @GetMapping("/info")
    public AjaxResult info() {
        KbEnterprise enterprise = service.selectKbEnterpriseFirst();
        return success(enterprise);
    }

    @PreAuthorize("@ss.hasPermi('kb:enterprise:list')")
    @GetMapping("/list")
    public AjaxResult list(KbEnterprise query) {
        List<KbEnterprise> list = service.selectKbEnterpriseList(query);
        return success(list);
    }

    @PreAuthorize("@ss.hasPermi('kb:enterprise:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(service.selectKbEnterpriseById(id));
    }

    @PreAuthorize("@ss.hasPermi('kb:enterprise:add')")
    @Log(title = "企业信息", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody KbEnterprise entity) {
        entity.setCreateBy(getUsername());
        return toAjax(service.insertKbEnterprise(entity));
    }

    @PreAuthorize("@ss.hasPermi('kb:enterprise:edit')")
    @Log(title = "企业信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody KbEnterprise entity) {
        entity.setUpdateBy(getUsername());
        return toAjax(service.updateKbEnterprise(entity));
    }

    @PreAuthorize("@ss.hasPermi('kb:enterprise:remove')")
    @Log(title = "企业信息", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(service.deleteKbEnterpriseByIds(ids));
    }
}
