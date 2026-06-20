package com.ruoyi.kb.ops.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.kb.ops.domain.KbUpgradeRecord;
import com.ruoyi.kb.ops.mapper.KbUpgradeRecordMapper;
import com.ruoyi.kb.ops.service.UpgradeService;

@RestController
@RequestMapping("/kb/ops/upgrade")
public class KbUpgradeController extends BaseController {
    @Autowired
    private KbUpgradeRecordMapper upgradeRecordMapper;
    @Autowired
    private UpgradeService upgradeService;

    @PreAuthorize("@ss.hasPermi('kb:upgrade:list')")
    @GetMapping("/list")
    public TableDataInfo list(KbUpgradeRecord query) {
        startPage();
        List<KbUpgradeRecord> list = upgradeRecordMapper.selectKbUpgradeRecordList(query);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('kb:upgrade:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(upgradeRecordMapper.selectKbUpgradeRecordById(id));
    }

    @PreAuthorize("@ss.hasPermi('kb:upgrade:add')")
    @Log(title = "Upgrade package", businessType = BusinessType.INSERT)
    @PostMapping("/upload")
    public AjaxResult upload(@RequestParam("file") MultipartFile file) {
        return success(upgradeService.uploadUpgradePackage(file, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('kb:upgrade:edit')")
    @PostMapping("/check")
    public AjaxResult check(@RequestParam("file") MultipartFile file) {
        return success(upgradeService.checkUpgradePackage(file));
    }

    @PreAuthorize("@ss.hasPermi('kb:upgrade:edit')")
    @PostMapping("/execute/{id}")
    public AjaxResult execute(@PathVariable Long id) {
        return success(upgradeService.executeUpgrade(id, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('kb:upgrade:edit')")
    @PostMapping("/rollback/{id}")
    public AjaxResult rollback(@PathVariable Long id) {
        return success(upgradeService.rollback(id, getUsername()));
    }

    @GetMapping("/current-version")
    public AjaxResult currentVersion() {
        return success(upgradeService.getCurrentVersion());
    }
}
