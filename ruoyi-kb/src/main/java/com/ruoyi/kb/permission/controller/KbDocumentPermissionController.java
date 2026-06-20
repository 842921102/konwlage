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
import com.ruoyi.kb.document.domain.KbDocument;
import com.ruoyi.kb.document.mapper.KbDocumentMapper;
import com.ruoyi.kb.permission.domain.KbDocumentPermission;
import com.ruoyi.kb.permission.domain.PermissionTarget;
import com.ruoyi.kb.permission.mapper.KbDocumentPermissionMapper;
import com.ruoyi.kb.permission.service.DocumentPermissionService;

@RestController
@RequestMapping("/kb/document")
public class KbDocumentPermissionController extends BaseController {
    @Autowired
    private DocumentPermissionService documentPermissionService;
    @Autowired
    private KbDocumentPermissionMapper documentPermissionMapper;
    @Autowired
    private KbDocumentMapper documentMapper;

    @PreAuthorize("@ss.hasPermi('kb:document:permission')")
    @GetMapping("/{documentId}/permissions")
    public AjaxResult list(@PathVariable Long documentId) {
        KbDocument doc = documentMapper.selectKbDocumentById(documentId);
        if (doc == null) {
            return error("document not found");
        }
        if (!documentPermissionService.canManage(getUserId(), documentId)) {
            return error("permission denied");
        }
        Map<String, Object> data = new java.util.HashMap<>();
        data.put("permissionMode", doc.getPermissionMode());
        data.put("permissions", documentPermissionService.listByDocumentId(documentId));
        return success(data);
    }

    @PreAuthorize("@ss.hasPermi('kb:document:permission')")
    @Log(title = "Document permission", businessType = BusinessType.UPDATE)
    @PostMapping("/{documentId}/permissions")
    public AjaxResult save(@PathVariable Long documentId, @RequestBody Map<String, Object> body) {
        String permissionMode = body.get("permissionMode") != null ? body.get("permissionMode").toString() : "inherit";
        List<PermissionTarget> targets = body.get("targets") != null
            ? JSON.parseArray(JSON.toJSONString(body.get("targets")), PermissionTarget.class)
            : null;
        documentPermissionService.saveDocumentPermission(documentId, permissionMode, targets, getUserId(), getUsername());
        return success();
    }

    @PreAuthorize("@ss.hasPermi('kb:document:permission')")
    @Log(title = "Document permission", businessType = BusinessType.DELETE)
    @DeleteMapping("/{documentId}/permissions/{id}")
    public AjaxResult remove(@PathVariable Long documentId, @PathVariable Long id) {
        if (!documentPermissionService.canManage(getUserId(), documentId)) {
            return error("permission denied");
        }
        KbDocumentPermission row = documentPermissionMapper.selectKbDocumentPermissionById(id);
        if (row == null || !documentId.equals(row.getDocumentId())) {
            return error("permission row not found");
        }
        documentPermissionMapper.deleteKbDocumentPermissionById(id);
        return success();
    }
}
