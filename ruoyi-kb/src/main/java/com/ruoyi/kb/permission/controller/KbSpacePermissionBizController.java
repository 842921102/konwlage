package com.ruoyi.kb.permission.controller;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.alibaba.fastjson2.JSON;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.kb.permission.domain.PermissionTarget;
import com.ruoyi.kb.permission.service.KbSpacePermissionService;
import com.ruoyi.kb.space.domain.KbSpacePermission;
import com.ruoyi.kb.space.mapper.KbSpacePermissionMapper;

@RestController
@RequestMapping("/kb/space")
public class KbSpacePermissionBizController extends BaseController {
    @Autowired
    private KbSpacePermissionService spacePermissionService;
    @Autowired
    private KbSpacePermissionMapper spacePermissionMapper;

    @PreAuthorize("@ss.hasPermi('kb:space:permission')")
    @GetMapping("/{spaceId}/permissions")
    public AjaxResult list(@PathVariable Long spaceId) {
        if (!spacePermissionService.canManage(getUserId(), spaceId)
            && !spacePermissionService.isEnterpriseAdmin(getUserId())) {
            return error("permission denied");
        }
        return success(spacePermissionService.listBySpaceId(spaceId));
    }

    @PreAuthorize("@ss.hasPermi('kb:space:permission')")
    @Log(title = "Space permission", businessType = BusinessType.UPDATE)
    @PostMapping("/{spaceId}/permissions")
    public AjaxResult save(@PathVariable Long spaceId, @RequestBody Map<String, Object> body) {
        List<PermissionTarget> targets = body.get("targets") != null
            ? JSON.parseArray(JSON.toJSONString(body.get("targets")), PermissionTarget.class)
            : null;
        spacePermissionService.saveSpacePermissions(spaceId, targets, getUserId(), getUsername());
        return success();
    }

    @PreAuthorize("@ss.hasPermi('kb:space:permission')")
    @Log(title = "Space permission", businessType = BusinessType.DELETE)
    @DeleteMapping("/{spaceId}/permissions/{id}")
    public AjaxResult remove(@PathVariable Long spaceId, @PathVariable Long id) {
        if (!spacePermissionService.canManage(getUserId(), spaceId)
            && !spacePermissionService.isEnterpriseAdmin(getUserId())) {
            return error("permission denied");
        }
        KbSpacePermission row = spacePermissionMapper.selectKbSpacePermissionById(id);
        if (row == null || !spaceId.equals(row.getSpaceId())) {
            return error("permission row not found");
        }
        spacePermissionService.revokePermission(id);
        return success();
    }
}
