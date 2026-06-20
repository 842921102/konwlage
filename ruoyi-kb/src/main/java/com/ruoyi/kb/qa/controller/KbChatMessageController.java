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
import com.ruoyi.kb.qa.domain.KbChatMessage;
import com.ruoyi.kb.qa.service.IKbChatMessageService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
@RestController
@RequestMapping("/kb/qa/message")
public class KbChatMessageController extends BaseController {
    @Autowired private IKbChatMessageService service;
    @PreAuthorize("@ss.hasPermi('kb:chatMessage:list')")
    @GetMapping("/list")
    public TableDataInfo list(KbChatMessage query) { startPage(); return getDataTable(service.selectKbChatMessageList(query)); }
    @PreAuthorize("@ss.hasPermi('kb:chatMessage:export')")
    @Log(title = "问答记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, KbChatMessage query) {
        ExcelUtil<KbChatMessage> util = new ExcelUtil<>(KbChatMessage.class);
        util.exportExcel(response, service.selectKbChatMessageList(query), "问答记录");
    }
    @PreAuthorize("@ss.hasPermi('kb:chatMessage:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) { return success(service.selectKbChatMessageById(id)); }
    @PreAuthorize("@ss.hasPermi('kb:chatMessage:add')")
    @Log(title = "问答记录", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody KbChatMessage entity) { entity.setCreateBy(getUsername()); return toAjax(service.insertKbChatMessage(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:chatMessage:edit')")
    @Log(title = "问答记录", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody KbChatMessage entity) { entity.setUpdateBy(getUsername()); return toAjax(service.updateKbChatMessage(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:chatMessage:remove')")
    @Log(title = "问答记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) { return toAjax(service.deleteKbChatMessageByIds(ids)); }
}
