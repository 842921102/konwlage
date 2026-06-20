package com.ruoyi.kb.feedback.controller;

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
import com.ruoyi.kb.feedback.domain.KbIssue;
import com.ruoyi.kb.feedback.service.IKbIssueHandleService;
import com.ruoyi.kb.feedback.service.IKbIssueService;
import com.ruoyi.kb.permission.service.KbSpacePermissionService;
import com.ruoyi.kb.qa.service.IKbChatService;

@RestController
@RequestMapping("/kb/feedback")
public class KbFeedbackController extends BaseController {
    @Autowired
    private IKbIssueService issueService;
    @Autowired
    private IKbIssueHandleService issueHandleService;
    @Autowired
    private IKbChatService chatService;
    @Autowired
    private KbSpacePermissionService permissionService;

    @PreAuthorize("@ss.hasPermi('kb:issue:list')")
    @GetMapping("/list")
    public TableDataInfo list(KbIssue query) {
        startPage();
        if (!permissionService.isEnterpriseAdmin(getUserId()) && !permissionService.isKbLibraryAdmin(getUserId())) {
            query.getParams().put("viewerUserId", getUserId());
        }
        return getDataTable(issueService.selectKbIssueList(query));
    }

    @GetMapping("/my")
    public TableDataInfo myList(KbIssue query) {
        startPage();
        query.setOwnerUserId(getUserId());
        return getDataTable(issueService.selectKbIssueList(query));
    }

    @PreAuthorize("@ss.hasPermi('kb:issue:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        KbIssue issue = issueService.selectKbIssueById(id);
        if (issue == null) {
            return error("问题不存在");
        }
        if (!permissionService.canViewIssue(getUserId(), issue.getSpaceId(), issue.getOwnerUserId())) {
            return error("无权查看该反馈");
        }
        Map<String, Object> data = new java.util.HashMap<>();
        data.put("issue", issue);
        data.put("handleRecords", issueHandleService.listByIssueId(id));
        return success(data);
    }

    @PreAuthorize("@ss.hasPermi('kb:issue:add')")
    @Log(title = "问题反馈", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody KbIssue entity) {
        entity.setCreateBy(getUsername());
        entity.setSourceType("admin_create");
        return toAjax(issueService.insertKbIssue(entity));
    }

    @PostMapping("/submit")
    public AjaxResult submit(@RequestBody KbIssue entity) {
        return success(issueHandleService.createUserSubmit(getUserId(), getUsername(), entity));
    }

    @PostMapping("/suggest")
    public AjaxResult suggest(@RequestBody Map<String, Object> body) {
        String keyword = body.get("keyword") != null ? body.get("keyword").toString() : "";
        Long spaceId = body.get("spaceId") != null ? Long.valueOf(body.get("spaceId").toString()) : null;
        return success(issueHandleService.createFromSearchNoResult(getUserId(), getUsername(), keyword, spaceId));
    }

    @PreAuthorize("@ss.hasPermi('kb:feedback:handle')")
    @Log(title = "问题处理", businessType = BusinessType.UPDATE)
    @PostMapping("/handle")
    public AjaxResult handle(@RequestBody Map<String, Object> body) {
        Long issueId = Long.valueOf(body.get("issueId").toString());
        return success(issueHandleService.handleIssue(issueId, body, getUserId(), getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('kb:issue:edit')")
    @Log(title = "问题反馈", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody KbIssue entity) {
        entity.setUpdateBy(getUsername());
        return toAjax(issueService.updateKbIssue(entity));
    }

    @PreAuthorize("@ss.hasPermi('kb:issue:remove')")
    @Log(title = "问题反馈", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(issueService.deleteKbIssueByIds(ids));
    }

    @PreAuthorize("@ss.hasPermi('kb:issue:export')")
    @Log(title = "问题反馈", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, KbIssue query) {
        List<KbIssue> list = issueService.selectKbIssueList(query);
        ExcelUtil<KbIssue> util = new ExcelUtil<>(KbIssue.class);
        util.exportExcel(response, list, "问题反馈");
    }

    @PostMapping("/fromChat")
    public AjaxResult fromChat(@RequestBody Map<String, Object> body) {
        Long messageId = Long.valueOf(body.get("messageId").toString());
        String feedbackType = body.get("feedbackType").toString();
        String content = body.get("content") != null ? body.get("content").toString() : "";
        Long spaceId = body.get("spaceId") != null ? Long.valueOf(body.get("spaceId").toString()) : null;
        chatService.submitFeedback(getUserId(), getUsername(), messageId, feedbackType, content, spaceId);
        return success();
    }
}
