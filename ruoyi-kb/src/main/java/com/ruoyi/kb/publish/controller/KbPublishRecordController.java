package com.ruoyi.kb.publish.controller;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.kb.publish.domain.KbPublishRecord;
import com.ruoyi.kb.publish.service.IKbPublishRecordService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
@RestController
@RequestMapping("/kb/publish/record")
public class KbPublishRecordController extends BaseController {
    @Autowired private IKbPublishRecordService service;
    @PreAuthorize("@ss.hasPermi('kb:publishRecord:list')")
    @GetMapping("/list")
    public TableDataInfo list(KbPublishRecord query) { startPage(); return getDataTable(service.selectKbPublishRecordList(query)); }
    @PreAuthorize("@ss.hasPermi('kb:publishRecord:export')")
    @Log(title = "发布记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, KbPublishRecord query) {
        ExcelUtil<KbPublishRecord> util = new ExcelUtil<>(KbPublishRecord.class);
        util.exportExcel(response, service.selectKbPublishRecordList(query), "发布记录");
    }
    @PreAuthorize("@ss.hasPermi('kb:publishRecord:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) { return success(service.selectKbPublishRecordById(id)); }
    @PreAuthorize("@ss.hasPermi('kb:publishRecord:add')")
    @Log(title = "发布记录", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody KbPublishRecord entity) { entity.setCreateBy(getUsername()); return toAjax(service.insertKbPublishRecord(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:publishRecord:edit')")
    @Log(title = "发布记录", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody KbPublishRecord entity) { entity.setUpdateBy(getUsername()); return toAjax(service.updateKbPublishRecord(entity)); }
    @PreAuthorize("@ss.hasPermi('kb:publishRecord:remove')")
    @Log(title = "发布记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) { return toAjax(service.deleteKbPublishRecordByIds(ids)); }
}
