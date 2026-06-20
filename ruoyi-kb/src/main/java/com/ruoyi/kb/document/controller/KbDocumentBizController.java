package com.ruoyi.kb.document.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.alibaba.fastjson2.JSON;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.kb.document.domain.KbDocument;
import com.ruoyi.kb.document.service.IKbDocumentService;
import com.ruoyi.kb.permission.domain.PermissionTarget;
import com.ruoyi.kb.permission.mapper.KbPermissionUserMapper;
import com.ruoyi.kb.permission.service.DocumentPermissionService;
import com.ruoyi.kb.permission.service.KbSpacePermissionService;

@RestController
@RequestMapping("/kb/document")
public class KbDocumentBizController extends BaseController {
    @Autowired
    private IKbDocumentService documentService;
    @Autowired
    private KbSpacePermissionService permissionService;
    @Autowired
    private DocumentPermissionService documentPermissionService;
    @Autowired
    private KbPermissionUserMapper permissionUserMapper;

    @PreAuthorize("@ss.hasPermi('kb:document:add')")
    @Log(title = "文档上传", businessType = BusinessType.INSERT)
    @PostMapping("/upload")
    public AjaxResult upload(@RequestParam("file") MultipartFile file,
                             @RequestParam Long spaceId,
                             @RequestParam(required = false) Long categoryId,
                             @RequestParam(required = false, defaultValue = "inherit") String permissionMode,
                             @RequestParam(required = false) String permissionTargets) {
        if (!permissionService.canUpload(getUserId(), spaceId)) {
            return error("您暂无该知识库的上传权限");
        }
        List<PermissionTarget> targets = parseTargets(permissionTargets);
        KbDocument document = documentService.uploadDocument(getUserId(), getUsername(), file, spaceId, categoryId,
            permissionMode, targets);
        return success(enrichDocument(document));
    }

    @PreAuthorize("@ss.hasPermi('kb:document:query')")
    @GetMapping("/{id}/parse-status")
    public AjaxResult parseStatus(@PathVariable Long id) {
        if (!documentPermissionService.canManage(getUserId(), id)
            && !documentPermissionService.canView(getUserId(), id)) {
            return error("您暂无该文档的查看权限");
        }
        return success(documentService.refreshParseStatus(id, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('kb:document:query')")
    @GetMapping("/{id}/view")
    public AjaxResult view(@PathVariable Long id) {
        if (!documentPermissionService.canManage(getUserId(), id)
            && !documentPermissionService.canView(getUserId(), id)) {
            return error("您暂无该文档的查看权限");
        }
        return success(documentService.getDocumentView(id, getUserId()));
    }

    @PreAuthorize("@ss.hasPermi('kb:document:query')")
    @GetMapping("/{id}/segments")
    public AjaxResult segments(@PathVariable Long id,
                                 @RequestParam(required = false, defaultValue = "1") Integer page,
                                 @RequestParam(required = false, defaultValue = "10") Integer limit,
                                 @RequestParam(required = false) String keyword) {
        if (!documentPermissionService.canManage(getUserId(), id)
            && !documentPermissionService.canView(getUserId(), id)) {
            return error("您暂无该文档的查看权限");
        }
        return success(documentService.listDocumentSegments(id, getUserId(), page, limit, keyword));
    }

    @PreAuthorize("@ss.hasPermi('kb:document:edit')")
    @Log(title = "文档重新同步", businessType = BusinessType.UPDATE)
    @PostMapping("/{id}/resync")
    public AjaxResult resync(@PathVariable Long id) {
        KbDocument doc = documentService.selectKbDocumentById(id);
        if (doc == null) {
            return error("文档不存在");
        }
        if (!permissionService.canUpload(getUserId(), doc.getSpaceId())
            && !documentPermissionService.canManage(getUserId(), id)) {
            return error("您暂无该文档的操作权限");
        }
        return success(documentService.resyncDocument(id, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('kb:document:edit')")
    @Log(title = "文档发布", businessType = BusinessType.UPDATE)
    @PostMapping("/{id}/publish")
    public AjaxResult publish(@PathVariable Long id) {
        KbDocument doc = documentService.selectKbDocumentById(id);
        if (doc == null) {
            return error("文档不存在");
        }
        if (!documentPermissionService.canManage(getUserId(), id)
            && !permissionService.canManage(getUserId(), doc.getSpaceId())) {
            return error("您暂无该文档的管理权限");
        }
        documentService.publishDocument(id, getUsername());
        return success("发布成功");
    }

    @PreAuthorize("@ss.hasPermi('kb:document:edit')")
    @Log(title = "文档停用", businessType = BusinessType.UPDATE)
    @PostMapping("/{id}/disable")
    public AjaxResult disable(@PathVariable Long id) {
        KbDocument doc = documentService.selectKbDocumentById(id);
        if (doc == null) {
            return error("文档不存在");
        }
        if (!documentPermissionService.canManage(getUserId(), id)
            && !permissionService.canManage(getUserId(), doc.getSpaceId())) {
            return error("您暂无该文档的管理权限");
        }
        documentService.disableDocument(id, getUsername());
        return success("已停用");
    }

    @PreAuthorize("@ss.hasPermi('kb:document:list')")
    @GetMapping("/accessible/list")
    public AjaxResult accessibleList(KbDocument query) {
        List<KbDocument> docs = permissionService.isEnterpriseAdmin(getUserId())
            ? documentService.selectKbDocumentList(query)
            : documentService.selectKbDocumentListForUser(getUserId(), query);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (KbDocument doc : docs) {
            rows.add(enrichDocument(doc));
        }
        return success(rows);
    }

    private List<PermissionTarget> parseTargets(String json) {
        if (StringUtils.isEmpty(json)) {
            return null;
        }
        return JSON.parseArray(json, PermissionTarget.class);
    }

    private Map<String, Object> enrichDocument(KbDocument doc) {
        Map<String, Object> row = new HashMap<>();
        row.put("id", doc.getId());
        row.put("spaceId", doc.getSpaceId());
        row.put("docName", doc.getDocName());
        row.put("docType", doc.getDocType());
        row.put("parseStatus", doc.getParseStatus());
        row.put("publishStatus", doc.getPublishStatus());
        row.put("permissionMode", doc.getPermissionMode());
        row.put("visibleScopeLabel", documentPermissionService.visibleScopeLabel(doc));
        row.put("uploadUserId", doc.getUploadUserId());
        row.put("uploadUserName", doc.getUploadUserId() != null
            ? permissionUserMapper.selectNickNameByUserId(doc.getUploadUserId()) : null);
        row.put("canManage", documentPermissionService.canManage(getUserId(), doc.getId()));
        row.put("canView", documentPermissionService.canView(getUserId(), doc.getId()));
        row.put("aiIndexed", StringUtils.isNotEmpty(doc.getDifyDocumentId()));
        row.put("failReason", doc.getFailReason());
        row.put("parseProgress", doc.getParseProgress());
        row.put("parseStage", doc.getParseStage());
        row.put("parseStageLabel", doc.getParseStageLabel());
        row.put("updateTime", doc.getUpdateTime());
        row.put("createTime", doc.getCreateTime());
        return row;
    }
}
