package com.ruoyi.kb.document.controller;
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
import com.ruoyi.kb.document.domain.KbDocument;
import com.ruoyi.kb.document.service.IKbDocumentService;
import com.ruoyi.kb.permission.service.DocumentPermissionService;
import com.ruoyi.kb.permission.service.KbSpacePermissionService;
import com.ruoyi.kb.permission.mapper.KbPermissionUserMapper;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
@RestController
@RequestMapping("/kb/document/document")
public class KbDocumentController extends BaseController {
    @Autowired private IKbDocumentService service;
    @Autowired private KbSpacePermissionService permissionService;
    @Autowired private DocumentPermissionService documentPermissionService;
    @Autowired private KbPermissionUserMapper permissionUserMapper;
    @PreAuthorize("@ss.hasPermi('kb:document:list')")
    @GetMapping("/list")
    public TableDataInfo list(KbDocument query) {
        startPage();
        List<KbDocument> rows = permissionService.isEnterpriseAdmin(getUserId())
            ? service.selectKbDocumentList(query)
            : service.selectKbDocumentListForUser(getUserId(), query);
        enrichDocuments(rows, getUserId());
        return getDataTable(rows);
    }

    private void enrichDocuments(List<KbDocument> rows, Long userId) {
        for (KbDocument doc : rows) {
            doc.setVisibleScopeLabel(documentPermissionService.visibleScopeLabel(doc));
            if (doc.getUploadUserId() != null) {
                doc.setUploadUserName(permissionUserMapper.selectNickNameByUserId(doc.getUploadUserId()));
            }
            doc.setCanManageFlag(documentPermissionService.canManage(userId, doc.getId()));
            service.enrichParseProgress(doc);
        }
    }
    @PreAuthorize("@ss.hasPermi('kb:document:export')")
    @Log(title = "文档", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, KbDocument query) {
        ExcelUtil<KbDocument> util = new ExcelUtil<>(KbDocument.class);
        util.exportExcel(response, service.selectKbDocumentList(query), "文档");
    }
    @PreAuthorize("@ss.hasPermi('kb:document:query')")
    @GetMapping("/{id}/view")
    public AjaxResult view(@PathVariable Long id) {
        if (!documentPermissionService.canView(getUserId(), id)) {
            return error("您暂无该文档的查看权限");
        }
        return success(service.getDocumentView(id, getUserId()));
    }

    @PreAuthorize("@ss.hasPermi('kb:document:query')")
    @GetMapping("/{id}/segments")
    public AjaxResult segments(@PathVariable Long id,
                                 @RequestParam(required = false, defaultValue = "1") Integer page,
                                 @RequestParam(required = false, defaultValue = "10") Integer limit,
                                 @RequestParam(required = false) String keyword) {
        if (!documentPermissionService.canView(getUserId(), id)) {
            return error("您暂无该文档的查看权限");
        }
        return success(service.listDocumentSegments(id, getUserId(), page, limit, keyword));
    }

    @PreAuthorize("@ss.hasPermi('kb:document:edit')")
    @Log(title = "文档分段", businessType = BusinessType.UPDATE)
    @PostMapping("/{id}/segments/{segmentId}")
    public AjaxResult updateSegment(@PathVariable Long id, @PathVariable String segmentId,
                                    @RequestBody Map<String, Object> body) {
        if (!documentPermissionService.canManage(getUserId(), id)) {
            return error("您暂无该文档的管理权限");
        }
        String content = body.get("content") != null ? body.get("content").toString() : null;
        String answer = body.get("answer") != null ? body.get("answer").toString() : null;
        Boolean enabled = body.get("enabled") != null ? Boolean.valueOf(body.get("enabled").toString()) : null;
        List<String> keywords = null;
        if (body.get("keywords") != null) {
            keywords = com.alibaba.fastjson2.JSON.parseArray(com.alibaba.fastjson2.JSON.toJSONString(body.get("keywords")), String.class);
        }
        return success(service.updateDocumentSegment(id, getUserId(), segmentId, content, answer, enabled, keywords));
    }

    @PreAuthorize("@ss.hasPermi('kb:document:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        if (!documentPermissionService.canView(getUserId(), id)) {
            return error("您暂无该文档的查看权限");
        }
        return success(service.selectKbDocumentById(id));
    }
    @PreAuthorize("@ss.hasPermi('kb:document:add')")
    @Log(title = "文档", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody KbDocument entity) { entity.setCreateBy(getUsername()); return toAjax(service.insertKbDocument(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:document:edit')")
    @Log(title = "文档", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody KbDocument entity) { entity.setUpdateBy(getUsername()); return toAjax(service.updateKbDocument(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:document:remove')")
    @Log(title = "文档", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        for (Long id : ids) {
            if (!documentPermissionService.canManage(getUserId(), id)) {
                return error("您暂无文档「" + id + "」的删除权限");
            }
        }
        return toAjax(service.deleteKbDocumentByIds(ids));
    }
}
