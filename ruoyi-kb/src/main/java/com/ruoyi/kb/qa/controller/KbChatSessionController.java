package com.ruoyi.kb.qa.controller;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.kb.qa.domain.KbChatSession;
import com.ruoyi.kb.qa.service.IKbChatSessionService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
@RestController
@RequestMapping("/kb/qa/session")
public class KbChatSessionController extends BaseController {
    @Autowired private IKbChatSessionService service;
    @PreAuthorize("@ss.hasPermi('kb:chatSession:list')")
    @GetMapping("/list")
    public TableDataInfo list(KbChatSession query) { startPage(); return getDataTable(service.selectKbChatSessionList(query)); }
    @PreAuthorize("@ss.hasPermi('kb:chatSession:export')")
    @Log(title = "会话记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, KbChatSession query) {
        ExcelUtil<KbChatSession> util = new ExcelUtil<>(KbChatSession.class);
        util.exportExcel(response, service.selectKbChatSessionList(query), "会话记录");
    }
    @PreAuthorize("@ss.hasPermi('kb:chatSession:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) { return success(service.selectKbChatSessionById(id)); }
    @PreAuthorize("@ss.hasPermi('kb:chatSession:add')")
    @Log(title = "会话记录", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody KbChatSession entity) { entity.setCreateBy(getUsername()); return toAjax(service.insertKbChatSession(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:chatSession:edit')")
    @Log(title = "会话记录", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody KbChatSession entity) { entity.setUpdateBy(getUsername()); return toAjax(service.updateKbChatSession(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:chatSession:remove')")
    @Log(title = "会话记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) { return toAjax(service.deleteKbChatSessionByIds(ids)); }
}
