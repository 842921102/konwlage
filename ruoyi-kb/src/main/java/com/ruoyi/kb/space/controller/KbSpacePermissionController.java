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
import com.ruoyi.kb.space.domain.KbSpacePermission;
import com.ruoyi.kb.space.service.IKbSpacePermissionService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
@RestController
@RequestMapping("/kb/space/permission")
public class KbSpacePermissionController extends BaseController {
    @Autowired private IKbSpacePermissionService service;
    @PreAuthorize("@ss.hasPermi('kb:spacePermission:list')")
    @GetMapping("/list")
    public TableDataInfo list(KbSpacePermission query) { startPage(); return getDataTable(service.selectKbSpacePermissionList(query)); }
    @PreAuthorize("@ss.hasPermi('kb:spacePermission:export')")
    @Log(title = "空间权限", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, KbSpacePermission query) {
        ExcelUtil<KbSpacePermission> util = new ExcelUtil<>(KbSpacePermission.class);
        util.exportExcel(response, service.selectKbSpacePermissionList(query), "空间权限");
    }
    @PreAuthorize("@ss.hasPermi('kb:spacePermission:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) { return success(service.selectKbSpacePermissionById(id)); }
    @PreAuthorize("@ss.hasPermi('kb:spacePermission:add')")
    @Log(title = "空间权限", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody KbSpacePermission entity) { entity.setCreateBy(getUsername()); return toAjax(service.insertKbSpacePermission(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:spacePermission:edit')")
    @Log(title = "空间权限", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody KbSpacePermission entity) { entity.setUpdateBy(getUsername()); return toAjax(service.updateKbSpacePermission(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:spacePermission:remove')")
    @Log(title = "空间权限", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) { return toAjax(service.deleteKbSpacePermissionByIds(ids)); }
}
