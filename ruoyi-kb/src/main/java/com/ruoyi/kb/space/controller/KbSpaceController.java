package com.ruoyi.kb.space.controller;

import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.kb.space.domain.KbSpace;
import com.ruoyi.kb.space.service.IKbSpaceService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

@RestController
@RequestMapping("/kb/space/space")
public class KbSpaceController extends BaseController {
    @Autowired
    private IKbSpaceService service;

    @PreAuthorize("@ss.hasPermi('kb:space:list')")
    @GetMapping("/list")
    public TableDataInfo list(KbSpace query) {
        startPage();
        return getDataTable(service.selectKbSpaceListForUser(getUserId(), query));
    }

    @GetMapping("/uploadable")
    public AjaxResult uploadable(KbSpace query) {
        if (query == null) {
            query = new KbSpace();
        }
        query.setStatus("0");
        return success(service.selectKbSpaceListForUpload(getUserId(), query));
    }

    @GetMapping("/accessible")
    public AjaxResult accessible() {
        return success(service.listAccessibleSpacesWithMeta(getUserId()));
    }

    @GetMapping("/{id}/permissions")
    public AjaxResult permissions(@PathVariable Long id) {
        return success(service.getSpacePermissionsForUser(getUserId(), id));
    }

    @PreAuthorize("@ss.hasPermi('kb:space:export')")
    @Log(title = "知识空间", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, KbSpace query) {
        ExcelUtil<KbSpace> util = new ExcelUtil<>(KbSpace.class);
        util.exportExcel(response, service.selectKbSpaceList(query), "知识空间");
    }

    @PreAuthorize("@ss.hasPermi('kb:space:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(service.selectKbSpaceById(id));
    }

    @PreAuthorize("@ss.hasPermi('kb:space:add')")
    @Log(title = "知识空间", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody Map<String, Object> body) {
        KbSpace entity = mapSpace(body);
        entity.setCreateBy(getUsername());
        boolean syncDify = Boolean.TRUE.equals(body.get("syncDify"));
        return toAjax(service.insertKbSpaceWithDify(entity, syncDify));
    }

    @PreAuthorize("@ss.hasPermi('kb:space:edit')")
    @Log(title = "知识空间", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody KbSpace entity) {
        entity.setUpdateBy(getUsername());
        return toAjax(service.updateKbSpace(entity));
    }

    @PreAuthorize("@ss.hasPermi('kb:space:remove')")
    @Log(title = "知识空间", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(service.deleteKbSpaceByIds(ids));
    }

    @PreAuthorize("@ss.hasPermi('kb:space:edit')")
    @Log(title = "同步Dify知识库", businessType = BusinessType.UPDATE)
    @PostMapping("/sync-dify/{id}")
    public AjaxResult syncDify(@PathVariable Long id) {
        return success(service.syncToDify(id, getUsername()));
    }

    private KbSpace mapSpace(Map<String, Object> body) {
        KbSpace entity = new KbSpace();
        if (body.get("id") != null) {
            entity.setId(Long.valueOf(body.get("id").toString()));
        }
        if (body.get("spaceName") != null) {
            entity.setSpaceName(body.get("spaceName").toString());
        }
        if (body.get("spaceCode") != null) {
            entity.setSpaceCode(body.get("spaceCode").toString());
        }
        if (body.get("spaceDesc") != null) {
            entity.setSpaceDesc(body.get("spaceDesc").toString());
        }
        if (body.get("categoryId") != null) {
            entity.setCategoryId(Long.valueOf(body.get("categoryId").toString()));
        }
        if (body.get("ownerUserId") != null) {
            entity.setOwnerUserId(Long.valueOf(body.get("ownerUserId").toString()));
        }
        if (body.get("visibleScope") != null) {
            entity.setVisibleScope(body.get("visibleScope").toString());
        }
        if (body.get("status") != null) {
            entity.setStatus(body.get("status").toString());
        }
        if (body.get("sortOrder") != null) {
            entity.setSortOrder(Integer.valueOf(body.get("sortOrder").toString()));
        }
        if (body.get("remark") != null) {
            entity.setRemark(body.get("remark").toString());
        }
        return entity;
    }
}
