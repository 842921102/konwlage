package com.ruoyi.kb.permission.controller;

import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.kb.document.domain.KbDocument;
import com.ruoyi.kb.document.mapper.KbDocumentMapper;
import com.ruoyi.kb.permission.service.DocumentPermissionService;
import com.ruoyi.kb.permission.service.KbSpacePermissionService;

@RestController
@RequestMapping("/kb/permission")
public class KbPermissionController extends BaseController {
    @Autowired
    private KbSpacePermissionService spacePermissionService;
    @Autowired
    private DocumentPermissionService documentPermissionService;
    @Autowired
    private KbDocumentMapper documentMapper;

    @GetMapping("/space/{spaceId}")
    public AjaxResult spacePermission(@PathVariable Long spaceId) {
        Long userId = getUserId();
        Map<String, Object> data = new HashMap<>();
        data.put("canView", spacePermissionService.canView(userId, spaceId));
        data.put("canAsk", spacePermissionService.canAsk(userId, spaceId));
        data.put("canUpload", spacePermissionService.canUpload(userId, spaceId));
        data.put("canManage", spacePermissionService.canManage(userId, spaceId));
        return success(data);
    }

    @GetMapping("/document/{documentId}")
    public AjaxResult documentPermission(@PathVariable Long documentId) {
        Long userId = getUserId();
        Map<String, Object> data = new HashMap<>();
        data.put("canView", documentPermissionService.canView(userId, documentId));
        data.put("canDownload", documentPermissionService.canDownload(userId, documentId));
        data.put("canAsk", documentPermissionService.canAsk(userId, documentId));
        data.put("canManage", documentPermissionService.canManage(userId, documentId));
        KbDocument doc = documentMapper.selectKbDocumentById(documentId);
        if (doc != null) {
            data.put("permissionMode", doc.getPermissionMode());
            data.put("visibleScopeLabel", documentPermissionService.visibleScopeLabel(doc));
        }
        return success(data);
    }
}
